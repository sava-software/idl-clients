package software.sava.idl.clients.tokensxyz.rest.response;

import systems.comodal.jsoniter.FieldIndexPredicate;
import systems.comodal.jsoniter.FieldMatcher;
import systems.comodal.jsoniter.JsonIterator;

import java.util.OptionalInt;
import java.util.function.Supplier;

/// The gates a token had to pass. A numeric gate that is off is NaN or empty.
public record PolicyGates(double minLiquidityUsd,
                          boolean requireMarketData,
                          boolean suppressImpersonation,
                          OptionalInt minMarketScore,
                          OptionalInt minAgeDays,
                          boolean requireRegistry,
                          boolean suppressUnsafeAuthorities) {

  public static PolicyGates parse(final JsonIterator ji) {
    return ji.parseObject(Parser.FIELDS, new Parser());
  }

  static final class Parser implements FieldIndexPredicate, Supplier<PolicyGates> {

    static final FieldMatcher FIELDS = FieldMatcher.of(
        "minLiquidityUsd",
        "requireMarketData",
        "suppressImpersonation",
        "minMarketScore",
        "minAgeDays",
        "requireRegistry",
        "suppressUnsafeAuthorities"
    );

    private double minLiquidityUsd = Double.NaN;
    private boolean requireMarketData;
    private boolean suppressImpersonation;
    private OptionalInt minMarketScore = OptionalInt.empty();
    private OptionalInt minAgeDays = OptionalInt.empty();
    private boolean requireRegistry;
    private boolean suppressUnsafeAuthorities;

    @Override
    public PolicyGates get() {
      return new PolicyGates(
          minLiquidityUsd,
          requireMarketData,
          suppressImpersonation,
          minMarketScore,
          minAgeDays,
          requireRegistry,
          suppressUnsafeAuthorities
      );
    }

    @Override
    public boolean test(final int fieldIndex, final JsonIterator ji) {
      switch (fieldIndex) {
        case 0 -> minLiquidityUsd = ji.readDoubleOr(Double.NaN);
        case 1 -> requireMarketData = ji.readBooleanOr(false);
        case 2 -> suppressImpersonation = ji.readBooleanOr(false);
        case 3 -> minMarketScore = TokensXyzJson.readOptionalInt(ji);
        case 4 -> minAgeDays = TokensXyzJson.readOptionalInt(ji);
        case 5 -> requireRegistry = ji.readBooleanOr(false);
        case 6 -> suppressUnsafeAuthorities = ji.readBooleanOr(false);
        default -> ji.skip();
      }
      return true;
    }
  }
}
