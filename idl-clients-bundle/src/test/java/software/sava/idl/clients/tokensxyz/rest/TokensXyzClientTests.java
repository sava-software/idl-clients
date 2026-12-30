package software.sava.idl.clients.tokensxyz.rest;

import org.junit.jupiter.api.Test;
import software.sava.core.accounts.PublicKey;
import software.sava.idl.clients.jupiter.swap.rest.JupiterRestTests;
import software.sava.idl.clients.tokensxyz.rest.request.*;
import software.sava.idl.clients.tokensxyz.rest.response.MissingVariant;
import software.sava.rpc.json.http.response.HttpResponseException;

import java.net.URI;
import java.util.List;
import java.util.concurrent.CompletionException;

import static org.junit.jupiter.api.Assertions.*;

/// Pins the path, query and body each method sends, and that its answer goes to the matching parser.
final class TokensXyzClientTests extends JupiterRestTests {

  private static final PublicKey USDC = PublicKey.fromBase58Encoded("EPjFWdd5AufqSSqeM2qN1xzybapC8G4wEGGkZwyTDt1v");

  private final TokensXyzClient client = buildClient();

  private TokensXyzClient buildClient() {
    final var builder = TokensXyzClient.build();
    builder.httpClient(HTTP_CLIENT);
    builder.endpoint(endpoint);
    return builder.apiKey("test-api-key\n").createClient();
  }

  @Test
  void theHostedEndpointIsTheDefault() {
    assertEquals(URI.create("https://api.tokens.xyz"), TokensXyzClient.build().createClient().endpoint());
    assertEquals(endpoint, client.endpoint());
  }

  @Test
  void chains() {
    expectGet("/v2/chains", """
        {"chains":[{"id":"solana"},{"id":"base"}],"total":2}"""
    );
    assertEquals("base", client.chains().join().getLast().id());
    assertEquals(List.of("test-api-key"), lastRequestHeaders.allValues("x-api-key"));
  }

  @Test
  void assets() {
    expectGet("/v2/assets", """
        {"assets":[],"total":518}"""
    );
    assertEquals(518, client.assets(AssetsRequest.build().createRequest()).join().total());

    expectGet("/v2/assets?chain=base&limit=2", """
        {"assets":[{"assetId":"usd"}],"total":31}"""
    );
    final var page = client.assets(AssetsRequest.build().chain("base").limit(2).createRequest()).join();
    assertEquals("usd", page.assets().getFirst().assetId());

    expectGet("/v2/assets/usd", """
        {"assetId":"usd","resolvedBy":"assetId"}"""
    );
    assertEquals("assetId", client.asset("usd").join().resolvedBy());

    expectGet("/v2/assets/usd?include=pegHealth", """
        {"assetId":"usd"}"""
    );
    assertEquals("usd", client.asset("usd", AssetRequest.build().includePegHealth(true).createRequest()).join().assetId());

    expectGet("/v2/assets/tesla/variants?sort=liquidity", """
        {"assetId":"tesla","total":11}"""
    );
    final var request = AssetVariantsRequest.build().sort("liquidity").createRequest();
    assertEquals(11, client.assetVariants("tesla", request).join().total());
  }

  /// The API lists aliases such as these, so each has to arrive as the one path segment it is.
  @Test
  void anAliasIsEncodedAsOnePathSegment() {
    expectGet("/v2/assets/US%20Dollar", "{\"assetId\":\"usd\"}");
    assertEquals("usd", client.asset("US Dollar").join().assetId());
    expectGet("/v2/assets/usd%3Ausdg", "{\"assetId\":\"usd\"}");
    assertEquals("usd", client.asset("usd:usdg").join().assetId());
    expectGet("/v2/assets/...", "{\"assetId\":\"dots\"}");
    assertEquals("dots", client.asset("...").join().assetId());
    expectGet("/v2/assets/a%2B%2F%3F", "{\"assetId\":\"a\"}");
    assertEquals("a", client.asset("a+/?").join().assetId());
  }

  @Test
  void aPathSegmentThatResolvesToAnotherRouteIsRefused() {
    final var asset = AssetRequest.build().createRequest();
    final var variants = AssetVariantsRequest.build().createRequest();
    assertRefused("assetId", () -> client.asset(""));
    assertRefused("assetId", () -> client.asset(" ", asset));
    assertRefused("assetId", () -> client.assetVariants("", variants));
    assertRefused("chain", () -> client.variant("", "0x0"));
    assertRefused("address", () -> client.variant("base", ""));
    assertRefused("slug", () -> client.list(""));
    assertRefused("slug", () -> client.list("", 1, 0));
    assertRefused("slug", () -> client.list("."));
    assertRefused("chain", () -> client.variant("..", "chains"));
  }

