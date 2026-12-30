package software.sava.idl.clients.tokensxyz.rest.response;

import systems.comodal.jsoniter.FieldIndexPredicate;
import systems.comodal.jsoniter.FieldMatcher;
import systems.comodal.jsoniter.JsonIterator;

import java.util.List;
import java.util.function.Supplier;

/// A page of the assets list.
///
/// @param total how many assets match, on every page
/// @param list  the list's slug, or `all`
public record AssetPage(List<Asset> assets,
                        int total,
                        String list,
                        String primaryVariantStrategy,
                        String primaryScope) {

  public static AssetPage parse(final JsonIterator ji) {
    return ji.parseObject(Parser.FIELDS, new Parser());
  }

  static final class Parser implements FieldIndexPredicate, Supplier<AssetPage> {

    static final FieldMatcher FIELDS = FieldMatcher.of(
        "assets",
        "total",
        "list",
        "primaryVariantStrategy",
        "primaryScope"
    );

    private List<Asset> assets = List.of();
    private int total;
    private String list;
    private String primaryVariantStrategy;
    private String primaryScope;

    @Override
    public AssetPage get() {
      return new AssetPage(
          assets,
          total,
          list,
          primaryVariantStrategy,
          primaryScope
      );
    }

    @Override
    public boolean test(final int fieldIndex, final JsonIterator ji) {
      switch (fieldIndex) {
        case 0 -> assets = ji.readList(Asset::parse);
        case 1 -> total = ji.readInt();
        case 2 -> list = ji.readString();
        case 3 -> primaryVariantStrategy = ji.readString();
        case 4 -> primaryScope = ji.readString();
        default -> ji.skip();
      }
      return true;
    }
  }
}
