package software.sava.idl.clients.jupiter.swap;

import org.junit.jupiter.api.Test;
import software.sava.core.accounts.PublicKey;
import software.sava.core.accounts.meta.AccountMeta;
import software.sava.core.tx.Instruction;
import software.sava.idl.clients.core.gen.SerDe;
import software.sava.idl.clients.core.gen.SerDeUtil;
import software.sava.idl.clients.jupiter.swap.gen.JupiterProgram;
import software.sava.idl.clients.jupiter.swap.gen.types.HopSlippage;
import software.sava.idl.clients.jupiter.swap.gen.types.RoutePlanStepV2;
import software.sava.idl.clients.jupiter.swap.gen.types.Swap;
import software.sava.idl.clients.jupiter.swap.rest.response.JupiterQuote;
import software.sava.idl.clients.jupiter.swap.rest.response.JupiterSwapIx;

import java.io.IOException;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.*;
import static software.sava.idl.clients.jupiter.swap.gen.JupiterProgram.*;

final class RouteV2DataTests {

  private static final RoutePlanStepV2[] NO_STEPS = new RoutePlanStepV2[0];

  private static JupiterQuote quote(final long inAmount, final long outAmount) {
    return new JupiterQuote(null, inAmount, null, outAmount, 0L, null, 0, null, null, List.of(), 0L, 0d, null);
  }

  private static byte[] routeData(final boolean shared) {
    return routeIxData(shared, false, NO_STEPS).write();
  }

  private static SerDe routeIxData(final boolean shared, final boolean attested, final RoutePlanStepV2[] steps) {
    if (attested) {
      final var attestation = new byte[JupiterProgram.RouteWithAttestationIxData.ATTESTATION_LEN];
      Arrays.fill(attestation, (byte) 0xAB);
      if (shared) {
        return new JupiterProgram.SharedAccountsRouteWithAttestationIxData(
            SHARED_ACCOUNTS_ROUTE_WITH_ATTESTATION_DISCRIMINATOR, 1, 100L, 300L, 50, 25, 10, steps, attestation);
      }
      return new JupiterProgram.RouteWithAttestationIxData(
          ROUTE_WITH_ATTESTATION_DISCRIMINATOR, 100L, 300L, 50, 25, 10, steps, attestation);
    }
    if (shared) {
      return new JupiterProgram.SharedAccountsRouteV2IxData(
          SHARED_ACCOUNTS_ROUTE_V_2_DISCRIMINATOR, 1, 100L, 300L, 50, 25, 10, steps);
    }
    return new JupiterProgram.RouteV2IxData(
        ROUTE_V_2_DISCRIMINATOR, 100L, 300L, 50, 25, 10, steps);
  }

  @Test
  void readDataAcceptsExactInRoutesWithAndWithoutPerHopSlippage() {
    final RoutePlanStepV2[] steps = {
        new RoutePlanStepV2(Swap.PumpSwapBuyV3.INSTANCE, 10_000, 0, 1),
        new RoutePlanStepV2(new Swap.Riptide(true), 10_000, 1, 2)
    };
    final HopSlippage[] limits = {new HopSlippage(150L, 20), new HopSlippage(300L, 10_000)};
    for (final boolean shared : new boolean[]{false, true}) {
      for (final boolean attested : new boolean[]{false, true}) {
        final var ixData = routeIxData(shared, attested, steps);
        final String variant = "shared=" + shared + ", attested=" + attested;
        assertRoute(RouteV2Data.readData(ixData.write(), 0), steps, variant);

        final int offset = 5;
        final byte[] data = new byte[offset + ixData.l() + SerDeUtil.lenVector(4, limits)];
        ixData.write(data, offset);
        SerDeUtil.writeVector(4, limits, data, offset + ixData.l());
        assertRoute(RouteV2Data.readData(data, offset), steps, variant + " with hop limits");
      }
    }
  }

  private static void assertRoute(final RouteV2Data route, final RoutePlanStepV2[] steps, final String variant) {
    assertEquals(100L, route.inAmount(), variant);
    assertEquals(300L, route.quotedOutAmount(), variant);
    assertEquals(50, route.slippageBps(), variant);
    assertEquals(25, route.platformFeeBps(), variant);
    assertEquals(10, route.positiveSlippageBps(), variant);
    assertArrayEquals(steps, route.routePlan(), variant);
  }

  @Test
  void readDataRejectsTruncatedAttestation() {
    for (final boolean shared : new boolean[]{false, true}) {
      final var ixData = routeIxData(shared, true, NO_STEPS);
      final byte[] data = Arrays.copyOf(ixData.write(), ixData.l() - 1);
      assertThrows(IndexOutOfBoundsException.class, () -> RouteV2Data.readData(data, 0), "shared=" + shared);
    }
  }

  @Test
  void readDataRejectsOtherDiscriminators() {
    final byte[] data = routeData(false);
    JupiterProgram.SHARED_ACCOUNTS_EXACT_OUT_ROUTE_V_2_DISCRIMINATOR.write(data, 0);
    assertThrows(UnsupportedOperationException.class, () -> RouteV2Data.readData(data, 0));
  }

