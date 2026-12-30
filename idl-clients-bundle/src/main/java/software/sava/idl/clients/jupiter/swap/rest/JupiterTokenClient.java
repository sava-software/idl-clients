package software.sava.idl.clients.jupiter.swap.rest;

import software.sava.core.accounts.PublicKey;
import software.sava.idl.clients.jupiter.swap.rest.response.JupiterTokenV2;

import java.net.URI;
import java.util.Collection;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public interface JupiterTokenClient {

  static JupiterTokenClient.Builder build() {
    return new Builder();
  }

  URI endpoint();

  /// Tokens matching a symbol, name or mint, or a comma-separated list of mints. `encodedQuery` is sent as given, so
  /// URL-encode it, such as `Wrapped%20SOL`.
  CompletableFuture<Map<PublicKey, JupiterTokenV2>> search(final String encodedQuery);

  /// [#search(String)] for the values joined with literal commas; URL-encode each value.
  CompletableFuture<Map<PublicKey, JupiterTokenV2>> search(final Collection<String> encodedQueries);

  /// The tokens tagged with `encodedTag`, which is sent as given, so URL-encode it.
  CompletableFuture<Map<PublicKey, JupiterTokenV2>> forTag(final String encodedTag);

  /// The top tokens of a category over an interval, using Jupiter's default limit.
  CompletableFuture<Map<PublicKey, JupiterTokenV2>> forCategory(final String category, final String interval);

  /// The top `limit` tokens of a category over an interval, such as `toptraded` over `24h`.
  ///
  /// @throws IllegalArgumentException if `category` or `interval` is not ASCII letters, digits, hyphens and
  ///                                  underscores, since each is a path segment
  CompletableFuture<Map<PublicKey, JupiterTokenV2>> forCategory(final String category,
                                                                final String interval,
                                                                final int limit);

  CompletableFuture<Map<PublicKey, JupiterTokenV2>> recentTokens();

  class Builder extends JupiterClientBuilder<JupiterTokenClient> {

    protected URI v2TokenPath;
    protected URI v2RecentTokenPath;

    protected void setURLs() {
      if (endpoint == null) {
        endpoint = URI.create("https://api.jup.ag");
      }
      this.v2TokenPath = endpoint.resolve("/tokens/v2/");
      this.v2RecentTokenPath = endpoint.resolve("/tokens/v2/recent");
    }

    @Override
    public JupiterTokenClient createClient() {
      setDefaults();
      setURLs();
      return new JupiterTokenClientImpl(
          endpoint,
          httpClient,
          requestTimeout,
          extendRequest(),
          testResponse,
          v2TokenPath,
          v2RecentTokenPath
      );
    }
  }
}
