package software.sava.idl.clients.spl.programmatic_signer;

import org.junit.jupiter.api.Test;
import software.sava.core.accounts.PublicKey;
import software.sava.idl.clients.spl.programmatic_signer.gen.Ed25519ProgrammaticSignerPDAs;
import software.sava.idl.clients.spl.programmatic_signer.gen.types.Nonce;

import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertEquals;

/// The generated client against what the program deployed on devnet at slot 531637368 wrote and
/// signed for, read on 2026-12-14. The seeds are `["programmatic-signer", authority]` in
/// `core/src/pda.rs` of solana-program/programmatic-signer at aabffedc.
final class ProgrammaticSignerGeneratedClientTests {

  private static final PublicKey PROGRAM = PublicKey.fromBase58Encoded("Ed255nx6SsXdu34c2k3tJV8qcitpg2CHbW1bmPNLpsDm");
  private static final PublicKey COLD_KEY = PublicKey.fromBase58Encoded("CoLdbXsasikBa1rB1ynf4GcGzuH2521vPGiwxnr2Z6D5");
  private static final PublicKey COLD_KEY_SIGNER = PublicKey.fromBase58Encoded("9ZFa5G57tEe3hAgbvtpS43gJqqn1xm56uWNgVK1PY8SW");

  /// The program signed for this address as the source of the System transfer in devnet
  /// transaction 4Dj8HaMJ1KWvXDPkri7cUBB9BnQ6yJExVXxQdMgjnHgM74bNjbQZH42CWdfQr2e1djJzqqEVDuAkYaptiBhLvY1x,
  /// whose only authority signature is the cold key's.
  @Test
  void theProgrammaticSignerIsTheAddressTheProgramSignedFor() {
    final var signer = Ed25519ProgrammaticSignerPDAs.programmaticSignerPDA(PROGRAM, COLD_KEY);
    assertEquals(COLD_KEY_SIGNER, signer.publicKey());
    assertEquals(255, signer.nonce() & 0xFF);
  }

  /// An authority whose first three bumps land on the curve, derived with the Solana CLI's
  /// `find-program-derived-address`, and the one upstream's CLI golden prints
  /// (`clients/cli/tests/goldens/transaction-approval.txt`).
  @Test
  void theProgrammaticSignerIsTheAddressOtherImplementationsDerive() {
    final var searched = Ed25519ProgrammaticSignerPDAs
        .programmaticSignerPDA(PROGRAM, PublicKey.fromBase58Encoded("Az8o5CSibkDz1jBJAHPmAapEYaMfqURq7KTtZQZu2M3u"));
    assertEquals(PublicKey.fromBase58Encoded("AFXLMZTUfq6EqJWtJLyNSuuY45TtiN9Jbtbx9hsYbdwS"), searched.publicKey());
    assertEquals(252, searched.nonce() & 0xFF);

    final var golden = Ed25519ProgrammaticSignerPDAs
        .programmaticSignerPDA(PROGRAM, PublicKey.fromBase58Encoded("AKnL4NNf3DGWZJS6cPknBuEGnVsV4A4m5tgebLHaRSZ9"));
    assertEquals(PublicKey.fromBase58Encoded("5xD3ZyZHZSBDgSCtTjsmbTucZ858V9pd7vSQeDvKwPpN"), golden.publicKey());
  }

  /// The account as devnet held it at slot 533202632, after the transaction above advanced its
  /// nonce.
  @Test
  void aNonceAccountReadsAsTheProgramWroteIt() {
    final var address = PublicKey.fromBase58Encoded("FG79JH8GsqJWk553WaKxBEajDeuoPdKx2cRxaykV1jJ5");
    final byte[] data = Base64.getDecoder().decode(
        "PJy8gRbzjmi5uMNpgmbaHLPdV8uiO5JE/HY4ZHB4YQd/II5Qb7eNR8EipU516JbmnJ4bX6G5azVmn53fO2dve1cRxh8AAAAA"
    );
    assertEquals(Nonce.BYTES, data.length);

    final var nonce = Nonce.read(address, data);
    assertEquals(address, nonce._address());
    assertEquals(PublicKey.fromBase58Encoded("55c5f5HEvEQdx9nmqsfMxALJu8uLA9E9pYY1icQEtmo4"), nonce.nonce());
    assertEquals(COLD_KEY_SIGNER, nonce.authority());
    assertEquals(533074263L, nonce.initializeSlot());
  }
}
