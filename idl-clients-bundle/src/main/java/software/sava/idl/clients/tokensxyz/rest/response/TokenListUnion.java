package software.sava.idl.clients.tokensxyz.rest.response;

import systems.comodal.jsoniter.FieldIndexPredicate;
import systems.comodal.jsoniter.FieldMatcher;
import systems.comodal.jsoniter.JsonIterator;

import java.util.List;
import java.util.function.Supplier;

/// Several token lists merged, each token once.
///
/// @param notFound the requested slugs that name no readable list
/// @param total    how many tokens there are, on every page
public record TokenListUnion(List<TokenList> lists,
                             List<String> notFound,
                             int total,
                             List<ListToken> tokens) {

  public static TokenListUnion parse(final JsonIterator ji) {
    return ji.parseObject(Parser.FIELDS, new Parser());
  }

  static final class Parser implements FieldIndexPredicate, Supplier<TokenListUnion> {

    static final FieldMatcher FIELDS = FieldMatcher.of(
        "lists",
        "notFound",
        "total",
        "tokens"
    );

    private List<TokenList> lists = List.of();
    private List<String> notFound = List.of();
    private int total;
    private List<ListToken> tokens = List.of();

    @Override
    public TokenListUnion get() {
      return new TokenListUnion(
          lists,
          notFound,
          total,
          tokens
      );
    }

    @Override
    public boolean test(final int fieldIndex, final JsonIterator ji) {
      switch (fieldIndex) {
        case 0 -> lists = ji.readList(TokenList::parse);
        case 1 -> notFound = ji.readList(JsonIterator::readString);
        case 2 -> total = ji.readInt();
        case 3 -> tokens = ji.readList(ListToken::parse);
        default -> ji.skip();
      }
      return true;
    }
  }
}
