package software.sava.idl.clients.tokensxyz.rest;

import software.sava.core.accounts.PublicKey;
import software.sava.idl.clients.tokensxyz.rest.request.*;
import software.sava.idl.clients.tokensxyz.rest.response.*;
import software.sava.rpc.json.http.client.JsonHttpClient;
import systems.comodal.jsoniter.JsonIterator;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.UnaryOperator;

import static java.nio.charset.StandardCharsets.UTF_8;

final class TokensXyzClientImpl extends JsonHttpClient implements TokensXyzClient {

  private static final Function<HttpResponse<?>, List<TokenChain>> CHAINS = applyGenericResponse(TokensXyzClientImpl::parseChains);
  private static final Function<HttpResponse<?>, AssetPage> ASSETS = applyGenericResponse(AssetPage::parse);
  private static final Function<HttpResponse<?>, Asset> ASSET = applyGenericResponse(Asset::parse);
  private static final Function<HttpResponse<?>, AssetVariantPage> ASSET_VARIANTS = applyGenericResponse(AssetVariantPage::parse);
  private static final Function<HttpResponse<?>, VariantLookup> VARIANT = applyGenericResponse(VariantLookup::parse);
  private static final Function<HttpResponse<?>, VariantBatch> VARIANTS = applyGenericResponse(VariantBatch::parse);
  private static final Function<HttpResponse<?>, TokenSearch> SEARCH = applyGenericResponse(TokenSearch::parse);
  private static final Function<HttpResponse<?>, TokenResolution> RESOLUTION = applyGenericResponse(TokenResolution::parse);
  private static final Function<HttpResponse<?>, TokenListPage> LISTS = applyGenericResponse(TokenListPage::parse);
  private static final Function<HttpResponse<?>, TokenListDetail> LIST = applyGenericResponse(TokenListDetail::parse);
  private static final Function<HttpResponse<?>, TokenListUnion> LIST_UNION = applyGenericResponse(TokenListUnion::parse);
  private static final Function<HttpResponse<?>, SlugAvailability> SLUG = applyGenericResponse(SlugAvailability::parse);
  private static final Function<HttpResponse<?>, RegistryPage> REGISTRY = applyGenericResponse(RegistryPage::parse);
  private static final Function<HttpResponse<?>, RegistryEntry> REGISTRY_ENTRY = applyGenericResponse(RegistryEntry::parse);

  private final URI v2Path;

  TokensXyzClientImpl(final URI endpoint,
                      final HttpClient httpClient,
                      final Duration requestTimeout,
                      final UnaryOperator<HttpRequest.Builder> extendRequest,
                      final BiPredicate<HttpResponse<?>, byte[]> testResponse) {
    super(endpoint, httpClient, requestTimeout, extendRequest, testResponse);
    this.v2Path = endpoint.resolve("/v2/");
  }

  private static List<TokenChain> parseChains(final JsonIterator ji) {
    return ji.skipUntil("chains").readList(TokenChain::parse);
  }

  /// `URLEncoder` writes a space as `+`, which only a query reads as one.
  private static String encode(final String value) {
    return URLEncoder.encode(value, UTF_8).replace("+", "%20");
  }

  /// A blank or dot segment would resolve to another route, whose answer parses as an empty record.
  private static String encodeSegment(final String parameter, final String value) {
    if (value.isBlank() || value.equals(".") || value.equals("..")) {
      throw new IllegalArgumentException(parameter + " must not be blank or a dot segment");
    }
    return encode(value);
  }

  private static String page(final int limit, final int offset) {
    return "limit=" + limit + "&offset=" + offset;
  }

  private <R> CompletableFuture<R> get(final Function<HttpResponse<?>, R> parser, final String path) {
    return sendGetRequest(v2Path.resolve(path), parser);
  }

  private <R> CompletableFuture<R> get(final Function<HttpResponse<?>, R> parser,
                                       final String path,
                                       final String query) {
    return get(parser, path + '?' + query);
  }

