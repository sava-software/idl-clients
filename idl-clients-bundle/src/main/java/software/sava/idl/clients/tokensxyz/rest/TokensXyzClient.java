package software.sava.idl.clients.tokensxyz.rest;

import software.sava.core.accounts.PublicKey;
import software.sava.idl.clients.jupiter.swap.rest.ApiKeyClientBuilder;
import software.sava.idl.clients.tokensxyz.rest.request.*;
import software.sava.idl.clients.tokensxyz.rest.response.*;

import java.net.URI;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/// The reads of the [tokens.xyz](https://docs.tokens.xyz/v2) API, version 2, and of the Solana Foundation's asset registry
/// that it serves. Every request needs an API key.
///
/// Strings are given as they are read: the client encodes them, so an id or symbol taken from a response can be passed
/// back unchanged.
///
/// tokens.xyz often has no value for a figure. An unknown number reads as [Double#NaN] or an empty optional, never as 0,
/// an unknown string, time or object as null, and an absent list or map as an empty one. The exception is
/// [Asset#advisories()], null when absent, because an empty list there means that tokens.xyz has no warning.
///
/// An answer other than 2xx, such as the 404 for an id or mint tokens.xyz does not know, fails the future with a
/// [software.sava.rpc.json.http.response.HttpResponseException], which has the status and the body.
public interface TokensXyzClient {

  static Builder build() {
    return new Builder();
  }

  URI endpoint();

  CompletableFuture<List<TokenChain>> chains();

  /// Curated assets by descending 24-hour volume. Without `includeVariants` each has only its primary variants.
  CompletableFuture<AssetPage> assets(final AssetsRequest request);

  /// [#asset(String, AssetRequest)] with the defaults.
  CompletableFuture<Asset> asset(final String assetId);

  /// One asset with its variants, by id or alias. The `solana` asset leaves out its less liquid staked tokens, which
  /// [#assetVariants(String, AssetVariantsRequest)] has.
  CompletableFuture<Asset> asset(final String assetId, final AssetRequest request);

  CompletableFuture<AssetVariantPage> assetVariants(final String assetId, final AssetVariantsRequest request);

  /// [#variant(String, String)] for a Solana mint.
  CompletableFuture<VariantLookup> variant(final PublicKey mint);

  /// The variant at an address on a chain. An address that is no curated asset's variant is a 404; [#variants(Collection)]
  /// reports it as missing instead.
  CompletableFuture<VariantLookup> variant(final String chain, final String address);

  /// The variants for up to 50 keys, each `<chain>:<address>`.
  CompletableFuture<VariantBatch> variants(final Collection<String> keys);

  /// Solana tokens that match a query, ranked under a policy. The search covers any token, not only curated ones.
  CompletableFuture<TokenSearch> search(final TokenSearchRequest request);

  /// The one Solana token a query means, or a refusal to choose; read [TokenResolution#status()].
  CompletableFuture<TokenResolution> resolve(final TokenSearchRequest request);

  /// [#search(TokenSearchRequest)] over 1 to 40 tokens you already have, instead of the ones tokens.xyz finds.
  CompletableFuture<TokenSearch> judge(final TokenSearchRequest request, final Collection<JudgeCandidate> candidates);

  /// [#lists(int, int)] from the start, with the server's default limit of 100.
  CompletableFuture<TokenListPage> lists();

  /// The catalog of curated and published community token lists. The curated ones precede the first page and do not count
  /// toward its limit of at most 500.
  CompletableFuture<TokenListPage> lists(final int limit, final int offset);

  /// The token lists of the project that owns the API key, whatever their status.
  CompletableFuture<TokenListPage> projectLists();

  /// [#list(String, int, int)] from the start, with the server's default limit of 500.
  CompletableFuture<TokenListDetail> list(final String slug);

  /// A token list and up to 2000 of its tokens.
  CompletableFuture<TokenListDetail> list(final String slug, final int limit, final int offset);

  /// [#mergeLists(Collection, int, int)] from the start, with the server's default limit of 500.
  CompletableFuture<TokenListUnion> mergeLists(final Collection<String> slugs);

  /// Up to 2000 tokens of up to 10 token lists merged.
  CompletableFuture<TokenListUnion> mergeLists(final Collection<String> slugs, final int limit, final int offset);

  /// [#search(TokenSearchRequest)] for tokens to put in a list. The policy defaults to `strict`.
  CompletableFuture<TokenSearch> searchListTokens(final TokenSearchRequest request);

  /// Whether a new token list could take this slug now.
  CompletableFuture<SlugAvailability> checkSlug(final String slug);

  /// The Solana Foundation's asset registry, all of which fits in one page of the maximum size.
  CompletableFuture<RegistryPage> registry(final RegistryRequest request);

  /// A mint's registry row. A mint that is not in the registry is a 404.
  CompletableFuture<RegistryEntry> registryEntry(final PublicKey mint);

  class Builder extends ApiKeyClientBuilder<TokensXyzClient> {

    private Builder() {
    }

    @Override
    public TokensXyzClient createClient() {
      setDefaults();
      if (endpoint == null) {
        endpoint = URI.create("https://api.tokens.xyz");
      }
      return new TokensXyzClientImpl(endpoint, httpClient, requestTimeout, extendRequest(), testResponse);
    }
  }
}
