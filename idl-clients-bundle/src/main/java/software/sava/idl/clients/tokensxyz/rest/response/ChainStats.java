package software.sava.idl.clients.tokensxyz.rest.response;

import systems.comodal.jsoniter.FieldIndexPredicate;
import systems.comodal.jsoniter.FieldMatcher;
import systems.comodal.jsoniter.JsonIterator;

import java.util.Map;
import java.util.OptionalLong;
import java.util.function.Supplier;

/// An asset's figures summed over its variants, on one chain or, in an [AssetAggregate], on all of them. Only variants that
/// pass the quality checks count, and only native ones toward `marketCap`, `fdv` and the supplies.
///
/// @param price               weighted by liquidity
/// @param excludedByIssuance  how many variants were left out of supply and market cap, by issuance
/// @param excludedCount       how many failed the quality checks and are in no sum
public record ChainStats(double price,
                         double priceChange24hPercent,
                         double priceChange1hPercent,
                         double liquidity,
                         double volume24hUSD,
                         OptionalLong trade24h,
                         double marketCap,
                         double fdv,
                         double circulatingSupply,
                         double totalSupply,
                         int variantCount,
                         int issuedVariantCount,
                         Map<String, Integer> excludedByIssuance,
                         int excludedCount,
                         Map<String, Integer> excludedByQuality) {

  public static ChainStats parse(final JsonIterator ji) {
    return ji.parseObject(Parser.FIELDS, new Parser());
  }

  static final class Parser implements FieldIndexPredicate, Supplier<ChainStats> {

    static final FieldMatcher FIELDS = FieldMatcher.of(
        "price",
        "priceChange24hPercent",
        "priceChange1hPercent",
        "liquidity",
        "volume24hUSD",
        "trade24h",
        "marketCap",
        "fdv",
        "circulatingSupply",
        "totalSupply",
        "variantCount",
        "issuedVariantCount",
        "excludedByIssuance",
        "excludedCount",
        "excludedByQuality"
    );

    private double price = Double.NaN;
    private double priceChange24hPercent = Double.NaN;
    private double priceChange1hPercent = Double.NaN;
    private double liquidity = Double.NaN;
    private double volume24hUSD = Double.NaN;
    private OptionalLong trade24h = OptionalLong.empty();
    private double marketCap = Double.NaN;
    private double fdv = Double.NaN;
    private double circulatingSupply = Double.NaN;
    private double totalSupply = Double.NaN;
    private int variantCount;
    private int issuedVariantCount;
    private Map<String, Integer> excludedByIssuance = Map.of();
    private int excludedCount;
    private Map<String, Integer> excludedByQuality = Map.of();

    @Override
    public ChainStats get() {
      return new ChainStats(
          price,
          priceChange24hPercent,
          priceChange1hPercent,
          liquidity,
          volume24hUSD,
          trade24h,
          marketCap,
          fdv,
          circulatingSupply,
          totalSupply,
          variantCount,
          issuedVariantCount,
          excludedByIssuance,
          excludedCount,
          excludedByQuality
      );
    }

    @Override
    public boolean test(final int fieldIndex, final JsonIterator ji) {
      switch (fieldIndex) {
        case 0 -> price = ji.readDoubleOr(Double.NaN);
        case 1 -> priceChange24hPercent = ji.readDoubleOr(Double.NaN);
        case 2 -> priceChange1hPercent = ji.readDoubleOr(Double.NaN);
        case 3 -> liquidity = ji.readDoubleOr(Double.NaN);
        case 4 -> volume24hUSD = ji.readDoubleOr(Double.NaN);
        case 5 -> trade24h = TokensXyzJson.readOptionalLong(ji);
        case 6 -> marketCap = ji.readDoubleOr(Double.NaN);
        case 7 -> fdv = ji.readDoubleOr(Double.NaN);
        case 8 -> circulatingSupply = ji.readDoubleOr(Double.NaN);
        case 9 -> totalSupply = ji.readDoubleOr(Double.NaN);
        case 10 -> variantCount = ji.readInt();
        case 11 -> issuedVariantCount = ji.readInt();
        case 12 -> excludedByIssuance = TokensXyzJson.readMap(ji, JsonIterator::readInt);
        case 13 -> excludedCount = ji.readInt();
        case 14 -> excludedByQuality = TokensXyzJson.readMap(ji, JsonIterator::readInt);
        default -> ji.skip();
      }
      return true;
    }
  }
}
