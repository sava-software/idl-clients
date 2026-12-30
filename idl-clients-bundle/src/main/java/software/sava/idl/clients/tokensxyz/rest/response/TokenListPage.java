package software.sava.idl.clients.tokensxyz.rest.response;

import systems.comodal.jsoniter.FieldIndexPredicate;
import systems.comodal.jsoniter.FieldMatcher;
import systems.comodal.jsoniter.JsonIterator;

import java.util.List;
import java.util.function.Supplier;

/// A page of the token list catalog.
///
/// @param total how many lists there are, on every page
public record TokenListPage(List<TokenList> lists,
                            int total) {

  public static TokenListPage parse(final JsonIterator ji) {
    return ji.parseObject(Parser.FIELDS, new Parser());
  }

  static final class Parser implements FieldIndexPredicate, Supplier<TokenListPage> {

    static final FieldMatcher FIELDS = FieldMatcher.of(
        "lists",
        "total"
    );

    private List<TokenList> lists = List.of();
    private int total;

    @Override
    public TokenListPage get() {
      return new TokenListPage(
          lists,
          total
      );
    }

    @Override
    public boolean test(final int fieldIndex, final JsonIterator ji) {
      switch (fieldIndex) {
        case 0 -> lists = ji.readList(TokenList::parse);
        case 1 -> total = ji.readInt();
        default -> ji.skip();
      }
      return true;
    }
  }
}
