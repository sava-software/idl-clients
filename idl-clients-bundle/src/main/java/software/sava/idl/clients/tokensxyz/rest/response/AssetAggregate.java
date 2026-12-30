package software.sava.idl.clients.tokensxyz.rest.response;

import systems.comodal.jsoniter.FieldIndexPredicate;
import systems.comodal.jsoniter.FieldMatcher;
import systems.comodal.jsoniter.JsonIterator;

import java.util.function.Supplier;

/// An asset's figures across every chain.
///
/// @param excludedFromSupplyCount how many bridged, wrapped and derivative variants were left out of supply and market cap
public record AssetAggregate(ChainStats stats,
                             int chainCount,
                             int excludedFromSupplyCount) {

  public static AssetAggregate parse(final JsonIterator ji) {
    return ji.parseObject(Parser.FIELDS, new Parser());
  }

  static final class Parser implements FieldIndexPredicate, Supplier<AssetAggregate> {

    static final FieldMatcher FIELDS = FieldMatcher.of(ChainStats.Parser.FIELDS,
        "chainCount",
        "excludedFromSupplyCount"
    );

    private final ChainStats.Parser stats = new ChainStats.Parser();
    private int chainCount;
    private int excludedFromSupplyCount;

    @Override
    public AssetAggregate get() {
      return new AssetAggregate(
          stats.get(),
          chainCount,
          excludedFromSupplyCount
      );
    }

    @Override
    public boolean test(final int fieldIndex, final JsonIterator ji) {
      switch (fieldIndex) {
        case 15 -> chainCount = ji.readInt();
        case 16 -> excludedFromSupplyCount = ji.readInt();
        default -> stats.test(fieldIndex, ji);
      }
      return true;
    }
  }
}
