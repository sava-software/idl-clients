package software.sava.idl.clients.spl.programmatic_signer;

import software.sava.core.accounts.PublicKey;
import software.sava.core.tx.Instruction;
import software.sava.idl.clients.spl.programmatic_signer.gen.types.Nonce;

import java.util.SequencedCollection;

/// Builds the v1 message an authority signs for the program to execute later.
///
/// The message opens with `ConsumeNonce` over the nonce authority and the nonce account, as
/// `process_execute` requires (`core/src/processor/execute.rs` of
/// solana-program/programmatic-signer at aabffedc), then the payload. The builder orders the
/// accounts its own way: the program rebuilds the message from `Execute`'s accounts, so any order
/// the header describes executes.
public interface ExecutionMessageBuilder {

  /// @param firstSigner    the signer the message begins with, where a transaction has its fee
  ///                       payer. The program requires it to be writable, and nothing is paid from
  ///                       it. A message has one write flag for each account, so every payload
  ///                       instruction that names this account receives it writable.
  /// @param nonceAuthority the nonce account's authority, a programmatic signer or a key that
  ///                       signs the relay transaction
  /// @param expectedNonce  the 32 bytes the nonce account holds when the message executes,
  ///                       retained without copying
  static ExecutionMessageBuilder createBuilder(final ProgrammaticSignerAccounts accounts,
                                               final PublicKey firstSigner,
                                               final PublicKey nonceAccount,
                                               final PublicKey nonceAuthority,
                                               final byte[] expectedNonce) {
    return new ExecutionMessageBuilderImpl(accounts, firstSigner, nonceAccount, nonceAuthority, expectedNonce);
  }

  /// @param nonce the nonce account as read with its address
  static ExecutionMessageBuilder createBuilder(final ProgrammaticSignerAccounts accounts,
                                               final PublicKey firstSigner,
                                               final Nonce nonce) {
    return createBuilder(accounts, firstSigner, nonce._address(), nonce.authority(), nonce.nonce().toByteArray());
  }

  /// Adds a required signer that no instruction has to name.
  ExecutionMessageBuilder addSigner(final PublicKey signer);

  /// Lists `salt` as a read-only account that no instruction names. The nonce a message advances
  /// the account to is derived from the message's bytes, so a random salt makes that nonce one
  /// nobody could have signed a message for: a message with a salt and no payload cancels every
  /// message signed for the nonce it expects, and those signed ahead of them.
  ///
  /// @throws IllegalArgumentException if `salt` is not 32 bytes
  ExecutionMessageBuilder salt(final byte[] salt);

  /// The program invokes payload instructions in insertion order after advancing the nonce.
  ExecutionMessageBuilder addInstruction(final Instruction instruction);

  ExecutionMessageBuilder addInstructions(final SequencedCollection<Instruction> instructions);

  /// @throws IllegalArgumentException if the expected nonce is not 32 bytes
  /// @throws IllegalStateException    if the first signer is an instruction's program, or a count
  ///                                  or length does not fit its field of a v1 message
  ExecutionMessage createMessage();
}
