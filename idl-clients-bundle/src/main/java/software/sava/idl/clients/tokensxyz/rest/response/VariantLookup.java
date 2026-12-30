package software.sava.idl.clients.tokensxyz.rest.response;

import systems.comodal.jsoniter.FieldIndexPredicate;
import systems.comodal.jsoniter.FieldMatcher;
import systems.comodal.jsoniter.JsonIterator;

import java.util.function.Supplier;

/// A variant and the asset it represents.
public record VariantLookup(AssetVariant variant,
                            AssetSummary asset) {

  public static VariantLookup parse(final JsonIterator ji) {
    return ji.parseObject(Parser.FIELDS, new Parser());
  }

  static final class Parser implements FieldIndexPredicate, Supplier<VariantLookup> {

    static final FieldMatcher FIELDS = FieldMatcher.of(
        "variant",
        "asset"
    );

    private AssetVariant variant;
    private AssetSummary asset;

    @Override
    public VariantLookup get() {
      return new VariantLookup(
          variant,
          asset
      );
    }

    @Override
    public boolean test(final int fieldIndex, final JsonIterator ji) {
      switch (fieldIndex) {
        case 0 -> variant = ji.readOrNull(AssetVariant::parse);
        case 1 -> asset = ji.readOrNull(AssetSummary::parse);
        default -> ji.skip();
      }
      return true;
    }
  }
}
