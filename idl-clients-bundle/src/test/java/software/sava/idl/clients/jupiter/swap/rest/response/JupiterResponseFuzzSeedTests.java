package software.sava.idl.clients.jupiter.swap.rest.response;

import org.junit.jupiter.api.Test;
import software.sava.idl.clients.jupiter.swap.gen.types.Swap;
import software.sava.idl.clients.jupiter.swap.rest.request.JupiterSwapBuildRequest;
import software.sava.idl.clients.jupiter.swap.rest.request.JupiterSwapOrderRequest;
import systems.comodal.jsoniter.JsonIterator;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.*;
import static software.sava.idl.clients.jupiter.swap.rest.response.JupiterSwapV2TestFixtures.*;

/// Holds `jupiterResponse` fuzz seeds to what they are for where [JupiterResponseFuzz], which
/// tolerates a rejection, would let a seed stop doing it unnoticed.
final class JupiterResponseFuzzSeedTests {

  /// A Swap API V2 seed is its parser's selector byte and then a fixture, byte for byte, so a
  /// fixture that follows the API takes its seed along: write the fixture's bytes after the
  /// selector byte again.
  @Test
  void swapV2SeedsAreTheFixtureBodies() {
    assertFixtureSeed("10-swap-build", 10, BUILD);
    assertFixtureSeed("10-swap-build-v1", 10, BUILD_V1);
    assertFixtureSeed("10-swap-build-minimal", 10, BUILD_MINIMAL);
    assertFixtureSeed("10-swap-build-stray-compute-budget", 10, BUILD_STRAY_COMPUTE_BUDGET);
    assertFixtureSeed("11-swap-order", 11, ORDER_METIS);
    assertFixtureSeed("11-swap-order-build-failed", 11, ORDER_RFQ_BUILD_FAILED);
    assertFixtureSeed("11-swap-order-quote-only", 11, ORDER_QUOTE_ONLY);
    assertFixtureSeed("13-execute-success", 13, EXECUTE_SUCCESS);
  }

  @Test
  void tokenArrayReachesTheNestedReaders() {
    final var seed = seed("07-tokens");
    assertEquals(7, seed[0]);
    final var tokens = JupiterTokenV2.parseTokens(JsonIterator.parse(Arrays.copyOfRange(seed, 1, seed.length)));
    final var token = tokens.get(USDC_KEY);
    assertEquals("BJE5MMbqXjVwjAF7oxwPYXnTXDyspzZyt4vwenNw5ruG", token.mintAuthority().toBase58());
    assertEquals(4.25, token.apy().jupEarn());
    assertTrue(token.audit().isSus());
    assertEquals(5, token.audit().devMints());
    assertEquals(3, token.audit().devMigrations());
    assertEquals(52, token.tokenStats().getFirst().numBuys());
    assertEquals("example", tokens.get(WSOL_KEY).launchpad());
    assertEquals("met-dbc", tokens.get(WSOL_KEY).metaLaunchpad());
    assertTrue(Double.isNaN(tokens.get(WSOL_KEY).apy().jupEarn()));
    assertTrue(Double.isNaN(tokens.get(WSOL_KEY).usdPrice()));
  }

