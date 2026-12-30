package software.sava.idl.clients.jupiter.swap.rest;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;

/// Covers the Jupiter token API client against an in-JVM HTTP server.
///
/// Every method here is a path builder: the response parsing is shared, so what
/// distinguishes `search` from `forTag` from `forCategory` is only the URL each
/// one resolves. A wrong segment or a query parameter attached to the wrong path
/// still returns a well-formed token map — from the wrong endpoint — so the
/// tests assert the exact path and query rather than just the parsed result.
final class JupiterTokenClientTests extends JupiterRestTests {

  private final JupiterTokenClient client = buildClient();

  private JupiterTokenClient buildClient() {
    final var builder = JupiterTokenClient.build();
    builder.httpClient(HTTP_CLIENT);
    builder.endpoint(endpoint);
    builder.apiKey("test-api-key");
    return builder.createClient();
  }

  private static final String WSOL = "So11111111111111111111111111111111111111112";
  private static final String USDC = "EPjFWdd5AufqSSqeM2qN1xzybapC8G4wEGGkZwyTDt1v";

  private static final String TOKENS = """
      [
        {"id":"%s","name":"Wrapped SOL","symbol":"SOL","decimals":9,
         "usdPrice":147.48,"holderCount":100,"liquidity":621679197.67},
        {"id":"%s","name":"USD Coin","symbol":"USDC","decimals":6,
         "usdPrice":0.9999,"holderCount":200,"liquidity":522175174.66}
      ]""".formatted(WSOL, USDC);

  /// `search` takes either a single query string or a collection, which is
  /// joined with commas onto the same `search` path.
  @Test
  void searchJoinsACollectionOntoTheSearchPath() {
    expectGet("/tokens/v2/search?query=SOL", TOKENS);
    final var single = client.search("SOL").join();
    assertEquals(2, single.size());

    // the collection overload comma-joins rather than issuing one request each
    expectGet("/tokens/v2/search?query=SOL,USDC", TOKENS);
    final var multiple = client.search(List.of("SOL", "USDC")).join();
    assertEquals(2, multiple.size());

    // an empty collection still resolves the search path, with an empty query
    expectGet("/tokens/v2/search?query=", "[]");
    assertTrue(client.search(List.<String>of()).join().isEmpty());
  }

  /// `forTag` shares `search`'s query-parameter shape but a different final
  /// segment — swapping the two would silently return tag results for a search.
  @Test
  void forTagUsesTheTagSegmentNotSearch() {
    expectGet("/tokens/v2/tag?query=verified", TOKENS);
    final var tagged = client.forTag("verified").join();

    assertEquals(2, tagged.size());
    // the parsed map is keyed by mint
    assertTrue(tagged.keySet().stream().anyMatch(k -> k.toBase58().equals(WSOL)));
    assertTrue(tagged.keySet().stream().anyMatch(k -> k.toBase58().equals(USDC)));

    final var sol = tagged.entrySet().stream()
        .filter(e -> e.getKey().toBase58().equals(WSOL))
        .findFirst().orElseThrow().getValue();
    assertEquals("Wrapped SOL", sol.name());
    assertEquals("SOL", sol.symbol());
    assertEquals(9, sol.decimals());
  }

  /// `forCategory` is the odd one out: category and interval are *path*
  /// segments and the limit is a query parameter, so its three arguments each
  /// land somewhere different. Transposing category and interval yields a valid
  /// URL for a different listing.
  @Test
  void forCategoryPutsCategoryAndIntervalInThePathAndLimitInTheQuery() {
    expectGet("/tokens/v2/toporganicscore/24h?limit=50", TOKENS);
    assertEquals(2, client.forCategory("toporganicscore", "24h", 50).join().size());

    // each argument moves independently
    expectGet("/tokens/v2/toptraded/1h?limit=10", TOKENS);
    assertEquals(2, client.forCategory("toptraded", "1h", 10).join().size());

    // the limit really is rendered as a decimal, not padded or reordered
    expectGet("/tokens/v2/toporganicscore/24h?limit=1", TOKENS);
    assertNotNull(client.forCategory("toporganicscore", "24h", 1).join());

    expectGet("/tokens/v2/new-Cat_2/48h_roll-up?limit=5", "[]");
    assertTrue(client.forCategory("new-Cat_2", "48h_roll-up", 5).join().isEmpty());
  }

  @Test
  void forCategoryCanUseTheServerDefaultLimit() {
    final var tokenClient = buildClient();
    expectGet("/tokens/v2/stocks/24h", TOKENS);
    assertEquals(2, tokenClient.forCategory("stocks", "24h").join().size());
    assertThrows(IllegalArgumentException.class, () -> tokenClient.forCategory("invalid/category", "24h"));
  }

