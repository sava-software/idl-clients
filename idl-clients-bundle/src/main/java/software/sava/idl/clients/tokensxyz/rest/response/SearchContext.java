package software.sava.idl.clients.tokensxyz.rest.response;

import systems.comodal.jsoniter.FieldMatcher;
import systems.comodal.jsoniter.JsonIterator;

import java.util.Map;

/// How a search was carried out, which is enough to reproduce it.
///
/// @param query          null for a judgement without one
/// @param sources        the state of each source, such as `ok` or `degraded`, by source; `cache` is `hit`, `miss` or `bypass`
public record SearchContext(String query,
                            SearchInterpretation interpretation,
                            SearchPolicy policy,
                            String policyVersion,
                            String scoringVersion,
                            Map<String, String> sources,
                            long latencyMs) {

  /// Reads the members that every kind of search answer starts with, for the parser of each.
  static final class Parser {

    static final FieldMatcher FIELDS = FieldMatcher.of(
        "query",
        "interpretation",
        "policy",
        "policyVersion",
        "scoringVersion",
        "sources",
        "latencyMs"
    );

    private String query;
    private SearchInterpretation interpretation;
    private SearchPolicy policy;
    private String policyVersion;
    private String scoringVersion;
    private Map<String, String> sources = Map.of();
    private long latencyMs;

    SearchContext get() {
      return new SearchContext(
          query,
          interpretation,
          policy,
          policyVersion,
          scoringVersion,
          sources,
          latencyMs
      );
    }

    void read(final int fieldIndex, final JsonIterator ji) {
      switch (fieldIndex) {
        case 0 -> query = ji.readString();
        case 1 -> interpretation = ji.readOrNull(SearchInterpretation::parse);
        case 2 -> policy = ji.readOrNull(SearchPolicy::parse);
        case 3 -> policyVersion = ji.readString();
        case 4 -> scoringVersion = ji.readString();
        case 5 -> sources = TokensXyzJson.readMap(ji, JsonIterator::readString);
        case 6 -> latencyMs = ji.readLong();
        default -> ji.skip();
      }
    }
  }
}
