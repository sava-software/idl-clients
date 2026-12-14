package software.sava.idl.clients.jupiter.swap.rest.response;

import org.junit.jupiter.api.Test;
import software.sava.idl.clients.jupiter.swap.rest.request.JupiterSwapBuildRequest;
import software.sava.idl.clients.jupiter.swap.rest.request.JupiterSwapOrderRequest;
import systems.comodal.jsoniter.JsonIterator;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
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
    final var order = List.of(JupiterSwapOrderRequest.parseRequest(JsonIterator.parse(body)).serialize().split("&"));
    assertTrue(order.contains("referralFee=50"), order.toString());
  }

  private static void assertFixtureSeed(final String name, final int selector, final String fixture) {
    final byte[] seed = seed(name);
    assertEquals(selector, seed[0], name + " no longer leads with selector " + selector);
    assertArrayEquals(fixture.getBytes(UTF_8), Arrays.copyOfRange(seed, 1, seed.length),
                      name + " is no longer the fixture it was copied from");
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
