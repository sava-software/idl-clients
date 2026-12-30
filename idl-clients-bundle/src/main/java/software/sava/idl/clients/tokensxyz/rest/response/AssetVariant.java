package software.sava.idl.clients.tokensxyz.rest.response;

import software.sava.core.accounts.PublicKey;
import systems.comodal.jsoniter.FieldIndexPredicate;
import systems.comodal.jsoniter.FieldMatcher;
import systems.comodal.jsoniter.JsonIterator;

import java.util.List;
import java.util.OptionalInt;
import java.util.function.Supplier;

/// One token on one chain that represents an [Asset]. The API's `trustTier`, which mirrors `liquidityTier`, and its retired
/// `executionQuality` are not modelled.
///
/// @param key       `<chain>:<address>`, with an EVM address in lower case
/// @param issuance  `native`, `bridged`, `wrapped` or `derivative`; only native variants count toward supply and market cap
/// @param decimals  empty when tokens.xyz does not know them, which happens
/// @param rank      by liquidity among all the asset's variants, from 0; empty in a batch lookup
/// @param reference the market of the CoinGecko coin this variant is
/// @param pegHealth null unless requested and known, as is `preStocks`
public record AssetVariant(String key,
                           String chain,
                           String address,
                           String assetId,
                           String variantId,
                           String kind,
                           String issuance,
                           String symbol,
                           String name,
                           String label,
                           OptionalInt decimals,
                           String logoURI,
                           String issuer,
                           String issuerUrl,
                           String liquidityTier,
                           String stockVariantTier,
                           List<String> tags,
                           TokenAdvisory advisory,
                           OptionalInt rank,
                           String explorerUrl,
                           VariantMarket market,
                           String coingeckoId,
                           ReferenceMarket reference,
                           PegHealth pegHealth,
                           PreStocksMark preStocks) {

  public static AssetVariant parse(final JsonIterator ji) {
    return ji.parseObject(Parser.FIELDS, new Parser());
  }

  /// The mint of a Solana variant; null for a variant on another chain, whose [#address()] is not a Solana address.
  public PublicKey solanaMint() {
    return "solana".equals(chain) ? PublicKey.fromBase58Encoded(address) : null;
  }

  static final class Parser implements FieldIndexPredicate, Supplier<AssetVariant> {

    static final FieldMatcher FIELDS = FieldMatcher.of(
        "key",
        "chain",
        "address",
        "assetId",
        "variantId",
        "kind",
        "issuance",
        "symbol",
        "name",
        "label",
        "decimals",
        "logoURI",
        "issuer",
        "issuerUrl",
        "liquidityTier",
        "stockVariantTier",
        "tags",
        "advisory",
        "rank",
        "explorerUrl",
        "market",
        "coingeckoId",
        "reference",
        "pegHealth",
        "preStocks"
    );

    private String key;
    private String chain;
    private String address;
    private String assetId;
    private String variantId;
    private String kind;
    private String issuance;
    private String symbol;
    private String name;
    private String label;
    private OptionalInt decimals = OptionalInt.empty();
    private String logoURI;
    private String issuer;
    private String issuerUrl;
    private String liquidityTier;
    private String stockVariantTier;
    private List<String> tags = List.of();
    private TokenAdvisory advisory;
    private OptionalInt rank = OptionalInt.empty();
    private String explorerUrl;
    private VariantMarket market;
    private String coingeckoId;
    private ReferenceMarket reference;
    private PegHealth pegHealth;
    private PreStocksMark preStocks;

    @Override
    public AssetVariant get() {
      return new AssetVariant(
          key,
          chain,
          address,
          assetId,
          variantId,
          kind,
          issuance,
          symbol,
          name,
          label,
          decimals,
          logoURI,
          issuer,
          issuerUrl,
          liquidityTier,
          stockVariantTier,
          tags,
          advisory,
          rank,
          explorerUrl,
          market,
          coingeckoId,
          reference,
          pegHealth,
          preStocks
      );
    }

    @Override
    public boolean test(final int fieldIndex, final JsonIterator ji) {
      switch (fieldIndex) {
        case 0 -> key = ji.readString();
        case 1 -> chain = ji.readString();
        case 2 -> address = ji.readString();
        case 3 -> assetId = ji.readString();
        case 4 -> variantId = ji.readString();
        case 5 -> kind = ji.readString();
        case 6 -> issuance = ji.readString();
        case 7 -> symbol = ji.readString();
        case 8 -> name = ji.readString();
        case 9 -> label = ji.readString();
        case 10 -> decimals = TokensXyzJson.readOptionalInt(ji);
        case 11 -> logoURI = ji.readString();
        case 12 -> issuer = ji.readString();
        case 13 -> issuerUrl = ji.readString();
        case 14 -> liquidityTier = ji.readString();
        case 15 -> stockVariantTier = ji.readString();
        case 16 -> tags = ji.readList(JsonIterator::readString);
        case 17 -> advisory = ji.readOrNull(TokenAdvisory::parse);
        case 18 -> rank = TokensXyzJson.readOptionalInt(ji);
        case 19 -> explorerUrl = ji.readString();
        case 20 -> market = ji.readOrNull(VariantMarket::parse);
        case 21 -> coingeckoId = ji.readString();
        case 22 -> reference = ji.readOrNull(ReferenceMarket::parse);
        case 23 -> pegHealth = ji.readOrNull(PegHealth::parse);
        case 24 -> preStocks = ji.readOrNull(PreStocksMark::parse);
        default -> ji.skip();
      }
      return true;
    }
  }
}
