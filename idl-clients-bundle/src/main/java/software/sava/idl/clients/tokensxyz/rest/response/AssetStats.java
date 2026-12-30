package software.sava.idl.clients.tokensxyz.rest.response;

import systems.comodal.jsoniter.FieldIndexPredicate;
import systems.comodal.jsoniter.FieldMatcher;
import systems.comodal.jsoniter.JsonIterator;

import java.util.Map;
import java.util.function.Supplier;

/// An asset's headline figures, from its reference market where there is one and its on-chain aggregate otherwise.
///
/// @param source         where each figure came from, by figure: `coingecko`, `stock` or `onchain`. An unknown figure has no entry.
/// @param volume30dScope the chains `volume30dUSD` covers: `all` or `solana`
public record AssetStats(double price,
                         double liquidity,
                         double volume24hUSD,
                         double volume30dUSD,
                         double marketCap,
                         double fdv,
                         double priceChange24hPercent,
                         double priceChange1hPercent,
                         double totalSupply,
                         double circulatingSupply,
                         Map<String, String> source,
                         String volume30dScope) {

  public static AssetStats parse(final JsonIterator ji) {
    return ji.parseObject(Parser.FIELDS, new Parser());
  }

  static final class Parser implements FieldIndexPredicate, Supplier<AssetStats> {

    static final FieldMatcher FIELDS = FieldMatcher.of(
        "price",
        "liquidity",
        "volume24hUSD",
        "volume30dUSD",
        "marketCap",
        "fdv",
        "priceChange24hPercent",
        "priceChange1hPercent",
        "totalSupply",
        "circulatingSupply",
        "source",
        "volume30dScope"
    );

    private double price = Double.NaN;
    private double liquidity = Double.NaN;
    private double volume24hUSD = Double.NaN;
    private double volume30dUSD = Double.NaN;
    private double marketCap = Double.NaN;
    private double fdv = Double.NaN;
    private double priceChange24hPercent = Double.NaN;
    private double priceChange1hPercent = Double.NaN;
    private double totalSupply = Double.NaN;
    private double circulatingSupply = Double.NaN;
    private Map<String, String> source = Map.of();
    private String volume30dScope;

    @Override
    public AssetStats get() {
      return new AssetStats(
          price,
          liquidity,
          volume24hUSD,
          volume30dUSD,
          marketCap,
          fdv,
          priceChange24hPercent,
          priceChange1hPercent,
          totalSupply,
          circulatingSupply,
          source,
          volume30dScope
      );
    }

    @Override
    public boolean test(final int fieldIndex, final JsonIterator ji) {
      switch (fieldIndex) {
        case 0 -> price = ji.readDoubleOr(Double.NaN);
        case 1 -> liquidity = ji.readDoubleOr(Double.NaN);
        case 2 -> volume24hUSD = ji.readDoubleOr(Double.NaN);
        case 3 -> volume30dUSD = ji.readDoubleOr(Double.NaN);
        case 4 -> marketCap = ji.readDoubleOr(Double.NaN);
        case 5 -> fdv = ji.readDoubleOr(Double.NaN);
        case 6 -> priceChange24hPercent = ji.readDoubleOr(Double.NaN);
        case 7 -> priceChange1hPercent = ji.readDoubleOr(Double.NaN);
        case 8 -> totalSupply = ji.readDoubleOr(Double.NaN);
        case 9 -> circulatingSupply = ji.readDoubleOr(Double.NaN);
        case 10 -> source = TokensXyzJson.readMap(ji, JsonIterator::readString);
        case 11 -> volume30dScope = ji.readString();
        default -> ji.skip();
      }
      return true;
    }
  }
}
