package software.sava.idl.clients.tokensxyz.rest.response;

import systems.comodal.jsoniter.FieldIndexPredicate;
import systems.comodal.jsoniter.FieldMatcher;
import systems.comodal.jsoniter.JsonIterator;

import java.time.Instant;
import java.util.function.Supplier;

/// The PreStocks reference mark of a tokenized pre-IPO equity.
///
/// @param impliedValuationUsd from the variant's on-chain price
public record PreStocksMark(String symbol,
                            double markPriceUsd,
                            double markValuationUsd,
                            double impliedValuationUsd,
                            double premiumToMarkPercent,
                            Instant lastFetchedAt) {

  public static PreStocksMark parse(final JsonIterator ji) {
    return ji.parseObject(Parser.FIELDS, new Parser());
  }

  static final class Parser implements FieldIndexPredicate, Supplier<PreStocksMark> {

    static final FieldMatcher FIELDS = FieldMatcher.of(
        "symbol",
        "markPriceUsd",
        "markValuationUsd",
        "impliedValuationUsd",
        "premiumToMarkPercent",
        "lastFetchedAt"
    );

    private String symbol;
    private double markPriceUsd = Double.NaN;
    private double markValuationUsd = Double.NaN;
    private double impliedValuationUsd = Double.NaN;
    private double premiumToMarkPercent = Double.NaN;
    private Instant lastFetchedAt;

    @Override
    public PreStocksMark get() {
      return new PreStocksMark(
          symbol,
          markPriceUsd,
          markValuationUsd,
          impliedValuationUsd,
          premiumToMarkPercent,
          lastFetchedAt
      );
    }

    @Override
    public boolean test(final int fieldIndex, final JsonIterator ji) {
      switch (fieldIndex) {
        case 0 -> symbol = ji.readString();
        case 1 -> markPriceUsd = ji.readDoubleOr(Double.NaN);
        case 2 -> markValuationUsd = ji.readDoubleOr(Double.NaN);
        case 3 -> impliedValuationUsd = ji.readDoubleOr(Double.NaN);
        case 4 -> premiumToMarkPercent = ji.readDoubleOr(Double.NaN);
        case 5 -> lastFetchedAt = TokensXyzJson.readTimestamp(ji);
        default -> ji.skip();
      }
      return true;
    }
  }
}
