package software.sava.idl.clients.tokensxyz.rest.response;

import systems.comodal.jsoniter.FieldIndexPredicate;
import systems.comodal.jsoniter.FieldMatcher;
import systems.comodal.jsoniter.JsonIterator;

import java.util.List;
import java.util.function.Supplier;

/// A page of one asset's variants.
///
/// @param assetId the canonical id, also when an alias was requested
/// @param total   how many variants match, on every page
public record AssetVariantPage(String assetId,
                               List<AssetVariant> variants,
                               int total,
                               String sort) {

  public static AssetVariantPage parse(final JsonIterator ji) {
    return ji.parseObject(Parser.FIELDS, new Parser());
  }

  static final class Parser implements FieldIndexPredicate, Supplier<AssetVariantPage> {

    static final FieldMatcher FIELDS = FieldMatcher.of(
        "assetId",
        "variants",
        "total",
        "sort"
    );

    private String assetId;
    private List<AssetVariant> variants = List.of();
    private int total;
    private String sort;

    @Override
    public AssetVariantPage get() {
      return new AssetVariantPage(
          assetId,
          variants,
          total,
          sort
      );
    }

    @Override
    public boolean test(final int fieldIndex, final JsonIterator ji) {
      switch (fieldIndex) {
        case 0 -> assetId = ji.readString();
        case 1 -> variants = ji.readList(AssetVariant::parse);
        case 2 -> total = ji.readInt();
        case 3 -> sort = ji.readString();
        default -> ji.skip();
      }
      return true;
    }
  }
}
