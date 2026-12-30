package software.sava.idl.clients.tokensxyz.rest.response;

import systems.comodal.jsoniter.FieldIndexPredicate;
import systems.comodal.jsoniter.FieldMatcher;
import systems.comodal.jsoniter.JsonIterator;

import java.util.List;
import java.util.function.Supplier;

/// Whether a market counts toward its asset's sums.
///
/// @param reasons why it does not, such as `stale`, `dust` or `price_outlier`
public record MarketQuality(boolean included,
                            List<String> reasons) {

  public static MarketQuality parse(final JsonIterator ji) {
    return ji.parseObject(Parser.FIELDS, new Parser());
  }

  static final class Parser implements FieldIndexPredicate, Supplier<MarketQuality> {

    static final FieldMatcher FIELDS = FieldMatcher.of(
        "included",
        "reasons"
    );

    private boolean included;
    private List<String> reasons = List.of();

    @Override
    public MarketQuality get() {
      return new MarketQuality(
          included,
          reasons
      );
    }

    @Override
    public boolean test(final int fieldIndex, final JsonIterator ji) {
      switch (fieldIndex) {
        case 0 -> included = ji.readBooleanOr(false);
        case 1 -> reasons = ji.readList(JsonIterator::readString);
        default -> ji.skip();
      }
      return true;
    }
  }
}
