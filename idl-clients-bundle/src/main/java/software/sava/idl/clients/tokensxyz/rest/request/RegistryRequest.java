package software.sava.idl.clients.tokensxyz.rest.request;

/// Which registry rows to list. A null or zero component is not sent, so the server's default applies. The three filters match
/// exactly, case included, and a value that no row has yields an empty page.
public record RegistryRequest(String group,
                              String category,
                              String assetClass,
                              int limit,
                              int offset) {

  public static Builder build() {
    return new Builder();
  }

  /// The URL query without its leading `?`, empty when nothing is set.
  public String serialize() {
    return new TokensXyzQuery()
        .add("group", group)
        .add("category", category)
        .add("class", assetClass)
        .add("limit", limit)
        .add("offset", offset)
        .toString();
  }

  public static final class Builder {

    private String group;
    private String category;
    private String assetClass;
    private int limit;
    private int offset;

    private Builder() {
    }

    public RegistryRequest createRequest() {
      return new RegistryRequest(group, category, assetClass, limit, offset);
    }

    /// Such as `RWA` or `Stablecoins`.
    public Builder group(final String group) {
      this.group = group;
      return this;
    }

    /// Such as `Equities` or `Fiat-Backed`.
    public Builder category(final String category) {
      this.category = category;
      return this;
    }

    /// Such as `Stocks` or `US Treasuries`.
    public Builder assetClass(final String assetClass) {
      this.assetClass = assetClass;
      return this;
    }

    /// The server uses 500 by default and at most 5000.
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
