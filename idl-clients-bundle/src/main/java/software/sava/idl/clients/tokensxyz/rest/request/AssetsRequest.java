package software.sava.idl.clients.tokensxyz.rest.request;

/// Which curated assets to list. A null or zero component is not sent, so the server's default applies.
///
/// The values each parameter takes are listed at https://docs.tokens.xyz/v2/endpoints/assets
public record AssetsRequest(String list,
                            String chain,
                            String category,
                            String query,
                            String primaryVariantStrategy,
                            String primaryScope,
                            boolean includeVariants,
                            int limit,
                            int offset) {

  public static Builder build() {
    return new Builder();
  }

  /// The URL query without its leading `?`, empty when nothing is set.
  public String serialize() {
    return new TokensXyzQuery()
        .add("list", list)
        .add("chain", chain)
        .add("category", category)
        .add("q", query)
        .add("primaryVariantStrategy", primaryVariantStrategy)
        .add("primaryScope", primaryScope)
        .add("include", includeVariants ? "variants" : null)
        .add("limit", limit)
        .add("offset", offset)
        .toString();
  }

  public static final class Builder {

    private String list;
    private String chain;
    private String category;
    private String query;
    private String primaryVariantStrategy;
    private String primaryScope;
    private boolean includeVariants;
    private int limit;
    private int offset;

    private Builder() {
    }

    public AssetsRequest createRequest() {
      return new AssetsRequest(list, chain, category, query, primaryVariantStrategy, primaryScope, includeVariants, limit, offset);
    }

    /// A curated list, such as `majors`; every list by default.
    public Builder list(final String list) {
      this.list = list;
      return this;
    }

    /// Keeps the assets with a variant on this chain, and that chain's variants. The figures still cover every chain.
    public Builder chain(final String chain) {
      this.chain = chain;
      return this;
    }

    /// Such as `stablecoin` or `equity`.
    public Builder category(final String category) {
      this.category = category;
      return this;
    }

    /// Matches part of an id, symbol, name or alias.
    public Builder query(final String query) {
      this.query = query;
      return this;
    }

    /// `liquidity` or `stock_redeemability`. By default equities use `stock_redeemability` and the rest `liquidity`.
    public Builder primaryVariantStrategy(final String primaryVariantStrategy) {
      this.primaryVariantStrategy = primaryVariantStrategy;
      return this;
    }

    /// `executable`, the default, or `global`:
    /// https://docs.tokens.xyz/v2/concepts/multichain-assets#primary-variant-and-primaryscope
    public Builder primaryScope(final String primaryScope) {
      this.primaryScope = primaryScope;
      return this;
    }

    /// Fills [software.sava.idl.clients.tokensxyz.rest.response.Asset#variants()].
    public Builder includeVariants(final boolean includeVariants) {
      this.includeVariants = includeVariants;
      return this;
    }

    /// The server uses 100 by default and at most 500.
    public Builder limit(final int limit) {
      this.limit = limit;
      return this;
    }

    public Builder offset(final int offset) {
      this.offset = offset;
      return this;
    }
  }
}
