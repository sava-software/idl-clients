package software.sava.idl.clients.jupiter.swap.rest;

import software.sava.core.accounts.PublicKey;
import software.sava.idl.clients.jupiter.swap.rest.response.JupiterTokenV2;
import software.sava.rpc.json.http.client.JsonHttpClient;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Collection;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import java.util.regex.Pattern;

final class JupiterTokenClientImpl extends JsonHttpClient implements JupiterTokenClient {

  private static final Function<HttpResponse<?>, Map<PublicKey, JupiterTokenV2>> TOKENS_V2 = applyGenericResponse(JupiterTokenV2::parseTokens);
  private static final Pattern PATH_IDENTIFIER = Pattern.compile("[A-Za-z0-9_-]+");

  private final URI v2TokenPath;
  private final URI v2RecentTokenPath;

  JupiterTokenClientImpl(final URI endpoint,
                         final HttpClient httpClient,
                         final Duration requestTimeout,
                         final UnaryOperator<HttpRequest.Builder> extendRequest,
                         final BiPredicate<HttpResponse<?>, byte[]> testResponse,
                         final URI v2TokenPath,
                         final URI v2RecentTokenPath) {
    super(endpoint, httpClient, requestTimeout, extendRequest, testResponse);
    this.v2TokenPath = v2TokenPath;
    this.v2RecentTokenPath = v2RecentTokenPath;
  }

  private CompletableFuture<Map<PublicKey, JupiterTokenV2>> queryTokens(final String finalPathSegment,
                                                                        final String encodedQuery) {
    final var url = v2TokenPath.resolve(finalPathSegment + "?query=" + encodedQuery);
    return sendGetRequest(url, TOKENS_V2);
  }

  private CompletableFuture<Map<PublicKey, JupiterTokenV2>> queryTokens(final String finalPathSegment,
                                                                        final Collection<String> encodedQueries) {
    return queryTokens(finalPathSegment, String.join(",", encodedQueries));
  }

  @Override
  public CompletableFuture<Map<PublicKey, JupiterTokenV2>> search(final String encodedQuery) {
    return queryTokens("search", encodedQuery);
  }

  @Override
  public CompletableFuture<Map<PublicKey, JupiterTokenV2>> search(final Collection<String> encodedQueries) {
    return queryTokens("search", encodedQueries);
  }

  @Override
  public CompletableFuture<Map<PublicKey, JupiterTokenV2>> forTag(final String encodedTag) {
    return queryTokens("tag", encodedTag);
  }

  @Override
  public CompletableFuture<Map<PublicKey, JupiterTokenV2>> forCategory(final String category, final String interval) {
    return sendGetRequest(v2TokenPath.resolve(categoryPath(category, interval)), TOKENS_V2);
  }

  @Override
  public CompletableFuture<Map<PublicKey, JupiterTokenV2>> forCategory(final String category,
                                                                       final String interval,
                                                                       final int limit) {
    final var url = v2TokenPath.resolve(categoryPath(category, interval) + "?limit=" + limit);
    return sendGetRequest(url, TOKENS_V2);
  }

  private static String categoryPath(final String category, final String interval) {
    requirePathIdentifier("category", category);
    requirePathIdentifier("interval", interval);
    return category + '/' + interval;
  }

  private static void requirePathIdentifier(final String parameter, final String value) {
    if (value == null || !PATH_IDENTIFIER.matcher(value).matches()) {
      throw new IllegalArgumentException(parameter + " must contain only ASCII letters, digits, hyphens or underscores");
    }
  }

  @Override
  public CompletableFuture<Map<PublicKey, JupiterTokenV2>> recentTokens() {
    return sendGetRequest(v2RecentTokenPath, TOKENS_V2);
  }
}
