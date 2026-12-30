package software.sava.idl.clients.tokensxyz.rest.response;

import systems.comodal.jsoniter.FieldIndexPredicate;
import systems.comodal.jsoniter.FieldMatcher;
import systems.comodal.jsoniter.JsonIterator;

import java.util.List;
import java.util.function.Supplier;

/// @param chains every chain the asset has a variant on
public record AssetSummary(String assetId,
                           String name,
                           String symbol,
                           String category,
                           String imageUrl,
                           List<String> chains) {

  public static AssetSummary parse(final JsonIterator ji) {
    return ji.parseObject(Parser.FIELDS, new Parser());
  }

  static final class Parser implements FieldIndexPredicate, Supplier<AssetSummary> {

    static final FieldMatcher FIELDS = FieldMatcher.of(
        "assetId",
        "name",
        "symbol",
        "category",
        "imageUrl",
        "chains"
    );

    private String assetId;
    private String name;
    private String symbol;
    private String category;
    private String imageUrl;
    private List<String> chains = List.of();

    @Override
    public AssetSummary get() {
      return new AssetSummary(
          assetId,
          name,
          symbol,
          category,
          imageUrl,
          chains
      );
    }

    @Override
    public boolean test(final int fieldIndex, final JsonIterator ji) {
      switch (fieldIndex) {
        case 0 -> assetId = ji.readString();
        case 1 -> name = ji.readString();
        case 2 -> symbol = ji.readString();
        case 3 -> category = ji.readString();
        case 4 -> imageUrl = ji.readString();
        case 5 -> chains = ji.readList(JsonIterator::readString);
        default -> ji.skip();
      }
      return true;
    }
  }
}
