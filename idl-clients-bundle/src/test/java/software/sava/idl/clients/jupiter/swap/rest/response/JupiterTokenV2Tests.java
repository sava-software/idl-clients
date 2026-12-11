package software.sava.idl.clients.jupiter.swap.rest.response;

import org.junit.jupiter.api.Test;
import software.sava.core.accounts.PublicKey;
import systems.comodal.jsoniter.JsonIterator;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

final class JupiterTokenV2Tests {

  private static JupiterTokenV2 parseToken(final String json) {
    return JupiterTokenV2.parseToken(JsonIterator.parse(json));
  }

  private static TokenAudit parseAudit(final String json) {
    return TokenAudit.parse(JsonIterator.parse(json));
  }

  /// Jupiter sends `isSus` only as `true` (tokens.yaml; 6 of 4,028 live tokens on 2026-12-10, no other value), so the
  /// flag's value and its presence agree on every response. Reading the value also keeps an explicit `false` from
  /// flagging a token, should Jupiter ever send one.
  @Test
  void isSusIsTheFlagsValue() {
    assertFalse(parseAudit("{}").isSus());
    assertTrue(parseAudit("{\"isSus\":true}").isSus());
    assertFalse(parseAudit("{\"isSus\":false}").isSus());
  }

  @Test
  void devMintsAndDevMigrationsAreIndependent() {
    final var audit = parseAudit("{\"devMints\":3,\"devMigrations\":2}");
    assertEquals(3, audit.devMints());
    assertEquals(2, audit.devMigrations());
    assertEquals(new TokenAudit(false, false, false, 0, 0, 0, 0), parseAudit("{}"));
  }

  /// Jupiter's key is `graduatedPool`; nothing has ever sent `graduatePool`.
  @Test
  void graduatedPoolIsReadFromItsPublishedName() {
    final var pool = "B4VFURUHHzyt8YzBGBV9jiarBvjh1EbMAbRNBnNqaxUD";
    assertEquals(pool, parseToken("{\"graduatedPool\":\"" + pool + "\"}").graduatedPool());
    assertNull(parseToken("{\"graduatePool\":\"" + pool + "\"}").graduatedPool());
  }

  /// Jupiter leaves `usdPrice` out of about a third of tokens (1,415 of 3,842 `verified` tokens on 2026-12-10).
  @Test
  void anAbsentUsdPriceIsNaN() {
    final var token = parseToken("{}");
    assertTrue(Double.isNaN(token.usdPrice()));
    assertEquals(BigDecimal.ZERO, token.liquidity());
    assertEquals(147.5, parseToken("{\"usdPrice\":147.5}").usdPrice());
    assertEquals(0.0, parseToken("{\"usdPrice\":0}").usdPrice());
  }

  /// `/search` ranks its results, so the map keeps Jupiter's order.
  @Test
  void parseTokensKeepsTheResponseOrder() {
    final var order = List.of(
        "JUPyiwrYJFskUPiHa7hkeR8VUtAeFoSYbKedZNsDvCN",
        "EPjFWdd5AufqSSqeM2qN1xzybapC8G4wEGGkZwyTDt1v",
        "So11111111111111111111111111111111111111112",
        "DezXAZ8z7PnrnRJjz3wXBoRgixCa6xjnB7YaB1pPB263",
        "mSoLzYCxHdYgdzU16g5QSh3i5K3z3KZK7ytfqcJm7So"
    );
    final var json = order.stream()
        .map(mint -> "{\"id\":\"" + mint + "\"}")
        .reduce((a, b) -> a + ',' + b)
        .map(tokens -> '[' + tokens + ']')
        .orElseThrow();
    final var tokens = JupiterTokenV2.parseTokens(JsonIterator.parse(json));
    assertEquals(order, tokens.keySet().stream().map(PublicKey::toBase58).toList());
  }

  @Test
  void statsPreserveEachReportedMetric() {
    final var stats = JupiterTokenStats.parse(JsonIterator.parse("""
        {"priceChange":-1.25,"holderChange":2.5,"liquidityChange":-3.75,"volumeChange":4.5,
         "buyVolume":125.25,"sellVolume":236.5,"buyOrganicVolume":47.75,"sellOrganicVolume":58.25,
         "numBuys":71,"numSells":82,"numTraders":93,"numOrganicBuyers":24,"numNetBuyers":-15}
        """), Duration.ofHours(6));

    assertEquals(new JupiterTokenStats(
        Duration.ofHours(6), -1.25, 2.5, -3.75, 4.5,
        125.25, 236.5, 47.75, 58.25, 71, 82, 93, 24, -15
    ), stats);
  }
}
