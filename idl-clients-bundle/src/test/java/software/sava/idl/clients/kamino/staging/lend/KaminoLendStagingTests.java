package software.sava.idl.clients.kamino.staging.lend;

import org.junit.jupiter.api.Test;
import software.sava.core.accounts.PublicKey;
import software.sava.core.accounts.meta.AccountMeta;
import software.sava.core.encoding.Jex;
import software.sava.idl.clients.kamino.staging.lend.gen.KaminoLendingPDAs;
import software.sava.idl.clients.kamino.staging.lend.gen.KaminoLendingProgram;
import software.sava.idl.clients.kamino.staging.lend.gen.types.ObligationOrder;

import java.math.BigInteger;
import java.util.List;

import static java.nio.charset.StandardCharsets.US_ASCII;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static software.sava.core.accounts.PublicKey.fromBase58Encoded;

final class KaminoLendStagingTests {

  private static final PublicKey PROGRAM =
      fromBase58Encoded("SLendK7ySfcEzyaFqy93gDnD3RtrpXJcnRwb6zFHJSh");

  @Test
  void setObligationOrderKeepsUnsignedPodFieldsAndTrailingMinimum() {
    final byte[] data = new byte[153];
    Jex.decodeChecked("5101639cd3534e2e01", data, 0);
    data[9] = 3;
    data[24] = (byte) 0x80;
    data[25] = 5;
    data[40] = (byte) 0xff;
    data[137] = 7;
    data[152] = (byte) 0x80;

    final var order = ObligationOrder.read(data, 9);
    assertEquals(BigInteger.ONE.shiftLeft(127).add(BigInteger.valueOf(3)), order.conditionThresholdSf());
    assertEquals(BigInteger.valueOf(255).shiftLeft(120).add(BigInteger.valueOf(5)), order.opportunityParameterSf());
    final var minimum = BigInteger.ONE.shiftLeft(127).add(BigInteger.valueOf(7));
    final var instruction = KaminoLendingProgram.setObligationOrder(AccountMeta.createInvoked(PROGRAM), List.of(), 1, order, minimum);
    assertArrayEquals(data, instruction.copyData());
    assertEquals(minimum, KaminoLendingProgram.SetObligationOrderIxData.read(instruction).minExpectedCurrentOpportunityParameterSf());
  }

  @Test
  void reserveVaultsAndMarketAuthority() {
    final var reserve = fromBase58Encoded("13f6KjJeqsC3uZzPpKuFpeUSJfYW1kigGdeJZdvrG3uK");
    final var market = fromBase58Encoded("6WVSwDQXrBZeQVnu6hpnsRZhodaJTZBUaC334SiiBKdb");
    assertEquals(fromBase58Encoded("3fGQZWMunpPEUP4C7QdJYMqKyPCtCy4Wz6pFzX4j975J"),
        KaminoLendingPDAs.reserveLiquiditySupplyPDA(PROGRAM, reserve).publicKey()
    );
    assertEquals(fromBase58Encoded("5oDUpFUqJx3EbBZJktA7HYbgE49HStXuHZkN35grceKd"),
        KaminoLendingPDAs.feeReceiverPDA(PROGRAM, reserve).publicKey()
    );
    assertEquals(fromBase58Encoded("6YFCHThJjWpqjL7XXEJScR9UCjWCLuA276ooqADUb31P"),
        KaminoLendingPDAs.reserveCollateralMintPDA(PROGRAM, reserve).publicKey()
    );
    assertEquals(fromBase58Encoded("5hZFSBDcN4GhvKfW7mmYSrUXpXFHBV9ABoheTkjp5S7Z"),
        KaminoLendingPDAs.reserveCollateralSupplyPDA(PROGRAM, reserve).publicKey()
    );
    assertEquals(fromBase58Encoded("4zzBjUgjuNUrGqt8Xrig7SDLqBPgZo3v3R7YEuBQoiC4"),
        KaminoLendingPDAs.lendingMarketAuthorityPDA(PROGRAM, market).publicKey()
    );
  }

  @Test
  void stagingConfigAndReferralAccounts() {
    final var referrer = fromBase58Encoded("7zqdN3cHqaBcTqs8hKR161HchtHkVHCvaMgBt4nrBNJd");
    assertEquals(fromBase58Encoded("G6bMwVAfhSmqvnBY3rbjXDff8H7et743qthLDCqJ6Epg"),
        KaminoLendingPDAs.globalConfigPDA(PROGRAM).publicKey()
    );
    assertEquals(fromBase58Encoded("AjvDbP9GGNBtGwRctJtMpjZmpmXm9xVu2RDo78kumNXv"),
        KaminoLendingPDAs.referrerStatePDA(PROGRAM, referrer).publicKey()
    );
    assertEquals(fromBase58Encoded("471JKTKX3ZbnDnqJgGwi4X5V9mDTGaMPV16CN1HCb1gH"),
        KaminoLendingPDAs.referrerShortUrlPDA(PROGRAM, "egor".getBytes(US_ASCII)).publicKey()
    );
    final var owner = fromBase58Encoded("Bif5VVEGzREUR77BrhnAc2VXmAKVupnFVmvTnVKYFZWb");
    assertEquals(fromBase58Encoded("12A4NFBDfhk81VpwTWzMVwhPMgnxbiYNugVkvcCb7Cr1"),
        KaminoLendingPDAs.userMetadataPDA(PROGRAM, owner).publicKey()
    );
  }
}
