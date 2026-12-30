package software.sava.idl.clients.tokensxyz.rest.response;

import systems.comodal.jsoniter.FieldIndexPredicate;
import systems.comodal.jsoniter.FieldMatcher;
import systems.comodal.jsoniter.JsonIterator;

import java.time.Instant;
import java.util.function.Supplier;

/// The off-chain market of an asset or variant. Which components are set depends on `source`: `coingecko` has `coinId` and the
/// supplies, `stock` has `symbol`, and `prestocks` has `symbol`, `key` and the mark.
///
/// @param key the Solana variant a `prestocks` mark is derived from
public record ReferenceMarket(String source,
                              String coinId,
                              String symbol,
                              String key,
                              double price,
                              double marketCap,
                              double volume24hUSD,
                              double priceChange24hPercent,
                              double circulatingSupply,
                              double totalSupply,
                              double maxSupply,
                              double markPriceUsd,
                              double markValuationUsd,
                              double impliedValuationUsd,
                              double premiumToMarkPercent,
                              Instant asOf,
                              Instant lastFetchedAt) {

  public static ReferenceMarket parse(final JsonIterator ji) {
    return ji.parseObject(Parser.FIELDS, new Parser());
  }

  static final class Parser implements FieldIndexPredicate, Supplier<ReferenceMarket> {

    static final FieldMatcher FIELDS = FieldMatcher.of(
        "source",
        "coinId",
        "symbol",
        "key",
        "price",
        "marketCap",
        "volume24hUSD",
        "priceChange24hPercent",
        "circulatingSupply",
        "totalSupply",
        "maxSupply",
        "markPriceUsd",
        "markValuationUsd",
        "impliedValuationUsd",
        "premiumToMarkPercent",
        "asOf",
        "lastFetchedAt"
    );

    private String source;
    private String coinId;
    private String symbol;
    private String key;
    private double price = Double.NaN;
    private double marketCap = Double.NaN;
    private double volume24hUSD = Double.NaN;
    private double priceChange24hPercent = Double.NaN;
    private double circulatingSupply = Double.NaN;
    private double totalSupply = Double.NaN;
    private double maxSupply = Double.NaN;
    private double markPriceUsd = Double.NaN;
    private double markValuationUsd = Double.NaN;
    private double impliedValuationUsd = Double.NaN;
    private double premiumToMarkPercent = Double.NaN;
    private Instant asOf;
    private Instant lastFetchedAt;

    @Override
    public ReferenceMarket get() {
      return new ReferenceMarket(
          source,
          coinId,
          symbol,
          key,
          price,
          marketCap,
          volume24hUSD,
          priceChange24hPercent,
          circulatingSupply,
          totalSupply,
          maxSupply,
          markPriceUsd,
          markValuationUsd,
          impliedValuationUsd,
          premiumToMarkPercent,
          asOf,
          lastFetchedAt
      );
    }

    @Override
    public boolean test(final int fieldIndex, final JsonIterator ji) {
      switch (fieldIndex) {
        case 0 -> source = ji.readString();
        case 1 -> coinId = ji.readString();
        case 2 -> symbol = ji.readString();
        case 3 -> key = ji.readString();
        case 4 -> price = ji.readDoubleOr(Double.NaN);
        case 5 -> marketCap = ji.readDoubleOr(Double.NaN);
        case 6 -> volume24hUSD = ji.readDoubleOr(Double.NaN);
        case 7 -> priceChange24hPercent = ji.readDoubleOr(Double.NaN);
        case 8 -> circulatingSupply = ji.readDoubleOr(Double.NaN);
        case 9 -> totalSupply = ji.readDoubleOr(Double.NaN);
        case 10 -> maxSupply = ji.readDoubleOr(Double.NaN);
        case 11 -> markPriceUsd = ji.readDoubleOr(Double.NaN);
        case 12 -> markValuationUsd = ji.readDoubleOr(Double.NaN);
        case 13 -> impliedValuationUsd = ji.readDoubleOr(Double.NaN);
        case 14 -> premiumToMarkPercent = ji.readDoubleOr(Double.NaN);
        case 15 -> asOf = TokensXyzJson.readTimestamp(ji);
        case 16 -> lastFetchedAt = TokensXyzJson.readTimestamp(ji);
        default -> ji.skip();
      }
      return true;
    }
  }
}
