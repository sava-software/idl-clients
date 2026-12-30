package software.sava.idl.clients.tokensxyz.rest.response;

import systems.comodal.jsoniter.FieldIndexPredicate;
import systems.comodal.jsoniter.FieldMatcher;
import systems.comodal.jsoniter.JsonIterator;

import java.time.Instant;
import java.util.OptionalInt;
import java.util.OptionalLong;
import java.util.function.Supplier;

/// @param dataAsOf when the freshest of these figures was taken
public record TokenMarket(double price,
                          double liquidityUsd,
                          double volume24hUsd,
                          double marketCapUsd,
                          double priceChange24hPercent,
                          OptionalLong holderCount,
                          OptionalInt decimals,
                          String logoURI,
                          Instant dataAsOf) {

  public static TokenMarket parse(final JsonIterator ji) {
    return ji.parseObject(Parser.FIELDS, new Parser());
  }

  static final class Parser implements FieldIndexPredicate, Supplier<TokenMarket> {

    static final FieldMatcher FIELDS = FieldMatcher.of(
        "price",
        "liquidityUsd",
        "volume24hUsd",
        "marketCapUsd",
        "priceChange24hPercent",
        "holderCount",
        "decimals",
        "logoURI",
        "dataAsOf"
    );

    private double price = Double.NaN;
    private double liquidityUsd = Double.NaN;
    private double volume24hUsd = Double.NaN;
    private double marketCapUsd = Double.NaN;
    private double priceChange24hPercent = Double.NaN;
    private OptionalLong holderCount = OptionalLong.empty();
    private OptionalInt decimals = OptionalInt.empty();
    private String logoURI;
    private Instant dataAsOf;

    @Override
    public TokenMarket get() {
      return new TokenMarket(
          price,
          liquidityUsd,
          volume24hUsd,
          marketCapUsd,
          priceChange24hPercent,
          holderCount,
          decimals,
          logoURI,
          dataAsOf
      );
    }

    @Override
    public boolean test(final int fieldIndex, final JsonIterator ji) {
      switch (fieldIndex) {
        case 0 -> price = ji.readDoubleOr(Double.NaN);
        case 1 -> liquidityUsd = ji.readDoubleOr(Double.NaN);
        case 2 -> volume24hUsd = ji.readDoubleOr(Double.NaN);
        case 3 -> marketCapUsd = ji.readDoubleOr(Double.NaN);
        case 4 -> priceChange24hPercent = ji.readDoubleOr(Double.NaN);
        case 5 -> holderCount = TokensXyzJson.readOptionalLong(ji);
        case 6 -> decimals = TokensXyzJson.readOptionalInt(ji);
        case 7 -> logoURI = ji.readString();
        case 8 -> dataAsOf = TokensXyzJson.readTimestamp(ji);
        default -> ji.skip();
      }
      return true;
    }
  }
}
