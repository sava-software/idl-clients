package software.sava.idl.clients.tokensxyz.rest.response;

import systems.comodal.jsoniter.FieldIndexPredicate;
import systems.comodal.jsoniter.FieldMatcher;
import systems.comodal.jsoniter.JsonIterator;

import java.util.List;
import java.util.function.Supplier;

/// What a token calls itself, and what supports it.
public record TokenClaims(String symbol,
                          String name,
                          List<Attestation> attestations) {

  public static TokenClaims parse(final JsonIterator ji) {
    return ji.parseObject(Parser.FIELDS, new Parser());
  }

  static final class Parser implements FieldIndexPredicate, Supplier<TokenClaims> {

    static final FieldMatcher FIELDS = FieldMatcher.of(
        "symbol",
        "name",
        "attestations"
    );

    private String symbol;
    private String name;
    private List<Attestation> attestations = List.of();

    @Override
    public TokenClaims get() {
      return new TokenClaims(
          symbol,
          name,
          attestations
      );
    }

    @Override
    public boolean test(final int fieldIndex, final JsonIterator ji) {
      switch (fieldIndex) {
        case 0 -> symbol = ji.readString();
        case 1 -> name = ji.readString();
        case 2 -> attestations = ji.readList(Attestation::parse);
        default -> ji.skip();
      }
      return true;
    }
  }
}
