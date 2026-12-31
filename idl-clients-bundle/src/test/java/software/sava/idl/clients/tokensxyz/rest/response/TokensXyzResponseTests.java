package software.sava.idl.clients.tokensxyz.rest.response;

import org.junit.jupiter.api.Test;
import software.sava.core.accounts.PublicKey;
import software.sava.core.accounts.SolanaAccounts;
import systems.comodal.jsoniter.JsonIterator;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.time.Instant;
import java.util.*;
import java.util.function.Function;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.*;

/// Parses answers captured from the API on 2026-12-30, cut down to the rows that differ in shape, and compares every
/// component with the value in the JSON. The same files seed [TokensXyzResponseFuzz].
final class TokensXyzResponseTests {

  /// The first key of every object a record is parsed from. A map's object can also start with `price`, whose value is
  /// then a string, or with `provider`, which `referenceKind` then does not follow.
  private static final String RECORD_START = "\\{(?=\"(?:"
      + "assetId|assets|available|chains|chainCount|code|generatedAt|id|included|intent|key|lists|markets|minLiquidityUsd"
      + "|mint|name|pool|provider(?=\":\"[^\"]*\",\"referenceKind)|query|slug|source|status|symbol|total|variant|variants|price(?=\":[^\"]))\")";

  private static String fixture(final String name) {
    try (final var in = TokensXyzResponseTests.class.getResourceAsStream("/fuzz/tokensXyzResponse/" + name + ".json")) {
      return new String(in.readAllBytes(), UTF_8);
    } catch (final IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  private static PublicKey key(final String base58) {
    return PublicKey.fromBase58Encoded(base58);
  }

  /// Parses the fixture as captured, and again with a member no record knows in front of every record's own: the API
  /// adds fields without notice, and one must not disturb those after it.
  private static <T> void assertParses(final T expected, final String fixture, final Function<JsonIterator, T> parser) {
    final var json = fixture(fixture);
    assertEquals(expected, parser.apply(JsonIterator.parse(json.getBytes(UTF_8))));
    final var extended = json.replaceAll(RECORD_START, "{\"addedLater\":{\"values\":[1,null,\"}\"]},");
    assertEquals(expected, parser.apply(JsonIterator.parse(extended.getBytes(UTF_8))));
  }

  private static <T> T parse(final Function<JsonIterator, T> parser, final String json) {
    return parser.apply(JsonIterator.parse(json));
  }

  @Test
  void anAssetsPage() {
    final var expected = new AssetPage(List.of(
        new Asset("terawulf", "TeraWulf", "WULF",
            "TeraWulf Inc. develops and operates bitcoin mining facilities powered by low-cost energy, with a focus on zero-carbon and renewable energy sources.",
            "equity", List.of("xstock-terawulf", "TeraWulf"), List.of("WULF", "WULFON"),
            "https://api.tokens.xyz/logos/xstocks/WULFx.png", "terawulf-xstock",
            List.of("solana", "ethereum", "arbitrum", "bnb"),
            new AssetStats(10.67, 316144.3369330242, 5222.080027133765, 344501.44548037584, 5351235525.35,
                Double.NaN, 5.643564356435647, 0.0, 4690.172049053, 4690.172049053,
                Map.of("price", "stock", "liquidity", "onchain", "volume24hUSD", "onchain", "volume30dUSD", "onchain", "marketCap", "stock", "priceChange24hPercent", "stock", "priceChange1hPercent", "onchain", "totalSupply", "onchain", "circulatingSupply", "onchain"),
                "all"
            ), Map.of(
            "solana", new ChainStats(10.03369035823409, -7.354517466481112, 0.0, 69860.03811059878,
                5222.080027133765, OptionalLong.of(46), 47205.83195699483, 47205.83195699483,
                4690.172049053, 4690.172049053, 3, 2,
                Map.of("bridged", 0, "wrapped", 0, "derivative", 0), 1,
                Map.of("stale", 1, "dust", 1, "priceOutlier", 0)
            )
        ),
            new AssetAggregate(new ChainStats(10.117965898043963, -7.354517466481112, 0.0, 316144.3369330242,
                5222.080027133765, OptionalLong.of(74), 47205.83195699483, 47205.83195699483,
                4690.172049053, 4690.172049053, 8, 2,
                Map.of("bridged", 3, "wrapped", 0, "derivative", 0), 3,
                Map.of("stale", 1, "dust", 3, "priceOutlier", 0)
            ), 4, 3
            ),
            new ReferenceMarket("stock", null, "WULF", null, 10.67, 5351235525.35, 29487109.885000005,
                5.643564356435647, Double.NaN, Double.NaN, Double.NaN, Double.NaN, Double.NaN, Double.NaN,
                Double.NaN, Instant.ofEpochSecond(1798135199), Instant.ofEpochMilli(1798651622457L)
            ),
            List.of(), "stock_redeemability", "executable",
            new PrimaryVariantSelection("executable_active", "stock_redeemability_override"),
            new AssetVariant("solana:WULFeyfrj1VJKD9HhRTcW8R4g5HefUA11HDEdBv2WxD", "solana",
                "WULFeyfrj1VJKD9HhRTcW8R4g5HefUA11HDEdBv2WxD", "terawulf", "terawulf:wulfeyfr",
                "tokenized_equity", "native", "WULF", "TeraWulf - Backpack Securities", "WULF",
                OptionalInt.of(6),
                "https://storage.googleapis.com/tokens-asset-logos-prd/solana/WULFeyfrj1VJKD9HhRTcW8R4g5HefUA11HDEdBv2WxD.webp",
                null, null, "tier3", "share_redeemable", List.of("category:equity", "curated:stocks"), null,
                OptionalInt.of(1),
                "https://explorer.solana.com/address/WULFeyfrj1VJKD9HhRTcW8R4g5HefUA11HDEdBv2WxD",
                new VariantMarket("birdeye", "clickhouse_trades", 9.962084985681336, 55408.93363712856,
                    0.0, 4208.724617489825, OptionalLong.of(0), OptionalLong.of(41), OptionalLong.of(0),
                    OptionalLong.of(12), 32754.727483524613, 32754.727483524613, OptionalLong.of(754),
                    3288.274015, 3288.274015, 0.0, -8.207958883562076, Instant.ofEpochMilli(1798645262495L),
                    null, Instant.ofEpochMilli(1798651623595L), new MarketQuality(true, List.of())
                ),
                "terawulf-backpack-securities", null, null, null
            ), Map.of(),
            OptionalInt.of(132), List.of(
            new AssetVariant("arbitrum:0xc0c2150cf0870e2d7abc7cde17c20a542fafbb9b", "arbitrum",
                "0xc0c2150cf0870e2d7abc7cde17c20a542fafbb9b", "terawulf",
                "arbitrum:0xc0c2150cf0870e2d7abc7cde17c20a542fafbb9b", "tokenized_equity", "bridged",
                "WULFX", "WULFX", "WULFX", OptionalInt.empty(),
                "https://api.tokens.xyz/logos/xstocks/WULFx.png", null, null, "tier3", null,
                List.of("coingecko-derived", "coin:terawulf-xstock"), null, OptionalInt.of(6),
                "https://arbiscan.io/token/0xc0c2150cf0870e2d7abc7cde17c20a542fafbb9b", null,
                "terawulf-xstock",
                new ReferenceMarket("coingecko", "terawulf-xstock", null, null, 11.049815656509788,
                    129749.0, 0.0, Double.NaN, 11742.22562588094, 8820115.304489138, Double.NaN,
                    Double.NaN, Double.NaN, Double.NaN, Double.NaN, Instant.ofEpochSecond(1797904718),
                    Instant.ofEpochMilli(1798651564886L)
                ), null, null
            )), null
        ),
        new Asset("anthropic", "Anthropic", "ANT", null, "equity",
            List.of("pre-pren1fvf", "Pren1FvFX6J3E4kXhJuCiAD5aDmGEb7qJRncwA8Lkhw"), List.of("ANT", "ANTON"),
            "https://api.tokens.xyz/logos/prestocks/anthropic.png", "Anthropic",
            List.of("solana", "ethereum", "arbitrum", "bnb"),
            new AssetStats(151.63069973014203, 30234356.2328016, 21295587.390418593, 743435694.7626499,
                536057745.356491, 2737828878.3374577, -0.6939334702546638, 1.5933572265715632,
                18159180.224859938, 3361481.9987865966,
                Map.of("price", "onchain", "liquidity", "onchain", "volume24hUSD", "onchain", "volume30dUSD", "onchain", "marketCap", "onchain", "fdv", "onchain", "priceChange24hPercent", "onchain", "priceChange1hPercent", "onchain", "totalSupply", "onchain", "circulatingSupply", "onchain"),
                "all"
            ), Map.of(),
            new AssetAggregate(new ChainStats(151.63069973014203, -0.6939334702546638, 1.5933572265715632,
                30234356.2328016, 21295587.390418593, OptionalLong.of(119555), 536057745.356491,
                2737828878.3374577, 3361481.9987865966, 18159180.224859938, 9, 6,
                Map.of("bridged", 0, "wrapped", 0, "derivative", 0), 3,
                Map.of("stale", 0, "dust", 1, "priceOutlier", 2)
            ), 4, 0
            ),
            new ReferenceMarket("prestocks", null, "ANTHROPIC",
                "solana:Pren1FvFX6J3E4kXhJuCiAD5aDmGEb7qJRncwA8Lkhw", 99.83755996630194, 1804293252402.5793,
                Double.NaN, Double.NaN, Double.NaN, Double.NaN, Double.NaN, 95.14, 1719397590361.0,
                1804293252402.5793, 4.9375236139393985, Instant.ofEpochMilli(1798651740718L),
                Instant.ofEpochMilli(1798651740718L)
            ), List.of(), "stock_redeemability",
            "executable", new PrimaryVariantSelection("executable_active", "liquidity"), null, Map.of(),
            OptionalInt.of(7), List.of(), null
        ),
        new Asset("rwa-9drppwyu", "Delta Wellington Ultra Short Treasury On-Chain Fund", "ULTRA", null,
            "rwa", List.of("rwa-9drppwyu", "9DRPPWYud8i6CaSsDsFESs1xyVr8dBCMtjPZji2xiZEa"),
            List.of("ULTRA"), null, null, List.of("solana"), null, Map.of(),
            new AssetAggregate(new ChainStats(Double.NaN, Double.NaN, Double.NaN, Double.NaN, Double.NaN,
                OptionalLong.empty(), Double.NaN, Double.NaN, Double.NaN, Double.NaN, 1, 0,
                Map.of("bridged", 0, "wrapped", 0, "derivative", 0), 1,
                Map.of("stale", 1, "dust", 1, "priceOutlier", 0)
            ), 1, 0
            ), null,
            List.of(), "liquidity", "executable", null, null, Map.of(), OptionalInt.of(281), List.of(
            new AssetVariant("solana:9DRPPWYud8i6CaSsDsFESs1xyVr8dBCMtjPZji2xiZEa", "solana",
                "9DRPPWYud8i6CaSsDsFESs1xyVr8dBCMtjPZji2xiZEa", "rwa-9drppwyu",
                "rwa-9drppwyu:9DRPPWYud8i6CaSsDsFESs1xyVr8dBCMtjPZji2xiZEa", "wrapped", "wrapped",
                "ULTRA", "Delta Wellington Ultra Short Treasury Fund", null, OptionalInt.of(9),
                "https://storage.googleapis.com/tokens-asset-logos-prd/solana/9DRPPWYud8i6CaSsDsFESs1xyVr8dBCMtjPZji2xiZEa.webp",
                null, null, "tier3", null, List.of("curated:rwas"), null, OptionalInt.of(0),
                "https://explorer.solana.com/address/9DRPPWYud8i6CaSsDsFESs1xyVr8dBCMtjPZji2xiZEa",
                new VariantMarket("birdeye", "rwa_xyz", 1.049529, Double.NaN, 0.0, 0.0,
                    OptionalLong.of(0), OptionalLong.of(0), OptionalLong.of(0), OptionalLong.of(0),
                    31303559.574736603, Double.NaN, OptionalLong.of(1), 29826293.103608005,
                    29826293.103608005, Double.NaN, Double.NaN, null, null,
                    Instant.ofEpochMilli(1782808012697L),
                    new MarketQuality(false, List.of("stale", "dust"))
                ), null,
                null, null, null
            )), null
        )
    ), 518, "all", "liquidity", "executable"
    );
    assertParses(expected, "assets", AssetPage::parse);
  }

  @Test
  void oneAsset() {
    final var expected = new Asset("usd", "US Dollar", "USD", null, "stablecoin", List.of("usd", "USD"), List.of("USD", "USDC"),
        "https://api.tokens.xyz/logos/currencies/usd.png", null,
        List.of("solana", "ethereum", "base", "arbitrum", "polygon", "bnb"),
        new AssetStats(0.9998241487865226, 7474512888.165112, 3480877223.7673826, 116095715117.96089,
            161598659429.54346, 165392934107.06073, 0.0006495839486744307, -0.0012800173063526794,
            165467480286.8355, 161670577540.97745,
            Map.of("price", "onchain", "liquidity", "onchain", "volume24hUSD", "onchain", "volume30dUSD", "onchain", "marketCap", "onchain", "fdv", "onchain", "priceChange24hPercent", "onchain", "priceChange1hPercent", "onchain", "totalSupply", "onchain", "circulatingSupply", "onchain"),
            "all"
        ), Map.of(
        "solana", new ChainStats(0.9997474655772457, 0.0014364224260991628, -0.0012725071464416828,
            4396026919.681082, 1141748389.8204021, OptionalLong.of(6768469), 10526553225.931534,
            14320827903.448826, 10531548804.861322, 14328451550.719376, 30, 18,
            Map.of("bridged", 0, "wrapped", 0, "derivative", 3), 9,
            Map.of("stale", 4, "dust", 9, "priceOutlier", 0)
        )
    ),
        new AssetAggregate(new ChainStats(0.9998241487865226, 0.0006495839486744307, -0.0012800173063526794,
            7474512888.165112, 3480877223.7673826, OptionalLong.of(9062999), 161598659429.54346,
            165392934107.06073, 161670577540.97745, 165467480286.8355, 60, 42,
            Map.of("bridged", 0, "wrapped", 0, "derivative", 3), 15,
            Map.of("stale", 5, "dust", 15, "priceOutlier", 0)
        ), 6, 3
        ), null, List.of(
        new TokenAdvisory("caution",
            "tokens.xyz peg monitor rates hyUSD Critical: trading 5.00% below its $1 peg on Solana DEXs as of 2026-12-30 15:37 UTC (Birdeye price, liquidity $473k). This is not a confirmation of lost backing. Verify redemptions and liquidity before trading.",
            null, Instant.ofEpochMilli(1798510322251L), "peg_guard",
            "solana:5YMkXAYccHSGnHn9nob9xEvv6Pvka9DZWH7nTbotTu9E", "solana",
            "5YMkXAYccHSGnHn9nob9xEvv6Pvka9DZWH7nTbotTu9E", "usd:hyusd"
        )), "liquidity", "executable",
        new PrimaryVariantSelection("executable_active", "liquidity"),
        new AssetVariant("solana:EPjFWdd5AufqSSqeM2qN1xzybapC8G4wEGGkZwyTDt1v", "solana",
            "EPjFWdd5AufqSSqeM2qN1xzybapC8G4wEGGkZwyTDt1v", "usd", "usd:usdc", "native", "native", "USDC",
            "USD Coin", null, OptionalInt.of(6),
            "https://storage.googleapis.com/tokens-asset-logos-prd/solana/EPjFWdd5AufqSSqeM2qN1xzybapC8G4wEGGkZwyTDt1v.webp",
            null, null, "tier1", null, List.of("curated:currencies"), null, OptionalInt.of(0),
            "https://explorer.solana.com/address/EPjFWdd5AufqSSqeM2qN1xzybapC8G4wEGGkZwyTDt1v",
            new VariantMarket("birdeye", "birdeye", 0.99977, 4163632370.859718, 48737799.16266857,
                925488266.3235407, OptionalLong.of(302601), OptionalLong.of(5813497), OptionalLong.of(13000),
                OptionalLong.of(147693), 6297362676.953199, 8070479627.249513, OptionalLong.of(10430604),
                8072336264.590368, 6298811403.576021, -0.0013722968003514649, 0.00175965629358792,
                Instant.ofEpochMilli(1798649394000L), null, Instant.ofEpochMilli(1798649402985L),
                new MarketQuality(true, List.of())
            ), "usd-coin",
            new ReferenceMarket("coingecko", "usd-coin", null, null, 0.9996236176626094, 69149056900.0,
                11371830237.0, -0.00567, 69175093183.28035, 69175112128.93073, Double.NaN, Double.NaN,
                Double.NaN, Double.NaN, Double.NaN, Instant.ofEpochSecond(1798651249),
                Instant.ofEpochMilli(1798651264869L)
            ),
            new PegHealth("webacy", "fixed", "ok", -0.015585424999986497,
                Instant.ofEpochMilli(1798647426113L), false
            ), null
        ), Map.of(
        "base", new AssetVariant("base:0x833589fcd6edb6e08f4c7c32d4f71b54bda02913", "base",
            "0x833589fcd6edb6e08f4c7c32d4f71b54bda02913", "usd",
            "base:0x833589fcd6edb6e08f4c7c32d4f71b54bda02913", "stablecoin", "native", "USDC", "USDC",
            "USDC", OptionalInt.of(6),
            "https://coin-images.coingecko.com/coins/images/6319/large/USDC.png?1769615602", null, null,
            "tier1", null, List.of("coingecko-derived", "coin:usd-coin"), null, OptionalInt.of(3),
            "https://basescan.org/token/0x833589fcd6edb6e08f4c7c32d4f71b54bda02913",
            new VariantMarket("birdeye", "birdeye", 1.0, 257314510.36247173, 26019720.974736,
                606558484.510201, OptionalLong.of(75341), OptionalLong.of(1909329), OptionalLong.of(4660),
                OptionalLong.of(28081), 4270826059.575946, 4270826059.575946, OptionalLong.of(13366276),
                4270826059.575946, 4270826059.575946, 0.0, 0.0, Instant.ofEpochMilli(1798649558000L), null,
                Instant.ofEpochMilli(1798649520663L), new MarketQuality(true, List.of())
            ),
            "usd-coin",
            new ReferenceMarket("coingecko", "usd-coin", null, null, 0.9996236176626094, 69149056900.0,
                11371830237.0, -0.00567, 69175093183.28035, 69175112128.93073, Double.NaN, Double.NaN,
                Double.NaN, Double.NaN, Double.NaN, Instant.ofEpochSecond(1798651249),
                Instant.ofEpochMilli(1798651264869L)
            ), null, null
        )
    ), OptionalInt.empty(), List.of(
        new AssetVariant("solana:5YMkXAYccHSGnHn9nob9xEvv6Pvka9DZWH7nTbotTu9E", "solana",
            "5YMkXAYccHSGnHn9nob9xEvv6Pvka9DZWH7nTbotTu9E", "usd", "usd:hyusd", "native", "native", "hyUSD",
            "Hylo USD", null, OptionalInt.of(6),
            "https://storage.googleapis.com/tokens-asset-logos-prd/solana/5YMkXAYccHSGnHn9nob9xEvv6Pvka9DZWH7nTbotTu9E.webp",
            null, null, "tier3", null, List.of("curated:currencies"), new TokenAdvisory("caution",
            "tokens.xyz peg monitor rates hyUSD Critical: trading 5.00% below its $1 peg on Solana DEXs as of 2026-12-30 15:37 UTC (Birdeye price, liquidity $473k). This is not a confirmation of lost backing. Verify redemptions and liquidity before trading.",
            null, Instant.ofEpochMilli(1798510322251L), "peg_guard", null, null, null, null
        ),
            OptionalInt.of(29),
            "https://explorer.solana.com/address/5YMkXAYccHSGnHn9nob9xEvv6Pvka9DZWH7nTbotTu9E",
            new VariantMarket("birdeye", "birdeye", 0.942023229613431, 467016.7049985519,
                1867.02901321446, 197219.30585798708, OptionalLong.of(248), OptionalLong.of(5942),
                OptionalLong.of(26), OptionalLong.of(251), 7382309.853651248, 7382309.853651248,
                OptionalLong.of(4173), 7836653.727404, 7836653.727404, -0.5601037194956865,
                -2.398629111845972, Instant.ofEpochMilli(1798650495000L), null,
                Instant.ofEpochMilli(1798650602886L), new MarketQuality(true, List.of())
            ),
            "hylo-usd",
            new ReferenceMarket("coingecko", "hylo-usd", null, null, 0.9420636167682586, 7382626.0,
                170507.0, -2.33315, 7836653.727404, 7836653.727404, Double.NaN, Double.NaN, Double.NaN,
                Double.NaN, Double.NaN, Instant.ofEpochSecond(1798651249),
                Instant.ofEpochMilli(1798651264869L)
            ),
            new PegHealth("tokens", "fixed", "critical", -5.8354060817840665,
                Instant.ofEpochMilli(1798651622208L), false
            ), null
        )), "assetId"
    );
    assertParses(expected, "asset", Asset::parse);
  }

  @Test
  void anAssetsVariants() {
    final var expected = new AssetVariantPage("solana", List.of(
        new AssetVariant("solana:Pren1FvFX6J3E4kXhJuCiAD5aDmGEb7qJRncwA8Lkhw", "solana",
            "Pren1FvFX6J3E4kXhJuCiAD5aDmGEb7qJRncwA8Lkhw", "anthropic", "anthropic:prestocks",
            "tokenized_equity", "native", "ANTHROPIC", "Anthropic PreStocks", "PreStocks",
            OptionalInt.of(9),
            "https://storage.googleapis.com/tokens-asset-logos-prd/solana/Pren1FvFX6J3E4kXhJuCiAD5aDmGEb7qJRncwA8Lkhw.webp",
            "PreStocks", "https://prestocks.com/", "tier3", "not_redeemable", List.of("PreStocks"), null,
            OptionalInt.of(4),
            "https://explorer.solana.com/address/Pren1FvFX6J3E4kXhJuCiAD5aDmGEb7qJRncwA8Lkhw",
            new VariantMarket("birdeye", "birdeye", 99.83755996630194, 755823.6097640662, 5321.8918026592,
                103281.71840863768, OptionalLong.of(148), OptionalLong.of(3453), OptionalLong.of(54),
                OptionalLong.of(784), 4878033.752775805, 4885927.104269091, OptionalLong.of(120454),
                48938.76719261, 48859.70524943, 1.3802731374106447, 9.170441609231354,
                Instant.ofEpochMilli(1798646870000L), null, Instant.ofEpochMilli(1798647059525L),
                new MarketQuality(false, List.of("price_outlier"))
            ),
            "anthropic-prestocks-2",
            new ReferenceMarket("coingecko", "anthropic-prestocks-2", null, null, 98.95870297220469,
                4843010.0, 57357.0, 4.45589, 48939.710454739994, 48939.710454739994, Double.NaN, Double.NaN,
                Double.NaN, Double.NaN, Double.NaN, Instant.ofEpochSecond(1798651853),
                Instant.ofEpochMilli(1798651864868L)
            ), null,
            new PreStocksMark("ANTHROPIC", 95.22, 1720843373494.0, 1804293252403.0725, 4.84935934289219,
                Instant.ofEpochMilli(1798652341263L)
            )
        ),
        new AssetVariant("solana:HEALfPnLU31roNrnhB8bHWQVszMMAKro4KJRrnkQyVpZ", "solana",
            "HEALfPnLU31roNrnhB8bHWQVszMMAKro4KJRrnkQyVpZ", "solana", "solana:yield-healfpnl", "yield",
            "derivative", "healthSOL", "healthSOL", "healthSOL", OptionalInt.of(9),
            "https://storage.googleapis.com/tokens-asset-logos-prd/solana/HEALfPnLU31roNrnhB8bHWQVszMMAKro4KJRrnkQyVpZ.webp",
            null, null, "tier3", null, List.of("curated:lsts", "source:sanctum"), null, OptionalInt.of(148),
            "https://explorer.solana.com/address/HEALfPnLU31roNrnhB8bHWQVszMMAKro4KJRrnkQyVpZ",
            new VariantMarket("birdeye", "birdeye", 59.50160807307785, 944.540720548431, 0.0, 0.0,
                OptionalLong.of(0), OptionalLong.of(0), OptionalLong.of(0), OptionalLong.of(0),
                905.8328936726675, 905.8328936726675, OptionalLong.of(42), 15.223670805, 15.223670805,
                -0.7569371838142208, -0.16497389004217494, Instant.ofEpochMilli(1796424639000L), null,
                Instant.ofEpochMilli(1798649402860L), new MarketQuality(false, List.of("dust"))
            ),
            null, null, null, null
        )
    ), 1464, "liquidity"
    );
    assertParses(expected, "asset-variants", AssetVariantPage::parse);
  }

  @Test
  void aVariantAndItsAsset() {
    final var expected = new VariantLookup(new AssetVariant("base:0x833589fcd6edb6e08f4c7c32d4f71b54bda02913", "base",
        "0x833589fcd6edb6e08f4c7c32d4f71b54bda02913", "usd",
        "base:0x833589fcd6edb6e08f4c7c32d4f71b54bda02913", "stablecoin", "native", "USDC", "USDC", "USDC",
        OptionalInt.of(6), "https://coin-images.coingecko.com/coins/images/6319/large/USDC.png?1769615602",
        null, null, "tier1", null, List.of("coingecko-derived", "coin:usd-coin"), null, OptionalInt.of(3),
        "https://basescan.org/token/0x833589fcd6edb6e08f4c7c32d4f71b54bda02913",
        new VariantMarket("birdeye", "birdeye", 1.0, 257314510.36247173, 26019720.974736,
            606558484.510201, OptionalLong.of(75341), OptionalLong.of(1909329), OptionalLong.of(4660),
            OptionalLong.of(28081), 4270826059.575946, 4270826059.575946, OptionalLong.of(13366276),
            4270826059.575946, 4270826059.575946, 0.0, 0.0, Instant.ofEpochMilli(1798649558000L), null,
            Instant.ofEpochMilli(1798649520663L), new MarketQuality(true, List.of())
        ),
        "usd-coin",
        new ReferenceMarket("coingecko", "usd-coin", null, null, 0.9996236176626094, 69149056900.0,
            11371830237.0, -0.00567, 69175093183.28035, 69175112128.93073, Double.NaN, Double.NaN,
            Double.NaN, Double.NaN, Double.NaN, Instant.ofEpochSecond(1798651249),
            Instant.ofEpochMilli(1798651264869L)
        ), null, null
    ),
        new AssetSummary("usd", "US Dollar", "USD", "stablecoin",
            "https://api.tokens.xyz/logos/currencies/usd.png",
            List.of("solana", "ethereum", "base", "arbitrum", "polygon", "bnb")
        )
    );
    assertParses(expected, "variant", VariantLookup::parse);
  }

  @Test
  void aVariantBatchWithAMissingKey() {
    final var expected = new VariantBatch(List.of(
        new AssetVariant("solana:EPjFWdd5AufqSSqeM2qN1xzybapC8G4wEGGkZwyTDt1v", "solana",
            "EPjFWdd5AufqSSqeM2qN1xzybapC8G4wEGGkZwyTDt1v", "usd", "usd:usdc", "native", "native", "USDC",
            "USD Coin", null, OptionalInt.of(6),
            "https://storage.googleapis.com/tokens-asset-logos-prd/solana/EPjFWdd5AufqSSqeM2qN1xzybapC8G4wEGGkZwyTDt1v.webp",
            null, null, "tier1", null, List.of("curated:currencies"), null, OptionalInt.empty(),
            "https://explorer.solana.com/address/EPjFWdd5AufqSSqeM2qN1xzybapC8G4wEGGkZwyTDt1v",
            new VariantMarket("birdeye", "birdeye", 0.99977, 4163632370.859718, 48737799.16266857,
                925488266.3235407, OptionalLong.of(302601), OptionalLong.of(5813497),
                OptionalLong.of(13000), OptionalLong.of(147693), 6297362676.953199, 8070479627.249513,
                OptionalLong.of(10430604), 8072336264.590368, 6298811403.576021, -0.0013722968003514649,
                0.00175965629358792, Instant.ofEpochMilli(1798649394000L), null,
                Instant.ofEpochMilli(1798649402985L), new MarketQuality(true, List.of())
            ),
            "usd-coin", null, null, null
        ),
        new AssetVariant("ethereum:0xc02aaa39b223fe8d0a0e5c4f27ead9083c756cc2", "ethereum",
            "0xc02aaa39b223fe8d0a0e5c4f27ead9083c756cc2", "ethereum",
            "ethereum:0xc02aaa39b223fe8d0a0e5c4f27ead9083c756cc2", "wrapped", "wrapped", "WETH", "WETH",
            "WETH", OptionalInt.of(18),
            "https://coin-images.coingecko.com/coins/images/2518/large/weth.png?1696503332", null, null,
            "tier1", null, List.of("native-coin"), null, OptionalInt.empty(),
            "https://etherscan.io/token/0xc02aaa39b223fe8d0a0e5c4f27ead9083c756cc2",
            new VariantMarket("birdeye", "birdeye", 1571.8857426682566, 778178240.9599754,
                10892389.933373272, 462099441.32814676, OptionalLong.of(6526), OptionalLong.of(183988),
                OptionalLong.of(1937), OptionalLong.of(19520), 3508069925.0028834, 3508069925.0028834,
                OptionalLong.of(3709645), 2231758.8548439774, 2231758.8548439774, -0.4641673850147231,
                1.827639312069523, Instant.ofEpochMilli(1798649543000L), null,
                Instant.ofEpochMilli(1798649520663L), new MarketQuality(true, List.of())
            ),
            "ethereum", null, null, null
        )
    ), List.of(
        new MissingVariant("base:0x000000000000000000000000000000000000dead", "base",
            "0x000000000000000000000000000000000000dead"
        )), 2
    );
    assertParses(expected, "variants", VariantBatch::parse);
  }

  @Test
  void aSearchWithASuppressedToken() {
    final var expected = new TokenSearch(new SearchContext("bonk", new SearchInterpretation("ticker", "BONK", false),
        new SearchPolicy("default", new PolicyGates(1000.0, false, true, OptionalInt.empty(), OptionalInt.empty(), false, false), List.of()),
        "v2-policy-2026-10-26.1", "v2-scoring-2026-10-26.1",
        Map.of("provider", "ok", "db", "ok", "registry", "ok", "cache", "miss"), 208
    ), List.of(
        new JudgedToken(key("BonK1YhkXEGLZzwtcvRTip3gAL9nCeQD7ppZBLXhtTs"),
            new TokenClaims("bonkSOL", "bonkSOL", List.of(
                new Attestation("curated_list", "curated list: lsts"),
                new Attestation("deep_liquidity", "liquidity ≥ $1M"),
                new Attestation("established_age", "minted ≥ 90 days ago")
            )
            ),
            new TokenMarket(72.34738883618765, 4337844.220086636, 104.10785655801172, 4334609.414017352,
                -0.21408557641935935, OptionalLong.of(6571), OptionalInt.of(9),
                "https://storage.googleapis.com/tokens-asset-logos-prd/solana/BonK1YhkXEGLZzwtcvRTip3gAL9nCeQD7ppZBLXhtTs.webp",
                Instant.ofEpochMilli(1798649402860L)
            ), new TokenScore(59.0,
            Map.of("matchQuality", 55.0, "claimCredibility", 65.0, "liquidity", 93.0, "activity", 5.0, "risk", 69.0, "freshness", 97.0)
        ),
            List.of("symbol_prefix_match", "curated_list_member", "deep_liquidity", "established_token"),
            List.of("stale_data", "concentrated_holders", "unverified", "low_lp_locked"),
            List.of("curated:lsts", "grade:C"), false,
            Map.of("market", "snapshot", "holders", "snapshot", "security", "snapshot"), Double.NaN,
            List.of()
        ),
        new JudgedToken(key("Ck6owqGHxf9qHp7rLPwxjv4WV8Bm5eEQpCwKEof58777"),
            new TokenClaims("DOG", "DOG", List.of(
                new Attestation("deep_liquidity", "liquidity ≥ $1M"))
            ),
            new TokenMarket(Double.NaN, 1494833.596913696, 0.0, Double.NaN, Double.NaN,
                OptionalLong.empty(), OptionalInt.of(9),
                "https://ipfs.io/ipfs/bafkreifroj233biff3qcomy2w2oosq5cvjod5ktmqyig7yjlyxfwigon64", null
            ),
            new TokenScore(59.0,
                Map.of("matchQuality", 100.0, "claimCredibility", 15.0, "liquidity", 83.0, "activity", 0.0, "risk", 34.0, "freshness", 30.0)
            ),
            List.of("exact_symbol_match", "deep_liquidity"), List.of("unverified", "weak_market_score"),
            List.of("grade:C"), false, Map.of("market", "provider", "holders", "none", "security", "none"),
            Double.NaN, List.of()
        )
    ), List.of(
        new SuppressedToken(key("2vZej71AwRJEuqvCzS8Ancve4LVQXyWQXeHWPqmZLLBQ"), "BONK", "Bonkcoin",
            34346.8675751059, List.of("gate_impersonation"),
            List.of("possible_impersonation", "unverified", "weak_market_score")
        ))
    );
    assertParses(expected, "search", TokenSearch::parse);
  }

  @Test
  void aListTokenSearchNamesItsPolicyOnly() {
    final var expected = new TokenSearch(new SearchContext("bonk", new SearchInterpretation("ticker", "BONK", false),
        new SearchPolicy("strict", null, List.of()), "v2-policy-2026-10-26.1", "v2-scoring-2026-10-26.1",
        Map.of("provider", "ok", "db", "ok", "registry", "ok", "cache", "hit"), 23
    ), List.of(
        new JudgedToken(key("DezXAZ8z7PnrnRJjz3wXBoRgixCa6xjnB7YaB1pPB263"),
            new TokenClaims("Bonk", "Bonk", List.of(
                new Attestation("market_dominance",
                    "liquidity $4,028,230, 117x the next 'BONK' claimant"
                ),
                new Attestation("deep_liquidity", "liquidity ≥ $1M"),
                new Attestation("sustained_activity", "24h volume ≥ $250K")
            )
            ),
            new TokenMarket(1.918270272468744e-6, 4028230.117300888, 640126.0766545387, 168759801.1349922,
                0.6852240426512618, OptionalLong.empty(), OptionalInt.of(5),
                "https://arweave.net/hQiPZOsRZXGXBJd_82PhVdlM_hACsT_q6wqwf5cSY7I",
                Instant.ofEpochMilli(1798651837099L)
            ), new TokenScore(75.0,
            Map.of("matchQuality", 100.0, "claimCredibility", 45.0, "liquidity", 92.0, "activity", 67.0, "risk", 61.0, "freshness", 100.0)
        ),
            List.of("exact_symbol_match", "market_leader", "deep_liquidity", "high_activity"),
            List.of("unverified"), List.of("grade:C"), false,
            Map.of("market", "provider", "holders", "none", "security", "none"), Double.NaN,
            List.of("jupiter-verified")
        )), List.of(
        new SuppressedToken(key("2vZej71AwRJEuqvCzS8Ancve4LVQXyWQXeHWPqmZLLBQ"), "BONK", "Bonkcoin",
            34346.8675751059, List.of("gate_impersonation"),
            List.of("possible_impersonation", "unverified", "weak_market_score")
        ))
    );
    assertParses(expected, "list-search", TokenSearch::parse);
  }

  @Test
  void aResolvedQuery() {
    final var expected = new TokenResolution(new SearchContext("USDC", new SearchInterpretation("ticker", "USDC", false),
        new SearchPolicy("default", new PolicyGates(1000.0, false, true, OptionalInt.empty(), OptionalInt.empty(), false, false), List.of()),
        "v2-policy-2026-10-26.1", "v2-scoring-2026-10-26.1",
        Map.of("provider", "ok", "db", "ok", "registry", "ok", "cache", "hit"), 77
    ), "resolved",
        new JudgedToken(key("EPjFWdd5AufqSSqeM2qN1xzybapC8G4wEGGkZwyTDt1v"),
            new TokenClaims("USDC", "USD Coin", List.of(
                new Attestation("curated_list", "curated list: currencies"),
                new Attestation("registry_variant", "registry asset: usd")
            )
            ),
            new TokenMarket(0.99977, 4163632370.859718, 925488266.3235407, 6297362676.953199,
                0.00175965629358792, OptionalLong.of(10430604), OptionalInt.of(6),
                "https://storage.googleapis.com/tokens-asset-logos-prd/solana/EPjFWdd5AufqSSqeM2qN1xzybapC8G4wEGGkZwyTDt1v.webp",
                Instant.ofEpochMilli(1798649402985L)
            ), new TokenScore(100.0,
            Map.of("matchQuality", 100.0, "claimCredibility", 100.0, "liquidity", 100.0, "activity", 100.0, "risk", 100.0, "freshness", 97.0)
        ),
            List.of("exact_symbol_match", "curated_list_member", "registry_variant", "deep_liquidity", "high_activity", "established_token", "active_wallets"),
            List.of("stale_data"), List.of("curated:currencies", "tier3", "grade:A", "band:stablecoin"), true,
            Map.of("market", "snapshot", "holders", "snapshot", "security", "snapshot"), 1.0, List.of()
        ),
        List.of()
    );
    assertParses(expected, "resolve-resolved", TokenResolution::parse);
  }

  @Test
  void anAmbiguousQuery() {
    final var expected = new TokenResolution(new SearchContext("dog", new SearchInterpretation("ticker", "DOG", false),
        new SearchPolicy("default", new PolicyGates(1000.0, false, true, OptionalInt.empty(), OptionalInt.empty(), false, false), List.of()),
        "v2-policy-2026-10-26.1", "v2-scoring-2026-10-26.1",
        Map.of("provider", "ok", "db", "ok", "registry", "ok", "cache", "miss"), 246
    ), "ambiguous", null,
        List.of(
            new JudgedToken(key("DoGEV7LASBkQbibMc5k5vKnTZoMg423GpJ5QtJEGfm7R"),
                new TokenClaims("DOGE", "Dogecoin", List.of(
                    new Attestation("deep_liquidity", "liquidity ≥ $1M"),
                    new Attestation("sustained_activity", "24h volume ≥ $250K"),
                    new Attestation("broad_holder_base", "holders ≥ 10K")
                )
                ),
                new TokenMarket(0.04626996845794074, 3440149.2255673856, 274842.83755697426,
                    962307.2712004617, 0.7306198688878219, OptionalLong.of(53408), OptionalInt.of(8),
                    "https://storage.googleapis.com/tokens-asset-logos-prd/solana/DoGEV7LASBkQbibMc5k5vKnTZoMg423GpJ5QtJEGfm7R.webp",
                    Instant.ofEpochMilli(1798647121389L)
                ), new TokenScore(58.0,
                Map.of("matchQuality", 55.0, "claimCredibility", 30.0, "liquidity", 91.0, "activity", 56.0, "risk", 85.0, "freshness", 94.0)
            ),
                List.of("symbol_prefix_match", "deep_liquidity", "high_activity"),
                List.of("stale_data", "unverified"), List.of("grade:A"), false,
                Map.of("market", "snapshot", "holders", "none", "security", "none"), Double.NaN, List.of()
            ))
    );
    assertParses(expected, "resolve-ambiguous", TokenResolution::parse);
  }

  @Test
  void theListCatalog() {
    final var expected = new TokenListPage(List.of(
        new TokenList("majors", "Crypto", "Major crypto assets on Solana.", true,
            new TokenListOwner("Solana Foundation", null, null), 47, Instant.ofEpochMilli(1791929941104L),
            null, false
        ),
        new TokenList("x-stocks", "X Stocks", null, false,
            new TokenListOwner(null, "own_46e6c0415c8bcc5fe07a", null), 77,
            Instant.ofEpochMilli(1793760112135L), null, false
        )
    ), 18
    );
    assertParses(expected, "lists", TokenListPage::parse);
  }

  @Test
  void aCommunityList() {
    final var expected = new TokenListDetail(new TokenList("jupiter-verified", "jupiter-verified", null, false,
        new TokenListOwner(null, "own_2f606fac7dfa23fc413a", null), 3706,
        Instant.ofEpochMilli(1796243082702L), null, false
    ), List.of(
        new ListToken(key("So11111111111111111111111111111111111111112"), "SOL", "Wrapped SOL",
            OptionalInt.of(9),
            "https://storage.googleapis.com/tokens-asset-logos-prd/solana/So11111111111111111111111111111111111111112.webp",
            true, 0, null, null, Instant.ofEpochMilli(1790638559822L), List.of()
        ),
        new ListToken(key("EyWrMXBb5DXppWs5uNa6repSEDoDSachbjeixU9KREVS"), null, null,
            OptionalInt.empty(), null, false, 1762, null, null, Instant.ofEpochMilli(1790638600379L),
            List.of()
        )
    )
    );
    assertParses(expected, "list", TokenListDetail::parse);
  }

  @Test
  void mergedLists() {
    final var expected = new TokenListUnion(List.of(
        new TokenList("majors", "Crypto", "Major crypto assets on Solana.", true,
            new TokenListOwner("Solana Foundation", null, null), 47, null, null, false
        ),
        new TokenList("jupiter-verified", "jupiter-verified", null, false,
            new TokenListOwner(null, "own_2f606fac7dfa23fc413a", null), 3706,
            Instant.ofEpochMilli(1796243082702L), null, false
        )
    ), List.of("nope-nope-nope"), 3712, List.of(
        new ListToken(key("So11111111111111111111111111111111111111112"), "SOL", "Wrapped SOL",
            OptionalInt.of(9),
            "https://storage.googleapis.com/tokens-asset-logos-prd/solana/So11111111111111111111111111111111111111112.webp",
            true, 0, null, null, null, List.of("majors", "jupiter-verified")
        ),
        new ListToken(key("5YMkXAYccHSGnHn9nob9xEvv6Pvka9DZWH7nTbotTu9E"), "hyUSD", "Hylo USD",
            OptionalInt.of(6),
            "https://storage.googleapis.com/tokens-asset-logos-prd/solana/5YMkXAYccHSGnHn9nob9xEvv6Pvka9DZWH7nTbotTu9E.webp",
            true, 98, new TokenAdvisory("caution",
            "tokens.xyz peg monitor rates hyUSD Critical: trading 5.00% below its $1 peg on Solana DEXs as of 2026-12-30 15:37 UTC (Birdeye price, liquidity $473k). This is not a confirmation of lost backing. Verify redemptions and liquidity before trading.",
            null, Instant.ofEpochMilli(1798510322251L), "peg_guard", null, null, null, null
        ), null,
            null, List.of("jupiter-verified")
        )
    )
    );
    assertParses(expected, "merged-lists", TokenListUnion::parse);
  }

  @Test
  void aRegistryPage() {
    final var expected = new RegistryPage(Instant.parse("2026-12-30T05:23:08.172Z"), Instant.ofEpochMilli(1798651383278L), 3353,
        List.of(
            new RegistryToken(key("EPjFWdd5AufqSSqeM2qN1xzybapC8G4wEGGkZwyTDt1v"), "USDC", "US Dollar",
                "https://storage.googleapis.com/tokens-asset-logos-prd/solana/EPjFWdd5AufqSSqeM2qN1xzybapC8G4wEGGkZwyTDt1v.webp",
                true, "usd", "Stablecoins", "Fiat-Backed", "USD Stablecoins", "stablecoins", 6030012815.79368,
                "Stablecoins", 6175771268.230553, 69203200324.78989, 0
            ),
            new RegistryToken(key("J4cTuCH6frt4AnEmKfMS2k8hsUf7K94PV62sjUJno8Cz"), "JLTXX", null, null, false,
                null, "RWA", "Fixed Income", "US Treasuries", "rates", 389295810.81, "US Treasury Debt",
                389295810.80999994, Double.NaN, 8
            )
        )
    );
    assertParses(expected, "registry", RegistryPage::parse);
  }

  @Test
  void aRegistryEntry() {
    final var expected = new RegistryEntry(new RegistryToken(key("59obFNBzyTBGowrkif5uK7ojS58vsuWz3ZCvg6tfZAGw"), "PST", "PayFi Strategy Token",
        "https://storage.googleapis.com/tokens-asset-logos-prd/solana/59obFNBzyTBGowrkif5uK7ojS58vsuWz3ZCvg6tfZAGw.webp",
        false, null, "RWA", "Fixed Income", "Asset Backed Securities", "private_funds", 441360404.0380814,
        "Asset-Backed Credit", 441401039.3095947, 441070759.1676431, 6
    ),
        Instant.parse("2026-12-30T05:23:08.172Z"), Instant.ofEpochMilli(1798651383278L),
        new RegistryProvider("PayFi Strategy Token", "https://meta.huma.finance/pst.svg",
            Instant.ofEpochMilli(1798363384981L)
        )
    );
    assertParses(expected, "registry-entry", RegistryEntry::parse);
  }

  @Test
  void theChains() {
    final var expected = List.of(
        new TokenChain("solana", "solana:5eykt4UsFv8P8NJdTREpY1vzqKqZKvdp", "svm", OptionalLong.empty(),
            "Solana", new ChainExplorer("Solana Explorer", "https://explorer.solana.com/address/{address}"),
            new ChainCapabilities(true, true, true, true, true, true, true), OptionalInt.of(2373),
            OptionalInt.of(633)
        ),
        new TokenChain("ethereum", "eip155:1", "evm", OptionalLong.of(1), "Ethereum",
            new ChainExplorer("Etherscan", "https://etherscan.io/token/{address}"),
            new ChainCapabilities(true, false, false, false, false, false, false), OptionalInt.of(652),
            OptionalInt.of(520)
        )
    );
    assertParses(expected, "chains", ji -> ji.skipUntil("chains").readList(TokenChain::parse));
  }

  private static final Set<Class<? extends Record>> ANSWERS = Set.of(
      TokenChain.class, AssetPage.class, AssetVariantPage.class, VariantLookup.class, VariantBatch.class,
      TokenSearch.class, TokenResolution.class, TokenListPage.class, TokenListDetail.class, TokenListUnion.class,
      SlugAvailability.class, RegistryPage.class, RegistryEntry.class
  );

  /// The components that hold members of the enclosing object rather than one of their own.
  private static final Set<String> FLATTENED = Set.of(
      "TokenSearch.context", "TokenResolution.context", "AssetAggregate.stats", "TokenListDetail.list", "RegistryEntry.token"
  );

  private record Sample(String json, Object expected) {
  }

  /// A component is named as its member is, so a member parsed alone must set that component and leave the rest as an
  /// empty object leaves them. The captures cannot show two members of one type swapped where both hold the same value.
  @Test
  void eachMemberSetsTheComponentOfItsName() throws ReflectiveOperationException {
    final var pending = new ArrayDeque<Class<?>>(ANSWERS);
    final var tested = new HashSet<Class<?>>();
    while (!pending.isEmpty()) {
      final var type = pending.pop();
      if (tested.add(type)) {
        final var empty = members(parse(type, "{}"));
        for (final var member : memberTypes(type).entrySet()) {
          final var name = member.getKey();
          final var sample = sample(name, member.getValue(), pending);
          final var expected = new HashMap<>(empty);
          expected.put(name, sample.expected());
          assertNotEquals(empty, expected, type.getSimpleName() + '.' + name + " needs a sample unlike its default");
          final var jsonName = type == RegistryPage.class && name.equals("tokens") ? "items" : name;
          assertEquals(expected, members(parse(type, "{\"" + jsonName + "\":" + sample.json() + '}')), type.getSimpleName());
        }
      }
    }
    assertTrue(tested.containsAll(Set.of(PolicyGates.class, ChainCapabilities.class, PegHealth.class, ListToken.class)));
  }

  private static Object parse(final Class<?> type, final String json) throws ReflectiveOperationException {
    return type.getMethod("parse", JsonIterator.class).invoke(null, JsonIterator.parse(json));
  }

  private static Map<String, Type> memberTypes(final Class<?> type) {
    final var types = new LinkedHashMap<String, Type>();
    for (final var component : type.getRecordComponents()) {
      if (FLATTENED.contains(type.getSimpleName() + '.' + component.getName())) {
        types.putAll(memberTypes(component.getType()));
      } else {
        types.put(component.getName(), component.getGenericType());
      }
    }
    return types;
  }

  private static Map<String, Object> members(final Object record) throws ReflectiveOperationException {
    final var members = new HashMap<String, Object>();
    for (final var component : record.getClass().getRecordComponents()) {
      final var value = component.getAccessor().invoke(record);
      if (FLATTENED.contains(record.getClass().getSimpleName() + '.' + component.getName())) {
        members.putAll(members(value));
      } else {
        members.put(component.getName(), value);
      }
    }
    return members;
  }

  private static Sample sample(final String name, final Type type, final Collection<Class<?>> nested)
      throws ReflectiveOperationException {
    if (type instanceof ParameterizedType generic) {
      final var arguments = generic.getActualTypeArguments();
      final var element = sample(name, arguments[arguments.length - 1], nested);
      return generic.getRawType() == List.class
          ? new Sample('[' + element.json() + ']', List.of(element.expected()))
          : new Sample("{\"k\":" + element.json() + '}', Map.of("k", element.expected()));
    } else if (type instanceof Class<?> nestedType && nestedType.isRecord()) {
      nested.add(nestedType);
      return new Sample("{}", parse(nestedType, "{}"));
    } else if (type == String.class) {
      return new Sample("\"s\"", "s");
    } else if (type == double.class || type == Double.class) {
      return new Sample("2.5", 2.5);
    } else if (type == int.class || type == Integer.class) {
      return new Sample("3", 3);
    } else if (type == long.class) {
      return new Sample("4", 4L);
    } else if (type == boolean.class) {
      return new Sample("true", true);
    } else if (type == OptionalInt.class) {
      return new Sample("5", OptionalInt.of(5));
    } else if (type == OptionalLong.class) {
      return new Sample("6", OptionalLong.of(6));
    } else if (type == PublicKey.class) {
      return new Sample("\"" + SolanaAccounts.MAIN_NET.wrappedSolTokenMint() + '"', SolanaAccounts.MAIN_NET.wrappedSolTokenMint());
    } else if (name.equals("generatedAt")) {
      return new Sample("\"2026-12-30T05:23:08.172Z\"", Instant.parse("2026-12-30T05:23:08.172Z"));
    } else {
      assertEquals(Instant.class, type, name);
      return new Sample("1798651284869", Instant.ofEpochMilli(1798651284869L));
    }
  }

  @Test
  void aTakenSlugSaysWhy() {
    assertEquals(new SlugAvailability("majors", false, "reserved"), parse(SlugAvailability::parse, """
            {"slug":"majors","available":false,"reason":"reserved"}"""
        )
    );
    assertEquals(new SlugAvailability("acme", true, null), parse(SlugAvailability::parse, """
            {"slug":"acme","addedLater":{"available":false},"available":true}"""
        )
    );
  }

  /// A caller reads an unknown figure as absent whether the API sends null or leaves the member out. Zero would be a
  /// price.
  @Test
  void nullAndAbsentReadAlike() {
    final var absent = parse(VariantMarket::parse, "{}");
    assertEquals(absent, parse(VariantMarket::parse, """
            {"source":null,"metricsSource":null,"price":null,"liquidity":null,"volume1hUSD":null,"volume24hUSD":null,\
            "trade1h":null,"trade24h":null,"uniqueWallet1h":null,"uniqueWallet24h":null,"marketCap":null,"fdv":null,\
            "holder":null,"totalSupply":null,"circulatingSupply":null,"priceChange1hPercent":null,\
            "priceChange24hPercent":null,"lastTradeAt":null,"asOf":null,"lastFetchedAt":null,"quality":null}"""
        )
    );
    assertTrue(Double.isNaN(absent.price()));
    assertEquals(OptionalLong.empty(), absent.holder());
    assertNull(absent.lastTradeAt());
    assertNull(absent.quality());

    final var variant = parse(AssetVariant::parse, "{}");
    assertEquals(variant, parse(AssetVariant::parse, """
            {"decimals":null,"tags":null,"advisory":null,"rank":null,"market":null,"reference":null,"pegHealth":null,\
            "preStocks":null}"""
        )
    );
    assertEquals(OptionalInt.empty(), variant.decimals());
    assertEquals(List.of(), variant.tags());

    final var asset = parse(Asset::parse, "{}");
    assertEquals(asset, parse(Asset::parse, """
            {"aliases":null,"stats":null,"chainStats":null,"aggregate":null,"referenceMarket":null,"advisories":null,\
            "primaryVariantSelection":null,"primaryVariant":null,"primaryVariantByChain":null,"rank":null,"variants":null}"""
        )
    );
    assertEquals(Map.of(), asset.chainStats());
    assertEquals(List.of(), asset.variants());
    assertNull(asset.aggregate());
  }

  /// No warning about a token is an answer; a response that leaves the member out gives none, and must not pass for one.
  @Test
  void missingAdvisoriesAreNotAnEmptyList() {
    assertEquals(List.of(), parse(Asset::parse, "{\"advisories\":[]}").advisories());
    assertNull(parse(Asset::parse, "{}").advisories());
    assertNull(parse(Asset::parse, "{\"advisories\":null}").advisories());
  }

  /// The API sends seconds in some timestamps and milliseconds in others, both under the name `asOf`.
  @Test
  void timestampsInSecondsAndInMilliseconds() {
    record Case(String json, Instant expected) {
    }
    for (final var test : List.of(
        new Case("1798651249", Instant.parse("2026-12-30T17:20:49Z")),
        new Case("1798652341263", Instant.parse("2026-12-30T17:39:01.263Z")),
        new Case("99999999999", Instant.ofEpochSecond(99_999_999_999L)),
        new Case("100000000000", Instant.ofEpochMilli(100_000_000_000L))
    )) {
      assertEquals(test.expected(), parse(TokensXyzJson::readTimestamp, test.json()), test.json());
    }
    assertNull(parse(TokensXyzJson::readTimestamp, "null"));
  }

  /// A fraction where a whole number belongs is refused, rather than cut short and the rest read as the next member.
  @Test
  void aFractionalCountIsRefused() {
    assertThrows(ArithmeticException.class, () -> parse(AssetVariant::parse, "{\"decimals\":6.5,\"issuer\":\"x\"}"));
    assertThrows(ArithmeticException.class, () -> parse(VariantMarket::parse, "{\"holder\":6.5,\"fdv\":1}"));
    assertThrows(ArithmeticException.class, () -> parse(VariantMarket::parse, "{\"asOf\":6.5,\"fdv\":1}"));
  }

  @Test
  void onlyASolanaVariantHasAMint() {
    final var variants = parse(VariantBatch::parse, fixture("variants")).variants();
    assertEquals(key("EPjFWdd5AufqSSqeM2qN1xzybapC8G4wEGGkZwyTDt1v"), variants.getFirst().solanaMint());
    assertEquals("ethereum", variants.getLast().chain());
    assertNull(variants.getLast().solanaMint());
  }
}