  /// All three comparisons participate: the expected input against the route,
  /// the expected input against the quote, and the route's quoted output
  /// against the quote's output.
  @Test
  void amountsMatchComparesAllThreeAmounts() {
    final var route = RouteV2Data.readData(routeData(false), 0);

    assertTrue(route.amountsMatch(100L, quote(100L, 300L)));
    assertFalse(route.amountsMatch(101L, quote(101L, 300L)), "expectedIn must match the route's inAmount");
    assertFalse(route.amountsMatch(100L, quote(101L, 300L)), "expectedIn must match the quote's inAmount");
    assertFalse(route.amountsMatch(100L, quote(100L, 301L)), "quoted out must match the quote's outAmount");
    assertFalse(route.amountsMatch(101L, quote(100L, 300L)));
  }

  /// The price helpers delegate with `(inAmount, inDecimals, quotedOutAmount,
  /// outDecimals)` in that order — asymmetric decimals make a transposition
  /// visible, and the inverse must be the reciprocal orientation.
  @Test
  void priceHelpersDelegateWithTheAmountsInOrder() {
    final var route = RouteV2Data.readData(routeData(false), 0);
    final var mathContext = MathContext.DECIMAL64;

    assertEquals(
        JupiterSwapUtil.quotePrice(100L, 2, 300L, 5, RoundingMode.HALF_EVEN),
        route.quotePrice(2, 5, RoundingMode.HALF_EVEN)
    );
    assertEquals(
        JupiterSwapUtil.quotePrice(100L, 2, 300L, 5, mathContext),
        route.quotePrice(2, 5, mathContext)
    );
    assertEquals(
        JupiterSwapUtil.inverseQuotePrice(100L, 2, 300L, 5, RoundingMode.HALF_EVEN),
        route.inverseQuotePrice(2, 5, RoundingMode.HALF_EVEN)
    );
    assertEquals(
        JupiterSwapUtil.inverseQuotePrice(100L, 2, 300L, 5, mathContext),
        route.inverseQuotePrice(2, 5, mathContext)
    );
    assertNotEquals(route.quotePrice(2, 5, mathContext), route.inverseQuotePrice(2, 5, mathContext));
  }

  /// The REST quote exposes the same four helpers over its own amounts.
  @Test
  void jupiterQuotePriceHelpersDelegateWithTheAmountsInOrder() {
    final var quote = quote(100L, 300L);
    final var mathContext = MathContext.DECIMAL64;

    assertEquals(
        JupiterSwapUtil.quotePrice(100L, 2, 300L, 5, RoundingMode.HALF_EVEN),
        quote.quotePrice(2, 5, RoundingMode.HALF_EVEN)
    );
    assertEquals(
        JupiterSwapUtil.quotePrice(100L, 2, 300L, 5, mathContext),
        quote.quotePrice(2, 5, mathContext)
    );
    assertEquals(
        JupiterSwapUtil.inverseQuotePrice(100L, 2, 300L, 5, RoundingMode.HALF_EVEN),
        quote.inverseQuotePrice(2, 5, RoundingMode.HALF_EVEN)
    );
    assertEquals(
        JupiterSwapUtil.inverseQuotePrice(100L, 2, 300L, 5, mathContext),
        quote.inverseQuotePrice(2, 5, mathContext)
    );
  }

  @Test
  void toStringCarriesEveryField() {
    final var route = RouteV2Data.readData(routeData(false), 0);
    final var rendered = route.toString();
    assertTrue(rendered.contains("inAmount=100"), rendered);
    assertTrue(rendered.contains("quotedOutAmount=300"), rendered);
    assertTrue(rendered.contains("slippageBps=50"), rendered);
    assertTrue(rendered.contains("platformFeeBps=25"), rendered);
    assertTrue(rendered.contains("positiveSlippageBps=10"), rendered);
  }

  /// `JupiterSwapIx.readData` parses the route out of the instruction it
  /// wraps, honouring the instruction's own data offset.
  @Test
  void swapIxReadsItsRouteData() {
    final var program = AccountMeta.createInvoked(PublicKey.NONE);
    final var swapIx = new JupiterSwapIx(
        Instruction.createInstruction(program, List.of(), routeData(true)),
        List.of()
    );
    final var route = swapIx.readData();
    assertEquals(100L, route.inAmount());
    assertEquals(300L, route.quotedOutAmount());
  }

  /// A malformed optional value is a parser rejection, regardless of which
  /// RuntimeException communicates it. This minimized fuzz finding reaches an invalid
  /// DefiTuna option-presence tag and used to escape the harness's narrow catch.
  @Test
  void fuzzHarnessRejectsAnInvalidDefiTunaOptionTag() throws IOException {
    final byte[] seed = routeV2FuzzSeed("invalid-defi-tuna-option-tag");
    final var rejected = assertThrows(RuntimeException.class,
        () -> RouteV2Data.readData(RouteV2DataFuzz.instructionData(seed), 0)
    );
    assertTrue(rejected.getMessage().startsWith("Invalid presence tag 223"), rejected.getMessage());
    assertDoesNotThrow(() -> RouteV2DataFuzz.fuzzerTestOneInput(seed));
  }

