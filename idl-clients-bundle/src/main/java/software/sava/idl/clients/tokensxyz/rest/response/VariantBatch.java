package software.sava.idl.clients.tokensxyz.rest.response;

import systems.comodal.jsoniter.FieldIndexPredicate;
import systems.comodal.jsoniter.FieldMatcher;
import systems.comodal.jsoniter.JsonIterator;

import java.util.List;
import java.util.function.Supplier;

/// The variants found for a set of keys.
///
/// @param missing the keys with no variant
public record VariantBatch(List<AssetVariant> variants,
                           List<MissingVariant> missing,
                           int total) {

  public static VariantBatch parse(final JsonIterator ji) {
    return ji.parseObject(Parser.FIELDS, new Parser());
  }

  static final class Parser implements FieldIndexPredicate, Supplier<VariantBatch> {

    static final FieldMatcher FIELDS = FieldMatcher.of(
        "variants",
        "missing",
        "total"
    );

    private List<AssetVariant> variants = List.of();
    private List<MissingVariant> missing = List.of();
    private int total;

    @Override
    public VariantBatch get() {
      return new VariantBatch(
          variants,
          missing,
          total
      );
    }

    @Override
    public boolean test(final int fieldIndex, final JsonIterator ji) {
      switch (fieldIndex) {
        case 0 -> variants = ji.readList(AssetVariant::parse);
        case 1 -> missing = ji.readList(MissingVariant::parse);
        case 2 -> total = ji.readInt();
        default -> ji.skip();
      }
      return true;
    }
  }
}
