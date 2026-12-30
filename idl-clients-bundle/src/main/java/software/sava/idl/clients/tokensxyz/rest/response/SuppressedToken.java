package software.sava.idl.clients.tokensxyz.rest.response;

import software.sava.core.accounts.PublicKey;
import software.sava.rpc.json.PublicKeyEncoding;
import systems.comodal.jsoniter.FieldIndexPredicate;
import systems.comodal.jsoniter.FieldMatcher;
import systems.comodal.jsoniter.JsonIterator;

import java.util.List;
import java.util.function.Supplier;

/// A token a search policy left out of its results.
///
/// @param suppressedBy the gates it failed
public record SuppressedToken(PublicKey mint,
                              String symbol,
                              String name,
                              double liquidityUsd,
                              List<String> suppressedBy,
                              List<String> warnings) {

  public static SuppressedToken parse(final JsonIterator ji) {
    return ji.parseObject(Parser.FIELDS, new Parser());
  }

  static final class Parser implements FieldIndexPredicate, Supplier<SuppressedToken> {

    static final FieldMatcher FIELDS = FieldMatcher.of(
        "mint",
        "symbol",
        "name",
        "liquidityUsd",
        "suppressedBy",
        "warnings"
    );

    private PublicKey mint;
    private String symbol;
    private String name;
    private double liquidityUsd = Double.NaN;
    private List<String> suppressedBy = List.of();
    private List<String> warnings = List.of();

    @Override
    public SuppressedToken get() {
      return new SuppressedToken(
          mint,
          symbol,
          name,
          liquidityUsd,
          suppressedBy,
          warnings
      );
    }

    @Override
    public boolean test(final int fieldIndex, final JsonIterator ji) {
      switch (fieldIndex) {
        case 0 -> mint = PublicKeyEncoding.parseBase58Encoded(ji);
        case 1 -> symbol = ji.readString();
        case 2 -> name = ji.readString();
        case 3 -> liquidityUsd = ji.readDoubleOr(Double.NaN);
        case 4 -> suppressedBy = ji.readList(JsonIterator::readString);
        case 5 -> warnings = ji.readList(JsonIterator::readString);
        default -> ji.skip();
      }
      return true;
    }
  }
}
