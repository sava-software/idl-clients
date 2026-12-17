package software.sava.idl.clients.spl.programmatic_signer;

import software.sava.core.accounts.PublicKey;
import software.sava.core.accounts.SolanaAccounts;
import software.sava.core.accounts.meta.AccountMeta;
import software.sava.core.encoding.ByteUtil;
import software.sava.core.encoding.CompactU16Encoding;
import software.sava.core.tx.CompiledInstruction;
import software.sava.core.tx.Instruction;
import software.sava.core.tx.TransactionSkeleton;
import software.sava.idl.clients.spl.programmatic_signer.gen.types.AuthoritySignature;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static software.sava.idl.clients.spl.programmatic_signer.ProgrammaticNonce.NONCE_LENGTH;
import static software.sava.idl.clients.spl.programmatic_signer.gen.Ed25519ProgrammaticSignerProgram.CONSUME_NONCE_DISCRIMINATOR;

final class ExecutionMessageImpl implements ExecutionMessage {

  /// `Instruction::Execute` in `core/src/instruction.rs`. The generated client leaves it out.
  private static final int EXECUTE_TAG = 3;
  private static final byte V1_PREFIX = (byte) 0x81;
  private static final int HEADER_OFFSET = 1;
  private static final int HEADER_LENGTH = 3;
  private static final int CONFIG_MASK_OFFSET = 4;
  private static final PublicKey UPGRADEABLE_LOADER = SolanaAccounts.MAIN_NET.bPFLoaderProgram();

  private final ProgrammaticSignerAccounts accounts;
  private final byte[] message;
  private final int nonceOffset;
  private final List<AccountMeta> metas;
  private final List<Instruction> instructions;
  private final byte[] executeMessage;
  private final boolean[] executeWritable;

  private ExecutionMessageImpl(final ProgrammaticSignerAccounts accounts,
                               final byte[] message,
                               final int nonceOffset,
                               final List<AccountMeta> metas,
                               final List<Instruction> instructions,
                               final byte[] executeMessage,
                               final boolean[] executeWritable) {
    this.accounts = accounts;
    this.message = message;
    this.nonceOffset = nonceOffset;
    this.metas = metas;
    this.instructions = instructions;
    this.executeMessage = executeMessage;
    this.executeWritable = executeWritable;
  }

  static ExecutionMessageImpl createMessage(final ProgrammaticSignerAccounts accounts,
                                            final TransactionSkeleton skeleton) {
    final byte[] message = skeleton.data();
    final var metas = skeleton.parseAccounts();
    // A transaction's first account pays its fee. A message's is a writable signer like any other.
    metas[0] = AccountMeta.createWritableSigner(metas[0].publicKey());
    final var instructions = skeleton.parseInstructions(metas);
    final var compiled = skeleton.parseCompiledInstructions();
    final int nonceOffset = skeleton.recentBlockHashIndex();
    return new ExecutionMessageImpl(
        accounts, message, nonceOffset, List.of(metas), List.of(instructions),
        executeMessage(message, nonceOffset, instructions, compiled), executeWritable(message, metas, compiled)
    );
  }

  /// `Execute` encodes each instruction's counts inline as ShortU16. The message stores them
  /// in a table before the instructions.
  private static byte[] executeMessage(final byte[] message,
                                       final int nonceOffset,
                                       final Instruction[] instructions,
                                       final CompiledInstruction[] compiled) {
    int length = HEADER_LENGTH + NONCE_LENGTH + 1;
    for (final var instruction : instructions) {
      length += instruction.serializedLength();
    }
    final byte[] executeMessage = new byte[length];
    System.arraycopy(message, HEADER_OFFSET, executeMessage, 0, HEADER_LENGTH);
    System.arraycopy(message, nonceOffset, executeMessage, HEADER_LENGTH, NONCE_LENGTH);
    int i = HEADER_LENGTH + NONCE_LENGTH;
    executeMessage[i++] = (byte) compiled.length;
    for (final var instruction : compiled) {
      executeMessage[i++] = (byte) instruction.programIndex();
      i += CompactU16Encoding.encodeLength(executeMessage, i, instruction.numAccounts());
      System.arraycopy(message, instruction.accountsOffset(), executeMessage, i, instruction.numAccounts());
      i += instruction.numAccounts();
      i += CompactU16Encoding.encodeLength(executeMessage, i, instruction.dataLength());
      System.arraycopy(message, instruction.dataOffset(), executeMessage, i, instruction.dataLength());
      i += instruction.dataLength();
    }
    return executeMessage;
  }