  /// The route plan and instruction data from a SOL to USDC build on 2026-12-30, with the account list elided.
  @Test
  void dynamicBuildPreservesTheQuotedSplitIncludingUnusedVenues() {
    final var seed = seed("10-dynamic-build");
    assertEquals(10, seed[0]);
    final var body = Arrays.copyOfRange(seed, 1, seed.length);
    final var build = JupiterSwapBuild.parse(JsonIterator.parse(body));
    final var step = build.routePlan().getFirst();
    assertTrue(step.dynamicSwap());
    assertEquals("DynamicSwap11111111111111111111111111111112", step.ammKey());
    assertEquals("Dynamic Swap", step.label());
    assertEquals(List.of(
            new JupiterSwapCandidate("8FnX3xo2yYw3EUE6w3nQA4GfXGS9wpK6oj3veJpbFzLo", "BisonFi", 5_952_648_949L, BigDecimal.valueOf(10000)),
            new JupiterSwapCandidate("FnhxUP3dcQbypCUmGWw55ijxPBxifPT558UQSCYDfcCU", "Scorch", 5_951_529_000L, BigDecimal.ZERO),
            new JupiterSwapCandidate("GMCJvYGf5Ex2ARiMquaBDqU6iKM8uiEQkB8jCnoNfHpC", "GoonFi V2", 5_948_689_800L, BigDecimal.ZERO),
            new JupiterSwapCandidate("BwNJma5cJzn9jobrsc4d7UuWHekjai1B7oUdRzRnVqAM", "ZeroFi", 5_947_880_847L, BigDecimal.ZERO)
        ), step.candidateSwaps()
    );
    assertThrows(UnsupportedOperationException.class, () -> step.candidateSwaps().removeFirst());
    final var data = build.readSwapInstructionData();
    assertEquals(100_000_000_000L, data.inAmount());
    assertEquals(step.outAmount(), data.quotedOutAmount());
    final var dynamic = assertInstanceOf(Swap.DynamicV2.class, data.routePlan()[0].swap());
    assertEquals(step.candidateSwaps().size(), dynamic.candidateSwaps().length);
    for (int i = 0; i < dynamic.candidateSwaps().length; i++) {
      assertEquals(step.candidateSwaps().get(i).bps().longValueExact(), dynamic.candidateSwaps()[i].bps());
    }
  }

  /// An order whose `lastValidBlockHeight` is a bare `1e999999999`: the order parser refuses
  /// the exponent instead of expanding it.
  @Test
  void theExponentBombSeedIsRefusedByTheOrderParser() {
    final byte[] seed = seed("11-swap-order-exponent-bomb");
    assertEquals(11, seed[0]);
    final byte[] body = Arrays.copyOfRange(seed, 1, seed.length);
    assertTrue(new String(body, UTF_8).contains("\"lastValidBlockHeight\":1e999999999"));
    assertThrows(ArithmeticException.class, () -> JupiterSwapOrder.parse(JsonIterator.parse(body)));
  }

  /// One request object for both request parsers: each reads its own endpoint's keys, skips
  /// the ones only the other endpoint takes, and has every parameter its query requires.
  @Test
  void theSharedRequestSeedSerializesForBothEndpoints() {
    final byte[] seed = seed("12-swap-requests");
    assertEquals(12, seed[0]);
    final byte[] body = Arrays.copyOfRange(seed, 1, seed.length);
    final var build = List.of(JupiterSwapBuildRequest.parseRequest(JsonIterator.parse(body)).serialize().split("&"));
    assertTrue(build.contains("maxAccounts=40"), build.toString());
    assertTrue(build.containsAll(List.of("dynamicSwap=false", "perHopSlippage=solana%3Aauto%2Cstable%3Aauto",
            "attestFlow=true", "transactionVersion=1"
        )), build.toString()
    );
    final var order = List.of(JupiterSwapOrderRequest.parseRequest(JsonIterator.parse(body)).serialize().split("&"));
    assertTrue(order.contains("referralFee=50"), order.toString());
    assertTrue(order.stream().noneMatch(pair -> pair.startsWith("dynamicSwap=") || pair.startsWith("perHopSlippage=")
        || pair.startsWith("attestFlow=") || pair.startsWith("transactionVersion=")), order.toString()
    );
  }

  private static void assertFixtureSeed(final String name, final int selector, final String fixture) {
    final byte[] seed = seed(name);
    assertEquals(selector, seed[0], name + " no longer leads with selector " + selector);
    assertArrayEquals(fixture.getBytes(UTF_8), Arrays.copyOfRange(seed, 1, seed.length),
        name + " is no longer the fixture it was copied from"
    );
  }

  private static byte[] seed(final String name) {
    try (final var in = Objects.requireNonNull(
        JupiterResponseFuzzSeedTests.class.getResourceAsStream("/fuzz/jupiterResponse/" + name), name)) {
      return in.readAllBytes();
    } catch (final IOException e) {
      throw new UncheckedIOException(e);
    }
  }
}
