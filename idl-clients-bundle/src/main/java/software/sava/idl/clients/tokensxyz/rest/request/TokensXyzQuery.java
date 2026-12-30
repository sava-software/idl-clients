package software.sava.idl.clients.tokensxyz.rest.request;

import java.net.URLEncoder;

import static java.nio.charset.StandardCharsets.UTF_8;

/// A URL query without its leading `?`, encoding every value it is given.
final class TokensXyzQuery {

  private final StringBuilder query = new StringBuilder();

  /// A null value is left out.
  TokensXyzQuery add(final String name, final String value) {
    if (value != null) {
      if (!query.isEmpty()) {
        query.append('&');
      }
      query.append(name).append('=').append(URLEncoder.encode(value, UTF_8));
    }
    return this;
  }

  /// Zero is left out: it is every number's unset value.
  TokensXyzQuery add(final String name, final int value) {
    return value == 0 ? this : add(name, Integer.toString(value));
  }

  @Override
  public String toString() {
    return query.toString();
  }
}
