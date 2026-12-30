package software.sava.idl.clients.tokensxyz.rest.response;

import systems.comodal.jsoniter.FieldIndexPredicate;
import systems.comodal.jsoniter.FieldMatcher;
import systems.comodal.jsoniter.JsonIterator;

import java.util.function.Supplier;

/// What tokens.xyz serves for a chain. A capability can be switched on for a chain at any time, so test these rather than
/// the chain id.
public record ChainCapabilities(boolean markets,
                                boolean dexMarkets,
                                boolean ohlcv,
                                boolean risk,
                                boolean executionQuality,
                                boolean swap,
                                boolean firstPartyLogos) {

  public static ChainCapabilities parse(final JsonIterator ji) {
    return ji.parseObject(Parser.FIELDS, new Parser());
  }

  static final class Parser implements FieldIndexPredicate, Supplier<ChainCapabilities> {

    static final FieldMatcher FIELDS = FieldMatcher.of(
        "markets",
        "dexMarkets",
        "ohlcv",
        "risk",
        "executionQuality",
        "swap",
        "firstPartyLogos"
    );

    private boolean markets;
    private boolean dexMarkets;
    private boolean ohlcv;
    private boolean risk;
    private boolean executionQuality;
    private boolean swap;
    private boolean firstPartyLogos;

    @Override
    public ChainCapabilities get() {
      return new ChainCapabilities(
          markets,
          dexMarkets,
          ohlcv,
          risk,
          executionQuality,
          swap,
          firstPartyLogos
      );
    }

    @Override
    public boolean test(final int fieldIndex, final JsonIterator ji) {
      switch (fieldIndex) {
        case 0 -> markets = ji.readBooleanOr(false);
        case 1 -> dexMarkets = ji.readBooleanOr(false);
        case 2 -> ohlcv = ji.readBooleanOr(false);
        case 3 -> risk = ji.readBooleanOr(false);
        case 4 -> executionQuality = ji.readBooleanOr(false);
        case 5 -> swap = ji.readBooleanOr(false);
        case 6 -> firstPartyLogos = ji.readBooleanOr(false);
        default -> ji.skip();
      }
      return true;
    }
  }
}
