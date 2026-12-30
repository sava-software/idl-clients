package software.sava.idl.clients.tokensxyz.rest.response;

import systems.comodal.jsoniter.FieldIndexPredicate;
import systems.comodal.jsoniter.FieldMatcher;
import systems.comodal.jsoniter.JsonIterator;

import java.util.List;
import java.util.function.Supplier;

/// A token list and a page of its tokens.
public record TokenListDetail(TokenList list,
                              List<ListToken> tokens) {

  public static TokenListDetail parse(final JsonIterator ji) {
    return ji.parseObject(Parser.FIELDS, new Parser());
  }

  static final class Parser implements FieldIndexPredicate, Supplier<TokenListDetail> {

    static final FieldMatcher FIELDS = FieldMatcher.of(TokenList.Parser.FIELDS,
        "tokens"
    );

    private final TokenList.Parser list = new TokenList.Parser();
    private List<ListToken> tokens = List.of();

    @Override
    public TokenListDetail get() {
      return new TokenListDetail(
          list.get(),
          tokens
      );
    }

    @Override
    public boolean test(final int fieldIndex, final JsonIterator ji) {
      switch (fieldIndex) {
        case 9 -> tokens = ji.readList(ListToken::parse);
        default -> list.test(fieldIndex, ji);
      }
      return true;
    }
  }
}
