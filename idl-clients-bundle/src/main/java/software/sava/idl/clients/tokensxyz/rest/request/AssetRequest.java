package software.sava.idl.clients.tokensxyz.rest.request;

/// How to describe one asset. A null component is not sent, so the server's default applies.
public record AssetRequest(String primaryVariantStrategy,
                           String primaryScope,
                           boolean includePegHealth,
                           boolean includePreStocks) {

  public static Builder build() {
    return new Builder();
  }

  /// The URL query without its leading `?`, empty when nothing is set.
  public String serialize() {
    return new TokensXyzQuery()
        .add("primaryVariantStrategy", primaryVariantStrategy)
        .add("primaryScope", primaryScope)
        .add("include", includePegHealth ? "pegHealth" : null)
        .add("include", includePreStocks ? "preStocks" : null)
        .toString();
  }

  public static final class Builder {

    private String primaryVariantStrategy;
    private String primaryScope;
    private boolean includePegHealth;
    private boolean includePreStocks;

    private Builder() {
    }

    public AssetRequest createRequest() {
      return new AssetRequest(primaryVariantStrategy, primaryScope, includePegHealth, includePreStocks);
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

    /// Fills [software.sava.idl.clients.tokensxyz.rest.response.AssetVariant#pegHealth()] where it is known.
    public Builder includePegHealth(final boolean includePegHealth) {
      this.includePegHealth = includePegHealth;
      return this;
    }

    /// Fills [software.sava.idl.clients.tokensxyz.rest.response.AssetVariant#preStocks()] where it is known.
    public Builder includePreStocks(final boolean includePreStocks) {
      this.includePreStocks = includePreStocks;
      return this;
    }
  }
}
