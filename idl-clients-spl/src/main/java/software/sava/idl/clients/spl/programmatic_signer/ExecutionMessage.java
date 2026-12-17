package software.sava.idl.clients.spl.programmatic_signer;

import software.sava.core.accounts.PublicKey;
import software.sava.core.accounts.meta.AccountMeta;
import software.sava.core.tx.Instruction;

import java.util.List;
import java.util.Map;
import java.util.Set;

/// The v1 message an authority signs for the program to execute later.
///
/// What the program refuses (`process_execute` in `core/src/processor/execute.rs` of
/// solana-program/programmatic-signer at aabffedc) is not checked here; a simulation of the relay
/// transaction shows it. The caller collects the signatures, and none is verified here.
public interface ExecutionMessage {

  /// Retains `message` without copying it.
  ///
  /// Without the program's `ConsumeNonce` first, the signed bytes could authorize a transaction.
  /// Configuration values or trailing bytes would make the signature and next nonce differ from
  /// those for the message the program rebuilds from `Execute`.
  ///
  /// @throws IllegalArgumentException if the bytes are such a message
  static ExecutionMessage read(final ProgrammaticSignerAccounts accounts, final byte[] message) {
    return ExecutionMessageImpl.read(accounts, message);
  }

  /// The bytes an authority signs.
  byte[] message();

  /// The message's accounts in its order, which is the order of `Execute`'s accounts, with the
  /// roles its header gives them.
  List<AccountMeta> accounts();

  PublicKey nonceAuthority();

  PublicKey nonceAccount();

  /// The value the nonce account must hold for the message to execute.
  byte[] expectedNonce();

  /// The value the program advances the nonce account to before it invokes the payload.
  byte[] nextNonce();

  /// The message's instructions: ConsumeNonce over the nonce authority and the nonce account,
  /// then [#payload()].
  List<Instruction> instructions();

  /// The instructions after ConsumeNonce. Their accounts carry the roles of [#accounts()], the most
  /// the program passes on.
  List<Instruction> payload();

  /// The next builder retains only the first signer, nonce account and nonce authority.
  /// It expects [#nextNonce()].
  ExecutionMessageBuilder nextBuilder();

  /// Builds `Execute` for a relay transaction.
  ///
  /// Each message signer must sign [#message()], sign the relay transaction, or be the
  /// programmatic signer of an authority that signs [#message()]. A message signature alone
  /// cannot sign for the payload. Payload signers and the nonce authority need one of the
  /// other two options.
  ///
  /// The accounts follow [#accounts()] in order. Only `relaySigners` sign. The nonce account
  /// and writable payload accounts are writable. Invoked programs are read-only unless the
  /// message includes the upgradeable loader.
  ///
  /// @param signatures   each authority's 64-byte signature over [#message()]
  /// @param relaySigners the message signers that sign the relay transaction
  /// @throws IllegalArgumentException if either argument names an account outside the message
  Instruction execute(final Map<PublicKey, byte[]> signatures, final Set<PublicKey> relaySigners);

  /// `Execute` for a message that one authority's signature covers, with no relay signer.
  default Instruction execute(final PublicKey authority, final byte[] signature) {
    return execute(Map.of(authority, signature), Set.of());
  }
}
