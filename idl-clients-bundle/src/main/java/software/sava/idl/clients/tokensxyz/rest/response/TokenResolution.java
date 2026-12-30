package software.sava.idl.clients.tokensxyz.rest.response;

import systems.comodal.jsoniter.FieldIndexPredicate;
import systems.comodal.jsoniter.FieldMatcher;
import systems.comodal.jsoniter.JsonIterator;

import java.util.List;
import java.util.function.Supplier;

/// The one token a query means, or a refusal to choose.
///
/// @param status     `resolved`, `ambiguous` or `no_confident_match`
/// @param best       null unless `resolved`
/// @param candidates the contenders when `ambiguous`, best first, and otherwise empty
public record TokenResolution(SearchContext context,
                              String status,
                              JudgedToken best,
                              List<JudgedToken> candidates) {

  public static TokenResolution parse(final JsonIterator ji) {
    return ji.parseObject(Parser.FIELDS, new Parser());
  }

  static final class Parser implements FieldIndexPredicate, Supplier<TokenResolution> {

    static final FieldMatcher FIELDS = FieldMatcher.of(SearchContext.Parser.FIELDS,
        "status",
        "best",
        "candidates"
    );

    private final SearchContext.Parser context = new SearchContext.Parser();
    private String status;
    private JudgedToken best;
    private List<JudgedToken> candidates = List.of();

    @Override
    public TokenResolution get() {
      return new TokenResolution(
          context.get(),
          status,
          best,
          candidates
      );
    }

    @Override
    public boolean test(final int fieldIndex, final JsonIterator ji) {
      switch (fieldIndex) {
        case 7 -> status = ji.readString();
        case 8 -> best = ji.readOrNull(JudgedToken::parse);
        case 9 -> candidates = ji.readList(JudgedToken::parse);
        default -> context.read(fieldIndex, ji);
      }
      return true;
    }
  }
}