  /// An unknown nested enum ordinal is deliberately represented as null by SerDeUtil.
  /// BisonFiPredict's fixed l() lets that sentinel survive parsing, so the harness must
  /// reject it before exercising the fixed-point write invariant.
  @Test
  void fuzzHarnessRejectsAnUnknownBisonFiPredictSide() throws IOException {
    final byte[] seed = routeV2FuzzSeed("unknown-bison-fi-predict-side");
    final var route = RouteV2Data.readData(RouteV2DataFuzz.instructionData(seed), 0);
    assertNull(((Swap.BisonFiPredict) route.routePlan()[0].swap()).side());
    assertDoesNotThrow(() -> RouteV2DataFuzz.fuzzerTestOneInput(seed));
  }

  /// WhaleStreetV2 has the same fixed-size shape as BisonFiPredict: an unknown Side
  /// survives read() and l() as null, but cannot be written back.
  @Test
  void fuzzHarnessRejectsAnUnknownWhaleStreetV2Side() throws IOException {
    final byte[] seed = routeV2FuzzSeed("unknown-whale-street-v2-side");
    final var route = RouteV2Data.readData(RouteV2DataFuzz.instructionData(seed), 0);
    assertNull(((Swap.WhaleStreetV2) route.routePlan()[0].swap()).side());
    assertDoesNotThrow(() -> RouteV2DataFuzz.fuzzerTestOneInput(seed));
  }

  /// The fuzz seeds that carry a route plan. A `Swap` ordinal that moved would read them as
  /// another venue or not at all, and the harness tolerates a rejection.
  @Test
  void seededRoutePlansDecodeAsTheirVenues() throws IOException {
    assertSeedRoute("single-step-unit-swap", 497_500_000L, 60_013_870_962L, 1500, 0,
        new RoutePlanStepV2(Swap.PumpSwapBuyV3.INSTANCE, 10_000, 0, 1)
    );
    assertSeedRoute("single-step-parameterized-swap", 228_018_821L, 16_918_515L, 500, 35,
        new RoutePlanStepV2(new Swap.Riptide(true), 10_000, 0, 1)
    );
    assertSeedRoute("shared-accounts-route", 400_000_000L, 5_372_235_336L, 0, 0,
        new RoutePlanStepV2(new Swap.GoonFiV3(true), 10_000, 0, 1)
    );
    assertSeedRoute("two-step-split-plan", 596_080_176_754L, 47_453_017L, 500, 50,
        new RoutePlanStepV2(Swap.PumpSwapSellV3WithCashbackClaim.INSTANCE, 5_000, 0, 1),
        new RoutePlanStepV2(Swap.PumpSwapBuyV3.INSTANCE, 5_000, 1, 2)
    );
    assertSeedRoute("attested-route", 228_018_821L, 16_918_515L, 500, 35,
        new RoutePlanStepV2(new Swap.Riptide(true), 10_000, 0, 1)
    );
    assertSeedRoute("shared-attested-route-with-hop-limits", 596_080_176_754L, 47_453_017L, 500, 50,
        new RoutePlanStepV2(Swap.PumpSwapSellV3WithCashbackClaim.INSTANCE, 5_000, 0, 1),
        new RoutePlanStepV2(Swap.PumpSwapBuyV3.INSTANCE, 5_000, 1, 2)
    );

    final byte[] shared = RouteV2DataFuzz.instructionData(routeV2FuzzSeed("shared-accounts-route"));
    assertEquals(7, JupiterProgram.SharedAccountsRouteV2IxData.read(shared, 0).id());
  }

  private static void assertSeedRoute(final String name,
                                      final long inAmount,
                                      final long quotedOutAmount,
                                      final int slippageBps,
                                      final int platformFeeBps,
                                      final RoutePlanStepV2... routePlan) throws IOException {
    final var route = RouteV2Data.readData(RouteV2DataFuzz.instructionData(routeV2FuzzSeed(name)), 0);
    assertEquals(inAmount, route.inAmount(), name);
    assertEquals(quotedOutAmount, route.quotedOutAmount(), name);
    assertEquals(slippageBps, route.slippageBps(), name);
    assertEquals(platformFeeBps, route.platformFeeBps(), name);
    assertEquals(0, route.positiveSlippageBps(), name);
    assertArrayEquals(routePlan, route.routePlan(), name);
  }

  private static byte[] routeV2FuzzSeed(final String name) throws IOException {
    try (var in = Objects.requireNonNull(
        RouteV2DataTests.class.getResourceAsStream("/fuzz/routeV2/" + name), name)) {
      return in.readAllBytes();
    }
  }
}
