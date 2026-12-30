package software.sava.idl.clients.tokensxyz.rest.response;

import systems.comodal.jsoniter.FieldIndexPredicate;
import systems.comodal.jsoniter.FieldMatcher;
import systems.comodal.jsoniter.JsonIterator;

import java.time.Instant;
import java.util.OptionalLong;
import java.util.function.Supplier;

/// A variant's own market on its chain.
///
/// @param totalSupply       on this chain, as is `circulatingSupply`
/// @param asOf              the provider's timestamp, which only a trade-sourced Solana row has; otherwise use `lastFetchedAt`
public record VariantMarket(String source,
                            String metricsSource,
                            double price,
                            double liquidity,
                            double volume1hUSD,
                            double volume24hUSD,
                            OptionalLong trade1h,
                            OptionalLong trade24h,
                            OptionalLong uniqueWallet1h,
                            OptionalLong uniqueWallet24h,
                            double marketCap,
                            double fdv,
                            OptionalLong holder,
                            double totalSupply,
                            double circulatingSupply,
                            double priceChange1hPercent,
                            double priceChange24hPercent,
                            Instant lastTradeAt,
                            Instant asOf,
                            Instant lastFetchedAt,
                            MarketQuality quality) {

  public static VariantMarket parse(final JsonIterator ji) {
    return ji.parseObject(Parser.FIELDS, new Parser());
  }

  static final class Parser implements FieldIndexPredicate, Supplier<VariantMarket> {

    static final FieldMatcher FIELDS = FieldMatcher.of(
        "source",
        "metricsSource",
        "price",
        "liquidity",
        "volume1hUSD",
        "volume24hUSD",
        "trade1h",
        "trade24h",
        "uniqueWallet1h",
        "uniqueWallet24h",
        "marketCap",
        "fdv",
        "holder",
        "totalSupply",
        "circulatingSupply",
        "priceChange1hPercent",
        "priceChange24hPercent",
        "lastTradeAt",
        "asOf",
        "lastFetchedAt",
        "quality"
    );

    private String source;
    private String metricsSource;
    private double price = Double.NaN;
    private double liquidity = Double.NaN;
    private double volume1hUSD = Double.NaN;
    private double volume24hUSD = Double.NaN;
    private OptionalLong trade1h = OptionalLong.empty();
    private OptionalLong trade24h = OptionalLong.empty();
    private OptionalLong uniqueWallet1h = OptionalLong.empty();
    private OptionalLong uniqueWallet24h = OptionalLong.empty();
    private double marketCap = Double.NaN;
    private double fdv = Double.NaN;
    private OptionalLong holder = OptionalLong.empty();
    private double totalSupply = Double.NaN;
    private double circulatingSupply = Double.NaN;
    private double priceChange1hPercent = Double.NaN;
    private double priceChange24hPercent = Double.NaN;
    private Instant lastTradeAt;
    private Instant asOf;
    private Instant lastFetchedAt;
    private MarketQuality quality;

    @Override
    public VariantMarket get() {
      return new VariantMarket(
          source,
          metricsSource,
          price,
          liquidity,
          volume1hUSD,
          volume24hUSD,
          trade1h,
          trade24h,
          uniqueWallet1h,
          uniqueWallet24h,
          marketCap,
          fdv,
          holder,
          totalSupply,
          circulatingSupply,
          priceChange1hPercent,
          priceChange24hPercent,
          lastTradeAt,
          asOf,
          lastFetchedAt,
          quality
      );
    }

    @Override
    public boolean test(final int fieldIndex, final JsonIterator ji) {
      switch (fieldIndex) {
        case 0 -> source = ji.readString();
        case 1 -> metricsSource = ji.readString();
        case 2 -> price = ji.readDoubleOr(Double.NaN);
        case 3 -> liquidity = ji.readDoubleOr(Double.NaN);
        case 4 -> volume1hUSD = ji.readDoubleOr(Double.NaN);
        case 5 -> volume24hUSD = ji.readDoubleOr(Double.NaN);
        case 6 -> trade1h = TokensXyzJson.readOptionalLong(ji);
        case 7 -> trade24h = TokensXyzJson.readOptionalLong(ji);
        case 8 -> uniqueWallet1h = TokensXyzJson.readOptionalLong(ji);
        case 9 -> uniqueWallet24h = TokensXyzJson.readOptionalLong(ji);
        case 10 -> marketCap = ji.readDoubleOr(Double.NaN);
        case 11 -> fdv = ji.readDoubleOr(Double.NaN);
        case 12 -> holder = TokensXyzJson.readOptionalLong(ji);
        case 13 -> totalSupply = ji.readDoubleOr(Double.NaN);
        case 14 -> circulatingSupply = ji.readDoubleOr(Double.NaN);
        case 15 -> priceChange1hPercent = ji.readDoubleOr(Double.NaN);
        case 16 -> priceChange24hPercent = ji.readDoubleOr(Double.NaN);
        case 17 -> lastTradeAt = TokensXyzJson.readTimestamp(ji);
        case 18 -> asOf = TokensXyzJson.readTimestamp(ji);
        case 19 -> lastFetchedAt = TokensXyzJson.readTimestamp(ji);
        case 20 -> quality = ji.readOrNull(MarketQuality::parse);
        default -> ji.skip();
      }
      return true;
    }
  }
}