  /// The write flags are the program's: it advances the nonce account itself and passes on
  /// solana-message's `is_maybe_writable` (`process_execute` and `invoke_instructions` in
  /// `core/src/processor/execute.rs`). A transaction's own programs lose their flag the same way,
  /// but to the relay transaction the payload's programs are only accounts of `Execute`, and a
  /// write lock on one would hold up every transaction that invokes it.
  private static boolean[] executeWritable(final byte[] message,
                                           final AccountMeta[] metas,
                                           final CompiledInstruction[] compiled) {
    final boolean[] writable = new boolean[metas.length];
    for (int ix = 0; ix < compiled.length; ++ix) {
      final var instruction = compiled[ix];
      final int lastAccount = instruction.accountsOffset() + instruction.numAccounts() - 1;
      for (int a = instruction.accountsOffset(); a <= lastAccount; ++a) {
        final int index = message[a] & 0xFF;
        if (ix == 0 ? a == lastAccount : metas[index].write()) {
          writable[index] = true;
        }
      }
    }
    for (final var meta : metas) {
      if (meta.publicKey().equals(UPGRADEABLE_LOADER)) {
        return writable;
      }
    }
    for (final var instruction : compiled) {
      writable[instruction.programIndex()] = false;
    }
    return writable;
  }

  static ExecutionMessage read(final ProgrammaticSignerAccounts accounts, final byte[] message) {
    // A v1 message has a signer, and sava reads 0x81 0x00 as a legacy transaction.
    if (message[0] != V1_PREFIX || message[HEADER_OFFSET] == 0 || ByteUtil.getInt32LE(message, CONFIG_MASK_OFFSET) != 0) {
      throw new IllegalArgumentException("The bytes are not a v1 message without configuration values.");
    }
    final var skeleton = TransactionSkeleton.deserializeSkeleton(message);
    final int end = skeleton.instructionsOffset() + skeleton.serializedInstructionsLength();
    if (end != message.length) {
      throw new IllegalArgumentException("The message ends at byte " + end + " of " + message.length + ".");
    }
    final var read = createMessage(accounts, skeleton);
    // The program refuses ConsumeNonce invoked directly, so as a transaction these bytes fail and a
    // signature over them approves nothing but an `Execute`.
    final var consumeNonce = read.instructions.getFirst();
    if (!consumeNonce.programId().publicKey().equals(accounts.program())
        || consumeNonce.len() != CONSUME_NONCE_DISCRIMINATOR.length()
        || !CONSUME_NONCE_DISCRIMINATOR.equals(consumeNonce.data(), consumeNonce.offset())) {
      throw new IllegalArgumentException("The message's first instruction is not the program's ConsumeNonce.");
    }
    return read;
  }

  @Override
  public byte[] message() {
    return message;
  }

  @Override
  public List<AccountMeta> accounts() {
    return metas;
  }

  @Override
  public PublicKey nonceAuthority() {
    return instructions.getFirst().accounts().getFirst().publicKey();
  }

  @Override
  public PublicKey nonceAccount() {
    return instructions.getFirst().accounts().getLast().publicKey();
  }

  @Override
  public byte[] expectedNonce() {
    return Arrays.copyOfRange(message, nonceOffset, nonceOffset + NONCE_LENGTH);
  }

  @Override
  public byte[] nextNonce() {
    return ProgrammaticNonce.nextNonce(accounts, nonceAccount(), expectedNonce(), message);
  }

  @Override
  public List<Instruction> instructions() {
    return instructions;
  }

  @Override
  public List<Instruction> payload() {
    return instructions.subList(1, instructions.size());
  }

  @Override
  public ExecutionMessageBuilder nextBuilder() {
    return new ExecutionMessageBuilderImpl(
        accounts, metas.getFirst().publicKey(), nonceAccount(), nonceAuthority(), nextNonce()
    );
  }

  @Override
  public Instruction execute(final Map<PublicKey, byte[]> signatures, final Set<PublicKey> relaySigners) {
    final int numAccounts = metas.size();
    final byte[] data = new byte[
        1 + 1 + signatures.size() * AuthoritySignature.BYTES + 1 + relaySigners.size() + executeMessage.length
        ];
    data[0] = EXECUTE_TAG;
    data[1] = (byte) signatures.size();
    int i = 2;
    int signed = 0;
    for (int index = 0; index < numAccounts; ++index) {
      final byte[] signature = signatures.get(metas.get(index).publicKey());
      if (signature != null) {
        i += new AuthoritySignature(index, signature).write(data, i);
        ++signed;
      }
    }
    data[i++] = (byte) relaySigners.size();
    int relayed = 0;
    final var executeAccounts = new AccountMeta[numAccounts];
    for (int index = 0; index < numAccounts; ++index) {
      final var key = metas.get(index).publicKey();
      final boolean signer = relaySigners.contains(key);
      if (signer) {
        data[i++] = (byte) index;
        ++relayed;
      }
      executeAccounts[index] = AccountMeta.createMeta(key, executeWritable[index], signer);
    }
    if (signed != signatures.size() || relayed != relaySigners.size()) {
      final var outside = new HashSet<>(signatures.keySet());
      outside.addAll(relaySigners);
      for (final var meta : metas) {
        outside.remove(meta.publicKey());
      }
      throw new IllegalArgumentException("Signers that are not accounts of the message: " + outside + '.');
    }
    System.arraycopy(executeMessage, 0, data, i, executeMessage.length);
    return Instruction.createInstruction(accounts.invokedProgram(), Arrays.asList(executeAccounts), data);
  }
}
