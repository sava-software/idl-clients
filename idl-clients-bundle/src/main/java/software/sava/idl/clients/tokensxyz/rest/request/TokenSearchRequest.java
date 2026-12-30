package software.sava.idl.clients.tokensxyz.rest.request;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

/// What to search for and the policy to judge the tokens under, as a search, a resolution or a judgement of your own
/// candidates.
///
/// The presets, and what each gate does, are described at https://docs.tokens.xyz/v2/concepts/risk-aware-search
public final class TokenSearchRequest {

  /// By the API's name for each, which the query and the judgement body share.
  private final Map<String, String> parameters;

  private TokenSearchRequest(final Map<String, String> parameters) {
    this.parameters = parameters;
  }

  public static Builder build() {
    return new Builder();
  }

  /// The URL query without its leading `?`.
  public String serialize() {
    final var query = new TokensXyzQuery();
    parameters.forEach(query::add);
    return query.toString();
  }

  /// The body that asks for `candidates` to be judged.
  public String toJson(final Collection<JudgeCandidate> candidates) {
    final var json = new StringBuilder("{");
    TokensXyzJsonWriter.appendMembers(json, parameters);
    json.append(parameters.isEmpty() ? "\"candidates\":[" : ",\"candidates\":[");
    var separator = "";
    for (final var candidate : candidates) {
      json.append(separator).append(candidate.toJson());
      separator = ",";
    }
    return json.append("]}").toString();
  }

  /// The setters named after a gate change it from the policy's preset.
  public static final class Builder {

    private static final String NONE = "none";

    private final Map<String, String> parameters = new LinkedHashMap<>();

    private Builder() {
    }

    public TokenSearchRequest createRequest() {
      return new TokenSearchRequest(new LinkedHashMap<>(parameters));
    }

    private Builder set(final String name, final String value) {
      if (value == null) {
        parameters.remove(name);
      } else {
        parameters.put(name, value);
      }
      return this;
    }

    /// A symbol, name or mint; a judgement can do without one.
    public Builder query(final String query) {
      return set("q", query);
    }

    /// `strict`, `default` or `degen`; null for the server's default, which is `strict` for a list-token search and
    /// otherwise `default`.
    public Builder policy(final String policy) {
      return set("policy", policy);
    }

    public Builder minLiquidityUsd(final double minLiquidityUsd) {
      return set("minLiquidityUsd", Double.toString(minLiquidityUsd));
    }

    public Builder noMinLiquidity() {
      return set("minLiquidityUsd", NONE);
    }

    public Builder minAgeDays(final int minAgeDays) {
      return set("minAgeDays", Integer.toString(minAgeDays));
    }

    public Builder noMinAge() {
      return set("minAgeDays", NONE);
    }

    /// From 0 to 100. A token without a score passes.
    public Builder minMarketScore(final int minMarketScore) {
      return set("minMarketScore", Integer.toString(minMarketScore));
    }

    public Builder noMinMarketScore() {
      return set("minMarketScore", NONE);
    }

    public Builder requireMarketData(final boolean requireMarketData) {
      return set("requireMarketData", Boolean.toString(requireMarketData));
    }

    public Builder suppressImpersonation(final boolean suppressImpersonation) {
      return set("suppressImpersonation", Boolean.toString(suppressImpersonation));
    }

    /// Keeps only the variants of curated assets; reported back as the `requireRegistry` gate.
    public Builder verifiedOnly(final boolean verifiedOnly) {
      return set("verifiedOnly", Boolean.toString(verifiedOnly));
    }

    public Builder suppressUnsafeAuthorities(final boolean suppressUnsafeAuthorities) {
      return set("suppressUnsafeAuthorities", Boolean.toString(suppressUnsafeAuthorities));
    }

    /// Of the ranked tokens only; 0 for the server's default of 10, and at most 50. A resolution ignores it.
    public Builder limit(final int limit) {
      return set("limit", limit == 0 ? null : Integer.toString(limit));
    }

    /// Whether to leave out the tokens the policy removed. Only a search and a judgement can.
    public Builder omitSuppressed(final boolean omitSuppressed) {
      return set("includeSuppressed", omitSuppressed ? "false" : null);
    }
  }
}
