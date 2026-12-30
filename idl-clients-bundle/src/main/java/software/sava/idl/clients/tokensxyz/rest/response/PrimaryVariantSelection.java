package software.sava.idl.clients.tokensxyz.rest.response;

import systems.comodal.jsoniter.FieldIndexPredicate;
import systems.comodal.jsoniter.FieldMatcher;
import systems.comodal.jsoniter.JsonIterator;

import java.util.function.Supplier;

/// Why an asset's primary variant was chosen.
///
/// @param pool   the candidates it was chosen from
/// @param reason the ranking rule that decided, such as `liquidity`
public record PrimaryVariantSelection(String pool,
                                      String reason) {

  public static PrimaryVariantSelection parse(final JsonIterator ji) {
    return ji.parseObject(Parser.FIELDS, new Parser());
  }

  static final class Parser implements FieldIndexPredicate, Supplier<PrimaryVariantSelection> {

    static final FieldMatcher FIELDS = FieldMatcher.of(
        "pool",
        "reason"
    );

    private String pool;
    private String reason;

    @Override
    public PrimaryVariantSelection get() {
      return new PrimaryVariantSelection(
          pool,
          reason
      );
    }

    @Override
    public boolean test(final int fieldIndex, final JsonIterator ji) {
      switch (fieldIndex) {
        case 0 -> pool = ji.readString();
        case 1 -> reason = ji.readString();
        default -> ji.skip();
      }
      return true;
    }
  }
}
