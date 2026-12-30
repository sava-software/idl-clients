package software.sava.idl.clients.tokensxyz.rest.response;

import systems.comodal.jsoniter.FieldIndexPredicate;
import systems.comodal.jsoniter.FieldMatcher;
import systems.comodal.jsoniter.JsonIterator;

import java.time.Instant;
import java.util.function.Supplier;

/// How well a stablecoin variant holds its peg.
///
/// @param deviationPct in percent, negative below the peg
public record PegHealth(String provider,
                        String referenceKind,
                        String tier,
                        double deviationPct,
                        Instant updatedAt,
                        boolean stale) {

  public static PegHealth parse(final JsonIterator ji) {
    return ji.parseObject(Parser.FIELDS, new Parser());
  }

  static final class Parser implements FieldIndexPredicate, Supplier<PegHealth> {

    static final FieldMatcher FIELDS = FieldMatcher.of(
        "provider",
        "referenceKind",
        "tier",
        "deviationPct",
        "updatedAt",
        "stale"
    );

    private String provider;
    private String referenceKind;
    private String tier;
    private double deviationPct = Double.NaN;
    private Instant updatedAt;
    private boolean stale;

    @Override
    public PegHealth get() {
      return new PegHealth(
          provider,
          referenceKind,
          tier,
          deviationPct,
          updatedAt,
          stale
      );
    }

    @Override
    public boolean test(final int fieldIndex, final JsonIterator ji) {
      switch (fieldIndex) {
        case 0 -> provider = ji.readString();
        case 1 -> referenceKind = ji.readString();
        case 2 -> tier = ji.readString();
        case 3 -> deviationPct = ji.readDoubleOr(Double.NaN);
        case 4 -> updatedAt = TokensXyzJson.readTimestamp(ji);
        case 5 -> stale = ji.readBooleanOr(false);
        default -> ji.skip();
      }
      return true;
    }
  }
}
