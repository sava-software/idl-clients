package software.sava.idl.clients.tokensxyz.rest.response;

import systems.comodal.jsoniter.JsonIterator;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.OptionalInt;
import java.util.OptionalLong;
import java.util.function.Function;

/// Readers for the values tokens.xyz sends as an explicit null when it does not know them.
final class TokensXyzJson {

  /// Later than any Unix time in seconds and earlier than any in milliseconds that a market can carry.
  private static final long FIRST_MILLISECONDS = 100_000_000_000L;

  static OptionalInt readOptionalInt(final JsonIterator ji) {
    final var value = ji.readBigDecimal();
    return value == null ? OptionalInt.empty() : OptionalInt.of(value.intValueExact());
  }

  static OptionalLong readOptionalLong(final JsonIterator ji) {
    final var value = ji.readBigDecimal();
    return value == null ? OptionalLong.empty() : OptionalLong.of(value.longValueExact());
  }

  /// The API documents every timestamp as Unix milliseconds, but sends the `asOf` of a `coingecko` or `stock` reference
  /// market in seconds and that of a `prestocks` one in milliseconds (observed 2026-12-30), so the size decides.
  static Instant readTimestamp(final JsonIterator ji) {
    final var value = ji.readBigDecimal();
    if (value == null) {
      return null;
    } else {
      final long timestamp = value.longValueExact();
      return timestamp < FIRST_MILLISECONDS ? Instant.ofEpochSecond(timestamp) : Instant.ofEpochMilli(timestamp);
    }
  }

  /// In the order sent.
  static <V> Map<String, V> readMap(final JsonIterator ji, final Function<JsonIterator, V> valueParser) {
    return ji.readMap(new LinkedHashMap<>(), String::new, (_, value) -> valueParser.apply(value));
  }

  private TokensXyzJson() {
  }
}
