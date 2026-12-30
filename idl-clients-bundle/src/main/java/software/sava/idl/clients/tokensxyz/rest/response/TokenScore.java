package software.sava.idl.clients.tokensxyz.rest.response;

import systems.comodal.jsoniter.FieldIndexPredicate;
import systems.comodal.jsoniter.FieldMatcher;
import systems.comodal.jsoniter.JsonIterator;

import java.util.Map;
import java.util.function.Supplier;

/// @param components the parts of `total` by name, each from 0 to 100
public record TokenScore(double total,
                         Map<String, Double> components) {

  public static TokenScore parse(final JsonIterator ji) {
    return ji.parseObject(Parser.FIELDS, new Parser());
  }

  static final class Parser implements FieldIndexPredicate, Supplier<TokenScore> {

    static final FieldMatcher FIELDS = FieldMatcher.of(
        "total",
        "components"
    );

    private double total = Double.NaN;
    private Map<String, Double> components = Map.of();

    @Override
    public TokenScore get() {
      return new TokenScore(
          total,
          components
      );
    }

    @Override
    public boolean test(final int fieldIndex, final JsonIterator ji) {
      switch (fieldIndex) {
        case 0 -> total = ji.readDoubleOr(Double.NaN);
        case 1 -> components = TokensXyzJson.readMap(ji, JsonIterator::readDouble);
        default -> ji.skip();
      }
      return true;
    }
  }
}