  @Override
  public CompletableFuture<List<TokenChain>> chains() {
    return get(CHAINS, "chains");
  }

  @Override
  public CompletableFuture<AssetPage> assets(final AssetsRequest request) {
    return get(ASSETS, "assets", request.serialize());
  }

  @Override
  public CompletableFuture<Asset> asset(final String assetId) {
    return get(ASSET, "assets/" + encodeSegment("assetId", assetId));
  }

  @Override
  public CompletableFuture<Asset> asset(final String assetId, final AssetRequest request) {
    return get(ASSET, "assets/" + encodeSegment("assetId", assetId), request.serialize());
  }

  @Override
  public CompletableFuture<AssetVariantPage> assetVariants(final String assetId, final AssetVariantsRequest request) {
    return get(ASSET_VARIANTS, "assets/" + encodeSegment("assetId", assetId) + "/variants", request.serialize());
  }

  @Override
  public CompletableFuture<VariantLookup> variant(final PublicKey mint) {
    return variant("solana", mint.toBase58());
  }

  @Override
  public CompletableFuture<VariantLookup> variant(final String chain, final String address) {
    return get(VARIANT, "variants/" + encodeSegment("chain", chain) + '/' + encodeSegment("address", address));
  }

  @Override
  public CompletableFuture<VariantBatch> variants(final Collection<String> keys) {
    return get(VARIANTS, "variants?keys=" + encode(String.join(",", keys)));
  }

  @Override
  public CompletableFuture<TokenSearch> search(final TokenSearchRequest request) {
    return get(SEARCH, "search", request.serialize());
  }

  @Override
  public CompletableFuture<TokenResolution> resolve(final TokenSearchRequest request) {
    return get(RESOLUTION, "resolve", request.serialize());
  }

  @Override
  public CompletableFuture<TokenSearch> judge(final TokenSearchRequest request,
                                              final Collection<JudgeCandidate> candidates) {
    return sendPostRequest(v2Path.resolve("judge"), SEARCH, request.toJson(candidates));
  }

  @Override
  public CompletableFuture<TokenListPage> lists() {
    return get(LISTS, "lists");
  }

  @Override
  public CompletableFuture<TokenListPage> lists(final int limit, final int offset) {
    return get(LISTS, "lists", page(limit, offset));
  }

  @Override
  public CompletableFuture<TokenListPage> projectLists() {
    return get(LISTS, "lists?mine=true");
  }

  @Override
  public CompletableFuture<TokenListDetail> list(final String slug) {
    return get(LIST, "lists/" + encodeSegment("slug", slug));
  }

  @Override
  public CompletableFuture<TokenListDetail> list(final String slug, final int limit, final int offset) {
    return get(LIST, "lists/" + encodeSegment("slug", slug), page(limit, offset));
  }

  @Override
  public CompletableFuture<TokenListUnion> mergeLists(final Collection<String> slugs) {
    return get(LIST_UNION, "lists/tokens?lists=" + encode(String.join(",", slugs)));
  }

  @Override
  public CompletableFuture<TokenListUnion> mergeLists(final Collection<String> slugs,
                                                      final int limit,
                                                      final int offset) {
    return get(LIST_UNION, "lists/tokens?lists=" + encode(String.join(",", slugs)) + '&' + page(limit, offset));
  }

  @Override
  public CompletableFuture<TokenSearch> searchListTokens(final TokenSearchRequest request) {
    return get(SEARCH, "lists/search-tokens", request.serialize());
  }

  @Override
  public CompletableFuture<SlugAvailability> checkSlug(final String slug) {
    return get(SLUG, "lists/check-slug?slug=" + encode(slug));
  }

  @Override
  public CompletableFuture<RegistryPage> registry(final RegistryRequest request) {
    return get(REGISTRY, "registry", request.serialize());
  }

  @Override
  public CompletableFuture<RegistryEntry> registryEntry(final PublicKey mint) {
    return get(REGISTRY_ENTRY, "registry/" + mint.toBase58());
  }
}