  private static void assertRefused(final String parameter, final org.junit.jupiter.api.function.Executable call) {
    assertEquals(parameter + " must not be blank or a dot segment", assertThrows(IllegalArgumentException.class, call).getMessage());
  }

  @Test
  void variants() {
    expectGet("/v2/variants/solana/" + USDC, """
        {"variant":{"rank":0},"asset":{"assetId":"usd"}}"""
    );
    assertEquals("usd", client.variant(USDC).join().asset().assetId());

    expectGet("/v2/variants/base/0x833589fCD6eDb6E08f4c7C32D4f71b54bdA02913", """
        {"variant":{"chain":"base"}}"""
    );
    assertEquals("base", client.variant("base", "0x833589fCD6eDb6E08f4c7C32D4f71b54bdA02913").join().variant().chain());

    expectGet("/v2/variants?keys=solana%3A" + USDC + "%2Cbase%3A0xdead", """
        {"variants":[],"missing":[{"key":"base:0xdead","chain":"base","address":"0xdead"}],"total":1}"""
    );
    assertEquals(List.of(new MissingVariant("base:0xdead", "base", "0xdead")),
        client.variants(List.of("solana:" + USDC, "base:0xdead")).join().missing()
    );
  }

  @Test
  void searches() {
    final var request = TokenSearchRequest.build().query("dog").limit(3).createRequest();
    expectGet("/v2/search?q=dog&limit=3", """
        {"query":"search"}"""
    );
    assertEquals("search", client.search(request).join().context().query());

    expectGet("/v2/resolve?q=dog&limit=3", """
        {"query":"resolve","status":"ambiguous"}"""
    );
    assertEquals("ambiguous", client.resolve(request).join().status());

    expectGet("/v2/lists/search-tokens?q=dog&limit=3", """
        {"query":"lists","policy":"strict"}"""
    );
    assertEquals("strict", client.searchListTokens(request).join().context().policy().id());

    expectPost("/v2/judge", "{\"q\":\"dog\",\"limit\":\"3\",\"candidates\":[{\"mint\":\"" + USDC + "\"}]}", """
        {"query":"judge"}"""
    );
    assertEquals("judge", client.judge(request, List.of(JudgeCandidate.create(USDC))).join().context().query());
  }

  @Test
  void lists() {
    expectGet("/v2/lists", "{\"total\":18}");
    assertEquals(18, client.lists().join().total());
    expectGet("/v2/lists?limit=3&offset=6", "{\"total\":19}");
    assertEquals(19, client.lists(3, 6).join().total());
    expectGet("/v2/lists?mine=true", "{\"total\":2}");
    assertEquals(2, client.projectLists().join().total());

    expectGet("/v2/lists/majors", "{\"slug\":\"majors\",\"tokenCount\":47}");
    assertEquals(47, client.list("majors").join().list().tokenCount());
    expectGet("/v2/lists/majors?limit=2&offset=1", "{\"slug\":\"majors\",\"tokenCount\":48}");
    assertEquals(48, client.list("majors", 2, 1).join().list().tokenCount());

    expectGet("/v2/lists/tokens?lists=majors%2Clsts", "{\"total\":98}");
    assertEquals(98, client.mergeLists(List.of("majors", "lsts")).join().total());
    expectGet("/v2/lists/tokens?lists=majors%2Clsts&limit=4&offset=2", "{\"total\":99}");
    assertEquals(99, client.mergeLists(List.of("majors", "lsts"), 4, 2).join().total());

    expectGet("/v2/lists/check-slug?slug=a%26b", "{\"slug\":\"a&b\",\"available\":false,\"reason\":\"invalid\"}");
    assertEquals("invalid", client.checkSlug("a&b").join().reason());
  }

  @Test
  void registry() {
    expectGet("/v2/registry?group=RWA", "{\"total\":2700}");
    assertEquals(2700, client.registry(RegistryRequest.build().group("RWA").createRequest()).join().total());
    expectGet("/v2/registry/" + USDC, "{\"mint\":\"" + USDC + "\",\"rank\":7}");
    assertEquals(7, client.registryEntry(USDC).join().token().rank());
  }

  @Test
  void anUnknownIdFailsWithItsStatusAndBody() {
    final var body = """
        {"error":{"_tag":"NotFoundError","message":"Asset not found","details":{"code":"asset_not_found","assetId":"x"}}}""";
    expectGet("/v2/assets/x", 404, body);
    final var asset = client.asset("x");
    final var failure = assertInstanceOf(HttpResponseException.class,
        assertThrows(CompletionException.class, asset::join).getCause()
    );
    assertEquals(404, failure.statusCode());
    assertEquals(body, failure.body());
  }
}
