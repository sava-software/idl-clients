package software.sava.idl.clients.tokensxyz.rest.request;

/// Which of an asset's variants to list. A null or zero component is not sent, so the server's default applies.
///
/// The values each parameter takes are listed at https://docs.tokens.xyz/v2/endpoints/assets
public record AssetVariantsRequest(String chain,
                                   String kind,
                                   String liquidityTier,
                                   String stockVariantTier,
                                   String sort,
                                   int limit,
                                   int offset) {

  public static Builder build() {
    return new Builder();
  }

  /// The URL query without its leading `?`, empty when nothing is set.
  public String serialize() {
    return new TokensXyzQuery()
        .add("chain", chain)
        .add("kind", kind)
        .add("liquidityTier", liquidityTier)
        .add("stockVariantTier", stockVariantTier)
        .add("sort", sort)
        .add("limit", limit)
        .add("offset", offset)
        .toString();
  }

  public static final class Builder {

    private String chain;
    private String kind;
    private String liquidityTier;
    private String stockVariantTier;
    private String sort;
    private int limit;
    private int offset;

    private Builder() {
    }

    public AssetVariantsRequest createRequest() {
      return new AssetVariantsRequest(chain, kind, liquidityTier, stockVariantTier, sort, limit, offset);
    }

    public Builder chain(final String chain) {
      this.chain = chain;
      return this;
    }

    /// Such as `native`, `bridged` or `yield`.
    public Builder kind(final String kind) {
      this.kind = kind;
      return this;
    }

    /// `tier1`, `tier2` or `tier3`.
    public Builder liquidityTier(final String liquidityTier) {
      this.liquidityTier = liquidityTier;
      return this;
    }

    /// `share_redeemable`, `cash_redeemable` or `not_redeemable`.
    public Builder stockVariantTier(final String stockVariantTier) {
      this.stockVariantTier = stockVariantTier;
      return this;
    }

    /// `liquidity`, the default, or `stock_redeemability`.
    public Builder sort(final String sort) {
      this.sort = sort;
      return this;
    }

    /// The server uses 100 by default and at most 1000.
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
