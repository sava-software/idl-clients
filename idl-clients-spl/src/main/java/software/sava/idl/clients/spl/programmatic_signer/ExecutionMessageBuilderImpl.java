package software.sava.idl.clients.spl.programmatic_signer;

import software.sava.core.accounts.PublicKey;
import software.sava.core.accounts.meta.AccountMeta;
import software.sava.core.tx.Instruction;
import software.sava.core.tx.MessageBuilder;
import software.sava.core.tx.TransactionSkeleton;
import software.sava.idl.clients.spl.programmatic_signer.gen.Ed25519ProgrammaticSignerProgram;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.SequencedCollection;

final class ExecutionMessageBuilderImpl implements ExecutionMessageBuilder {

  private final ProgrammaticSignerAccounts accounts;
  private final PublicKey firstSigner;
  private final PublicKey nonceAccount;
  private final PublicKey nonceAuthority;
  private final byte[] expectedNonce;
  private final List<PublicKey> signers;
  private final List<Instruction> payload;
  private PublicKey salt;

  ExecutionMessageBuilderImpl(final ProgrammaticSignerAccounts accounts,
                              final PublicKey firstSigner,
                              final PublicKey nonceAccount,
                              final PublicKey nonceAuthority,
                              final byte[] expectedNonce) {
    this.accounts = accounts;
    this.firstSigner = Objects.requireNonNull(firstSigner);
    this.nonceAccount = nonceAccount;
    this.nonceAuthority = nonceAuthority;
    this.expectedNonce = expectedNonce;
    this.signers = new ArrayList<>();
    this.payload = new ArrayList<>();
  }

  @Override
  public ExecutionMessageBuilder addSigner(final PublicKey signer) {
    signers.add(signer);
    return this;
  }

  @Override
  public ExecutionMessageBuilder salt(final byte[] salt) {
    this.salt = PublicKey.createPubKey(salt);
    return this;
  }

  @Override
  public ExecutionMessageBuilder addInstruction(final Instruction instruction) {
    payload.add(instruction);
    return this;
  }

  @Override
  public ExecutionMessageBuilder addInstructions(final SequencedCollection<Instruction> instructions) {
    payload.addAll(instructions);
    return this;
  }

  @Override
  public ExecutionMessage createMessage() {
    final var builder = MessageBuilder.createBuilder()
        .lifetimeSpecifier(expectedNonce)
        .addInstruction(Ed25519ProgrammaticSignerProgram.consumeNonce(
            accounts.invokedProgram(), nonceAuthority, nonceAccount
        ))
        .addInstructions(payload)
        .firstSigner(firstSigner);
    for (final var signer : signers) {
      builder.addAccount(AccountMeta.createReadOnlySigner(signer));
    }
    if (salt != null) {
      builder.addAccount(AccountMeta.createRead(salt));
    }
    return ExecutionMessageImpl.createMessage(accounts, TransactionSkeleton.deserializeSkeleton(builder.serializeMessage()));
  }
}