  @Test
  void forCategoryRejectsValuesThatAreNotPathIdentifiers() {
    final var tokenClient = buildClient();
    for (final var value : new String[]{null, "", "two parts", "two/parts", "dots.in.name", "percent%20", "label?value"}) {
      final var category = assertThrows(IllegalArgumentException.class, () -> tokenClient.forCategory(value, "24h", 1));
      final var interval = assertThrows(IllegalArgumentException.class, () -> tokenClient.forCategory("toptraded", value, 1));
      assertTrue(category.getMessage().startsWith("category "), category::getMessage);
      assertTrue(interval.getMessage().startsWith("interval "), interval::getMessage);
    }
  }

  /// `recentTokens` hits its own fixed endpoint rather than resolving against
  /// the shared token path, so it takes no query at all.
  @Test
  void recentTokensUsesItsOwnEndpoint() {
    expectGet("/tokens/v2/recent", TOKENS);
    assertEquals(2, client.recentTokens().join().size());

    // an empty listing parses to an empty map rather than null
    expectGet("/tokens/v2/recent", "[]");
    assertTrue(client.recentTokens().join().isEmpty());
  }

  /// The shared client field initializes once under `PER_CLASS`, so PIT
  /// attributes the builder's `setURLs` coverage to whichever test runs first —
  /// which can never pair the URL wiring with the request each URL serves (the
  /// same instability as coverage attributed to a field initializer). Building
  /// the client inside the test body makes each resolved path's mutant die
  /// against the request that exercises it.
  @Test
  void urlWiringIsCoveredFromInsideTheTest() {
    final var builder = JupiterTokenClient.build();
    builder.httpClient(HTTP_CLIENT);
    builder.endpoint(endpoint);
    builder.apiKey("test-api-key");
    final var fresh = builder.createClient();

    // v2RecentTokenPath = endpoint.resolve("/tokens/v2/recent")
    expectGet("/tokens/v2/recent", TOKENS);
    assertEquals(2, fresh.recentTokens().join().size());

    // v2TokenPath = endpoint.resolve("/tokens/v2/") anchors every other path
    expectGet("/tokens/v2/search?query=SOL", TOKENS);
    assertEquals(2, fresh.search("SOL").join().size());
  }

  /// A key is optional. Without one — or with a blank one — the client builds
  /// and its requests carry no `x-api-key` header, which Jupiter serves as
  /// keyless traffic; a configured key is sent as given; and a caller's
  /// `extendRequest` applies either way. Each scenario builds a fresh client
  /// inside the test and reads the headers of its one request.
  @Test
  void keylessAcceptanceOnTheTokenClient() {
    record Scenario(String name,
                    Consumer<JupiterClientBuilder<?>> configure,
                    List<String> apiKey,
                    List<String> caller) {
    }
    final var scenarios = List.of(
        new Scenario("apiKey never called", builder -> {
        }, List.of(), List.of()
        ),
        new Scenario("blank apiKey", builder -> builder.apiKey("   "), List.of(), List.of()),
        new Scenario("apiKey", builder -> builder.apiKey("real-key"), List.of("real-key"), List.of()),
        new Scenario("extendRequest without a key",
            builder -> builder.extendRequest(r -> r.header("x-caller", "1")),
            List.of(), List.of("1")
        ),
        new Scenario("extendRequest and apiKey", builder -> {
          builder.extendRequest(r -> r.header("x-caller", "1"));
          builder.apiKey("real-key");
        }, List.of("real-key"), List.of("1")
        )
    );

    for (final var scenario : scenarios) {
      final var builder = JupiterTokenClient.build();
      builder.httpClient(HTTP_CLIENT);
      builder.endpoint(endpoint);
      scenario.configure().accept(builder);
      final var tokenClient = assertDoesNotThrow(builder::createClient, scenario.name());

      expectGet("/tokens/v2/recent", "[]");
      lastRequestHeaders = null;
      assertTrue(tokenClient.recentTokens().join().isEmpty(), scenario.name());

      final var headers = lastRequestHeaders;
      assertNotNull(headers, scenario.name());
      assertEquals(scenario.apiKey(), headers.allValues("x-api-key"), scenario.name());
      assertEquals(scenario.caller(), headers.allValues("x-caller"), scenario.name());
    }
  }

  /// Query values are the caller's URL-encoded components, sent as given; the collection overload adds literal
  /// commas, so an encoded comma inside a value stays encoded.
  @Test
  void searchAndForTagSendEncodedValuesAsGiven() {
    final var tokenClient = buildClient();
    expectGet("/tokens/v2/search?query=Wrapped%20SOL%26%23%2B%25", "[]");
    assertTrue(tokenClient.search("Wrapped%20SOL%26%23%2B%25").join().isEmpty());

    expectGet("/tokens/v2/search?query=" + WSOL + ',' + USDC + ",a%2Cb", TOKENS);
    assertEquals(2, tokenClient.search(List.of(WSOL, USDC, "a%2Cb")).join().size());

    expectGet("/tokens/v2/tag?query=lst%20staked", "[]");
    assertTrue(tokenClient.forTag("lst%20staked").join().isEmpty());
  }
}
