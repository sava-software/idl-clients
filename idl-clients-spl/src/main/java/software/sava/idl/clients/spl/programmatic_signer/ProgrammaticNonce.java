package software.sava.idl.clients.spl.programmatic_signer;

import software.sava.core.accounts.PublicKey;
import software.sava.core.accounts.SolanaAccounts;
import software.sava.core.crypto.Hash;
import software.sava.core.tx.Instruction;
import software.sava.idl.clients.spl.programmatic_signer.gen.Ed25519ProgrammaticSignerProgram;
import software.sava.idl.clients.spl.programmatic_signer.gen.types.Nonce;
import software.sava.idl.clients.spl.system.gen.SystemProgram;

import java.util.List;

import static java.nio.charset.StandardCharsets.US_ASCII;

/// The values a nonce account takes, as `core/src/state.rs` of solana-program/programmatic-signer
/// derives them.
public final class ProgrammaticNonce {

  private static final byte[] INIT_TAG = "spl-programmatic-signer::nonce::init::v1".getBytes(US_ASCII);
  private static final byte[] EXECUTE_TAG = "spl-programmatic-signer::nonce::execute::v1".getBytes(US_ASCII);
  static final int NONCE_LENGTH = 32;

  /// The value `InitializeNonce` gives a nonce account while `recentSlotHash` is the newest entry
  /// of the SlotHashes sysvar.
  ///
  /// @throws IllegalArgumentException if `recentSlotHash` is not 32 bytes
  public static byte[] initialNonce(final ProgrammaticSignerAccounts accounts,
                                    final PublicKey nonceAccount,
                                    final byte[] recentSlotHash) {
    return derive(INIT_TAG, accounts.program(), nonceAccount, require32(recentSlotHash, "A slot hash"));
  }

  /// The value the program advances a nonce account to when it executes `message` against `nonce`,
  /// which a message signed ahead of it takes as its own expected nonce.
  ///
  /// @throws IllegalArgumentException if `nonce` is not 32 bytes
  public static byte[] nextNonce(final ProgrammaticSignerAccounts accounts,
                                 final PublicKey nonceAccount,
                                 final byte[] nonce,
                                 final byte[] message) {
    return nextNonceOfHash(accounts, nonceAccount, nonce, Hash.sha256(message));
  }

  static byte[] nextNonceOfHash(final ProgrammaticSignerAccounts accounts,
                                final PublicKey nonceAccount,
                                final byte[] nonce,
                                final byte[] messageHash) {
    return derive(EXECUTE_TAG, accounts.program(), nonceAccount, require32(nonce, "A nonce"), messageHash);
  }

  private static byte[] require32(final byte[] hash, final String what) {
    if (hash.length != NONCE_LENGTH) {
      throw new IllegalArgumentException(what + " is " + NONCE_LENGTH + " bytes.");
    }
    return hash;
  }

  private static byte[] derive(final byte[] tag,
                               final PublicKey program,
                               final PublicKey nonceAccount,
                               final byte[]... hashes) {
    final var digest = Hash.sha256Digest();
    digest.update(tag);
    digest.update(program.toByteArray());
    digest.update(nonceAccount.toByteArray());
    for (final byte[] hash : hashes) {
      digest.update(hash);
    }
    return digest.digest();
  }

  /// Creates and initializes `nonceAccount` as one pair: `InitializeNonce` takes no signature, so
  /// anyone can initialize an account that was created and left, with an authority of their own.
  ///
  /// @param lamports the rent exempt minimum for [Nonce#BYTES] bytes, or more
  public static List<Instruction> createNonceAccount(final SolanaAccounts solanaAccounts,
                                                     final ProgrammaticSignerAccounts accounts,
                                                     final PublicKey payer,
                                                     final PublicKey nonceAccount,
                                                     final PublicKey authority,
                                                     final long lamports) {
    return List.of(
        SystemProgram.createAccount(
            solanaAccounts.invokedSystemProgram(), payer, nonceAccount, lamports, Nonce.BYTES, accounts.program()
        ),
        Ed25519ProgrammaticSignerProgram.initializeNonce(
            accounts.invokedProgram(), solanaAccounts, nonceAccount, authority
        )
    );
  }

  private ProgrammaticNonce() {
  }
}
