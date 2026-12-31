package software.sava.idl.clients.tokensxyz.rest.response;

import systems.comodal.jsoniter.FieldIndexPredicate;
import systems.comodal.jsoniter.FieldMatcher;
import systems.comodal.jsoniter.JsonIterator;

import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
import java.util.function.Supplier;

/// A curated asset, such as `usd` or `tesla`, and the tokens that represent it on each chain.
///
/// @param symbols                 the canonical symbol, then those of the variants
/// @param chains                  every chain with a variant, whatever chain was asked for; the keys of `chainStats`
/// @param advisories              the most severe first; includes those of variants the assets list leaves out. Empty when
///                                tokens.xyz has no warning, null when the response does not say
/// @param primaryVariantStrategy  the one applied to this asset, which for an equity can differ from the one requested
/// @param rank                    the position in the assets list, from 0; empty for a single asset
/// @param variants                empty in the assets list unless requested
/// @param resolvedBy              how a single asset's id was matched: `assetId`, `alias` or `rename`; null in the assets list
public record Asset(String assetId,
                    String name,
                    String symbol,
                    String description,
                    String category,
                    List<String> aliases,
                    List<String> symbols,
                    String imageUrl,
                    String coingeckoId,
                    List<String> chains,
                    AssetStats stats,
                    Map<String, ChainStats> chainStats,
                    AssetAggregate aggregate,
                    ReferenceMarket referenceMarket,
                    List<TokenAdvisory> advisories,
                    String primaryVariantStrategy,
                    String primaryScope,
                    PrimaryVariantSelection primaryVariantSelection,
                    AssetVariant primaryVariant,
                    Map<String, AssetVariant> primaryVariantByChain,
                    OptionalInt rank,
                    List<AssetVariant> variants,
                    String resolvedBy) {

  public static Asset parse(final JsonIterator ji) {
    return ji.parseObject(Parser.FIELDS, new Parser());
  }

  static final class Parser implements FieldIndexPredicate, Supplier<Asset> {

    static final FieldMatcher FIELDS = FieldMatcher.of(
        "assetId",
        "name",
        "symbol",
        "description",
        "category",
        "aliases",
        "symbols",
        "imageUrl",
        "coingeckoId",
        "chains",
        "stats",
        "chainStats",
        "aggregate",
        "referenceMarket",
        "advisories",
        "primaryVariantStrategy",
        "primaryScope",
        "primaryVariantSelection",
        "primaryVariant",
        "primaryVariantByChain",
        "rank",
        "variants",
        "resolvedBy"
    );

    private String assetId;
    private String name;
    private String symbol;
    private String description;
    private String category;
    private List<String> aliases = List.of();
    private List<String> symbols = List.of();
    private String imageUrl;
    private String coingeckoId;
    private List<String> chains = List.of();
    private AssetStats stats;
    private Map<String, ChainStats> chainStats = Map.of();
    private AssetAggregate aggregate;
    private ReferenceMarket referenceMarket;
    private List<TokenAdvisory> advisories;
    private String primaryVariantStrategy;
    private String primaryScope;
    private PrimaryVariantSelection primaryVariantSelection;
    private AssetVariant primaryVariant;
    private Map<String, AssetVariant> primaryVariantByChain = Map.of();
    private OptionalInt rank = OptionalInt.empty();
    private List<AssetVariant> variants = List.of();
    private String resolvedBy;

    @Override
    public Asset get() {
      return new Asset(
          assetId,
          name,
          symbol,
          description,
          category,
          aliases,
          symbols,
          imageUrl,
          coingeckoId,
          chains,
          stats,
          chainStats,
          aggregate,
          referenceMarket,
          advisories,
          primaryVariantStrategy,
          primaryScope,
          primaryVariantSelection,
          primaryVariant,
          primaryVariantByChain,
          rank,
          variants,
          resolvedBy
      );
    }

    @Override
    public boolean test(final int fieldIndex, final JsonIterator ji) {
      switch (fieldIndex) {
        case 0 -> assetId = ji.readString();
        case 1 -> name = ji.readString();
        case 2 -> symbol = ji.readString();
        case 3 -> description = ji.readString();
        case 4 -> category = ji.readString();
        case 5 -> aliases = ji.readList(JsonIterator::readString);
        case 6 -> symbols = ji.readList(JsonIterator::readString);
        case 7 -> imageUrl = ji.readString();
        case 8 -> coingeckoId = ji.readString();
        case 9 -> chains = ji.readList(JsonIterator::readString);
        case 10 -> stats = ji.readOrNull(AssetStats::parse);
        case 11 -> chainStats = TokensXyzJson.readMap(ji, ChainStats::parse);
        case 12 -> aggregate = ji.readOrNull(AssetAggregate::parse);
        case 13 -> referenceMarket = ji.readOrNull(ReferenceMarket::parse);
        case 14 -> advisories = ji.notNull() ? ji.readList(TokenAdvisory::parse) : null;
        case 15 -> primaryVariantStrategy = ji.readString();
        case 16 -> primaryScope = ji.readString();
        case 17 -> primaryVariantSelection = ji.readOrNull(PrimaryVariantSelection::parse);
        case 18 -> primaryVariant = ji.readOrNull(AssetVariant::parse);
        case 19 -> primaryVariantByChain = TokensXyzJson.readMap(ji, AssetVariant::parse);
        case 20 -> rank = TokensXyzJson.readOptionalInt(ji);
        case 21 -> variants = ji.readList(AssetVariant::parse);
        case 22 -> resolvedBy = ji.readString();
        default -> ji.skip();
      }
      return true;
    }
  }
}
