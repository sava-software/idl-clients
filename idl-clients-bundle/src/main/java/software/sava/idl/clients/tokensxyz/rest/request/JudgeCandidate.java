package software.sava.idl.clients.tokensxyz.rest.request;

import software.sava.core.accounts.PublicKey;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/// A Solana token to be judged. The mint is enough: anything else is a claim, which tokens.xyz checks or uses only where
/// it has no figure of its own.
public final class JudgeCandidate {

  private final PublicKey mint;
  private final String json;

  private JudgeCandidate(final PublicKey mint, final String json) {
    this.mint = mint;
    this.json = json;
  }

  /// A candidate without claims.
  public static JudgeCandidate create(final PublicKey mint) {
    return build(mint).createCandidate();
  }

  public static Builder build(final PublicKey mint) {
    return new Builder(mint);
  }

  public PublicKey mint() {
    return mint;
  }

  String toJson() {
    return json;
  }

  /// Each setter ignores a null, NaN or infinity, so that figures another API lacks can be passed on as they are.
  public static final class Builder {

    private final PublicKey mint;
    private final Map<String, Object> members = new LinkedHashMap<>();

    private Builder(final PublicKey mint) {
      this.mint = mint;
      members.put("mint", mint.toBase58());
    }

    public JudgeCandidate createCandidate() {
      final var json = new StringBuilder("{");
      TokensXyzJsonWriter.appendMembers(json, members);
      return new JudgeCandidate(mint, json.append('}').toString());
    }

    private Builder claim(final String name, final Object value) {
      if (value != null) {
        members.put(name, value);
      }
      return this;
    }

    private Builder claim(final String name, final double value) {
      return claim(name, Double.isFinite(value) ? (Object) value : null);
    }

    public Builder symbol(final String symbol) {
      return claim("symbol", symbol);
    }

    public Builder name(final String name) {
      return claim("name", name);
    }

    public Builder decimals(final int decimals) {
      return claim("decimals", (Object) decimals);
    }

    public Builder logoURI(final String logoURI) {
      return claim("logoURI", logoURI);
    }

    public Builder price(final double price) {
      return claim("price", price);
    }

    public Builder liquidityUsd(final double liquidityUsd) {
      return claim("liquidityUsd", liquidityUsd);
    }

    public Builder volume24hUsd(final double volume24hUsd) {
      return claim("volume24hUsd", volume24hUsd);
    }

    public Builder marketCapUsd(final double marketCapUsd) {
      return claim("marketCapUsd", marketCapUsd);
    }

    public Builder priceChange24hPercent(final double priceChange24hPercent) {
      return claim("priceChange24hPercent", priceChange24hPercent);
    }

    public Builder holderCount(final long holderCount) {
      return claim("holderCount", (Object) holderCount);
    }

    public Builder createdAt(final Instant createdAt) {
      return claim("createdAt", createdAt);
    }

    public Builder top10HoldersPercent(final double top10HoldersPercent) {
      return claim("top10HoldersPercent", top10HoldersPercent);
    }

    public Builder uniqueWallets24h(final long uniqueWallets24h) {
      return claim("uniqueWallets24h", (Object) uniqueWallets24h);
    }

    public Builder trades24h(final long trades24h) {
      return claim("trades24h", (Object) trades24h);
    }

    public Builder fdv(final double fdv) {
      return claim("fdv", fdv);
    }

    public Builder circulatingSupply(final double circulatingSupply) {
      return claim("circulatingSupply", circulatingSupply);
    }

    public Builder totalSupply(final double totalSupply) {
      return claim("totalSupply", totalSupply);
    }

    public Builder mintable(final boolean mintable) {
      return claim("mintable", (Object) mintable);
    }

    public Builder freezable(final boolean freezable) {
      return claim("freezable", (Object) freezable);
    }

    public Builder lpLockedPercent(final double lpLockedPercent) {
      return claim("lpLockedPercent", lpLockedPercent);
    }
  }
}
