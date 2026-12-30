package software.sava.idl.clients.tokensxyz.rest.response;

import systems.comodal.jsoniter.FieldIndexPredicate;
import systems.comodal.jsoniter.FieldMatcher;
import systems.comodal.jsoniter.JsonIterator;

import java.util.List;
import java.util.function.Supplier;

/// Tokens ranked under a search policy.
///
/// @param suppressed what the policy left out, all of it whatever the limit; empty when the request declined it
public record TokenSearch(SearchContext context,
                          List<JudgedToken> results,
                          List<SuppressedToken> suppressed) {

  public static TokenSearch parse(final JsonIterator ji) {
    return ji.parseObject(Parser.FIELDS, new Parser());
  }

  static final class Parser implements FieldIndexPredicate, Supplier<TokenSearch> {

    static final FieldMatcher FIELDS = FieldMatcher.of(SearchContext.Parser.FIELDS,
        "results",
        "suppressed"
    );

    private final SearchContext.Parser context = new SearchContext.Parser();
    private List<JudgedToken> results = List.of();
    private List<SuppressedToken> suppressed = List.of();

    @Override
    public TokenSearch get() {
      return new TokenSearch(
          context.get(),
          results,
          suppressed
      );
    }

    @Override
    public boolean test(final int fieldIndex, final JsonIterator ji) {
      switch (fieldIndex) {
        case 7 -> results = ji.readList(JudgedToken::parse);
        case 8 -> suppressed = ji.readList(SuppressedToken::parse);
        default -> context.read(fieldIndex, ji);
      }
      return true;
    }
  }
}
