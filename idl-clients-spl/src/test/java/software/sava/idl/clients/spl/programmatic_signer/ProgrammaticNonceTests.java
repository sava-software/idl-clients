package software.sava.idl.clients.spl.programmatic_signer;

import org.junit.jupiter.api.Test;
import software.sava.core.accounts.PublicKey;
import software.sava.core.accounts.SolanaAccounts;
import software.sava.core.accounts.meta.AccountMeta;
import software.sava.core.encoding.Base58;
import software.sava.idl.clients.spl.programmatic_signer.gen.types.Nonce;
import software.sava.idl.clients.spl.system.gen.SystemProgram;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static software.sava.idl.clients.spl.programmatic_signer.ProgrammaticSignerAccounts.ED25519;
import static software.sava.idl.clients.spl.programmatic_signer.TestMessages.key;

final class ProgrammaticNonceTests {

  /// `derivations_match_frozen_vectors` in `core/src/state.rs` of
  /// solana-program/programmatic-signer at aabffedc.
  @Test
  void derivationsMatchUpstreamsFrozenVectors() {
    final var program = ProgrammaticSignerAccounts.createAccounts(key(1));
    final var nonceAccount = key(2);
    assertEquals(
        "AeYMqup6fhQgEVWnzv8YhWq93CfS3CbbaiQJPAfWmqze",
        Base58.encode(ProgrammaticNonce.initialNonce(program, nonceAccount, key(3).toByteArray()))
    );
    final byte[] nonce = PublicKey.fromBase58Encoded("GgBaCs3NCBuZN12kCJgAW63ydqohFkHEdfdEXBPzLHq").toByteArray();
    assertEquals(
        "rgbZ9Fp4bPiLtLk1n3PtY6TExCek2irAuPo8p4m5uoN",
        Base58.encode(ProgrammaticNonce.nextNonceOfHash(program, nonceAccount, nonce, key(4).toByteArray()))
    );
  }

  /// `Execute` hashes the message before deriving the next nonce.
  @Test
  void theNextNonceIsTheOneDevnetStored() {
    int confirmed = 0;
    for (final var captured : DevnetTestCapture.instructions("execute")) {
      if (captured.nextNonce() != null) {
        assertArrayEquals(
            captured.nextNonce(),
            ProgrammaticNonce.nextNonce(ED25519, captured.nonceAccount(), captured.expectedNonce(), captured.message()),
            captured.signature()
        );
        ++confirmed;
      }
    }
    assertEquals(43, confirmed);
  }

  @Test
  void aNonceAndASlotHashAreThirtyTwoBytes() {
    final var program = ProgrammaticSignerAccounts.createAccounts(key(1));
    final var nonceAccount = key(2);
    for (final int length : new int[]{31, 33}) {
      assertThrows(IllegalArgumentException.class, () -> ProgrammaticNonce.initialNonce(program, nonceAccount, new byte[length]));
      assertThrows(IllegalArgumentException.class, () -> ProgrammaticNonce.nextNonce(program, nonceAccount, new byte[length], new byte[0]));
    }
  }

  @Test
  void aNonceAccountIsCreatedAndInitializedTogether() {
    final var solanaAccounts = SolanaAccounts.MAIN_NET;
    final var initializations = DevnetTestCapture.instructions("initializeNonce");
    assertEquals(15, initializations.size());
    for (final var captured : initializations) {
      final var nonceAccount = captured.accounts().get(0).key();
      final var authority = captured.accounts().get(1).key();
      final var payer = captured.feePayer();

      final var instructions = ProgrammaticNonce.createNonceAccount(solanaAccounts, ED25519, payer, nonceAccount, authority, 1_392_000);
      assertEquals(2, instructions.size());

      final var create = instructions.getFirst();
      assertEquals(solanaAccounts.systemProgram(), create.programId().publicKey());
      assertEquals(
          List.of(AccountMeta.createWritableSigner(payer), AccountMeta.createWritableSigner(nonceAccount)),
          create.accounts()
      );
      final var createData = SystemProgram.CreateAccountIxData.read(create);
      assertEquals(1_392_000, createData.lamports());
      assertEquals(Nonce.BYTES, createData.space());
      assertEquals(ED25519.program(), createData.programAddress());

      final var initialize = instructions.getLast();
      assertEquals(ED25519.program(), initialize.programId().publicKey());
      assertArrayEquals(captured.data(), initialize.copyData(), captured.signature());
      assertEquals(
          captured.accounts().stream().map(DevnetTestCapture.Account::key).toList(),
          initialize.accounts().stream().map(AccountMeta::publicKey).toList(),
          captured.signature()
      );
      assertEquals(
          List.of(
              AccountMeta.createWrite(nonceAccount),
              AccountMeta.createRead(authority),
              AccountMeta.createRead(solanaAccounts.slotHashesSysVar())
          ),
          initialize.accounts(),
          captured.signature()
      );
    }
  }

  @Test
  void theProgramsAddressIsTheOneDeployedOnDevnet() {
    assertEquals("Ed255nx6SsXdu34c2k3tJV8qcitpg2CHbW1bmPNLpsDm", ED25519.program().toBase58());
    assertEquals(ED25519.program(), ED25519.invokedProgram().publicKey());
    assertEquals(ED25519, ProgrammaticSignerAccounts.createAccounts("Ed255nx6SsXdu34c2k3tJV8qcitpg2CHbW1bmPNLpsDm"));
    assertEquals(key(7), ProgrammaticSignerAccounts.createAccounts(key(7)).program());
    assertEquals(
        "9ZFa5G57tEe3hAgbvtpS43gJqqn1xm56uWNgVK1PY8SW",
        ED25519.programmaticSigner(PublicKey.fromBase58Encoded("CoLdbXsasikBa1rB1ynf4GcGzuH2521vPGiwxnr2Z6D5")).publicKey().toBase58()
    );
  }
}
