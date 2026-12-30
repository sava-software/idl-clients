package software.sava.idl.clients.tokensxyz.rest.response;

import systems.comodal.jsoniter.FieldIndexPredicate;
import systems.comodal.jsoniter.FieldMatcher;
import systems.comodal.jsoniter.JsonIterator;

import java.util.function.Supplier;

/// How a query was read.
///
/// @param intent `mint`, `ticker` or `name`
public record SearchInterpretation(String intent,
                                   String normalizedQuery,
                                   boolean hadSuspiciousCharacters) {

  public static SearchInterpretation parse(final JsonIterator ji) {
    return ji.parseObject(Parser.FIELDS, new Parser());
  }

  static final class Parser implements FieldIndexPredicate, Supplier<SearchInterpretation> {

    static final FieldMatcher FIELDS = FieldMatcher.of(
        "intent",
        "normalizedQuery",
        "hadSuspiciousCharacters"
    );

    private String intent;
    private String normalizedQuery;
    private boolean hadSuspiciousCharacters;

    @Override
    public SearchInterpretation get() {
      return new SearchInterpretation(
          intent,
          normalizedQuery,
          hadSuspiciousCharacters
      );
    }

    @Override
    public boolean test(final int fieldIndex, final JsonIterator ji) {
      switch (fieldIndex) {
        case 0 -> intent = ji.readString();
        case 1 -> normalizedQuery = ji.readString();
        case 2 -> hadSuspiciousCharacters = ji.readBooleanOr(false);
        default -> ji.skip();
      }
      return true;
    }
  }
}
