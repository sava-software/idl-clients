package software.sava.idl.clients.tokensxyz.rest.request;

import org.junit.jupiter.api.Test;
import software.sava.core.accounts.PublicKey;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

final class TokensXyzRequestTests {

  private static final PublicKey USDC = PublicKey.fromBase58Encoded("EPjFWdd5AufqSSqeM2qN1xzybapC8G4wEGGkZwyTDt1v");
  private static final PublicKey WSOL = PublicKey.fromBase58Encoded("So11111111111111111111111111111111111111112");

  @Test
  void everyParameterIsSentUnderItsApiName() {
    assertEquals("list=majors&chain=base&category=crypto&q=a%26b+c&primaryVariantStrategy=liquidity&primaryScope=global"
        + "&include=variants&limit=20&offset=40", AssetsRequest.build()
        .list("majors")
        .chain("base")
        .category("crypto")
        .query("a&b c")
        .primaryVariantStrategy("liquidity")
        .primaryScope("global")
        .includeVariants(true)
        .limit(20)
        .offset(40)
        .createRequest().serialize()
    );
    assertEquals("primaryVariantStrategy=liquidity&primaryScope=global&include=pegHealth&include=preStocks",
        AssetRequest.build()
            .primaryVariantStrategy("liquidity")
            .primaryScope("global")
            .includePegHealth(true)
            .includePreStocks(true)
            .createRequest().serialize()
    );
    assertEquals("chain=solana&kind=yield&liquidityTier=tier1&stockVariantTier=cash_redeemable&sort=liquidity&limit=5"
        + "&offset=10", AssetVariantsRequest.build()
        .chain("solana")
        .kind("yield")
        .liquidityTier("tier1")
        .stockVariantTier("cash_redeemable")
        .sort("liquidity")
        .limit(5)
        .offset(10)
        .createRequest().serialize()
    );
    assertEquals("group=RWA&category=Fixed+Income&class=ETF+%2F+Indices&limit=5000&offset=1", RegistryRequest.build()
        .group("RWA")
        .category("Fixed Income")
        .assetClass("ETF / Indices")
        .limit(5000)
        .offset(1)
        .createRequest().serialize()
    );
  }

  @Test
  void whatIsNotSetIsNotSent() {
    assertEquals("", AssetsRequest.build().createRequest().serialize());
    assertEquals("", AssetRequest.build().createRequest().serialize());
    assertEquals("", AssetVariantsRequest.build().createRequest().serialize());
    assertEquals("", RegistryRequest.build().createRequest().serialize());
    assertEquals("", TokenSearchRequest.build().createRequest().serialize());
    assertEquals("{\"candidates\":[]}", TokenSearchRequest.build().createRequest().toJson(List.of()));
  }

  @Test
  void aSearchSendsOnlyTheGatesItChanges() {
    final var builder = TokenSearchRequest.build().query("$dog & cat").policy("strict").minLiquidityUsd(250_000);
    final var request = builder.createRequest();
    assertEquals("q=%24dog+%26+cat&policy=strict&minLiquidityUsd=250000.0", request.serialize());

    assertEquals("minLiquidityUsd=0.0&minAgeDays=0&minMarketScore=0&requireMarketData=true&suppressImpersonation=false"
        + "&verifiedOnly=true&suppressUnsafeAuthorities=false&limit=50&includeSuppressed=false", TokenSearchRequest.build()
        .minLiquidityUsd(0)
        .minAgeDays(0)
        .minMarketScore(0)
        .requireMarketData(true)
        .suppressImpersonation(false)
        .verifiedOnly(true)
        .suppressUnsafeAuthorities(false)
        .limit(50)
        .omitSuppressed(true)
        .createRequest().serialize()
    );

    // off is not the same as zero, which a token of unknown liquidity can still fail
    final var off = builder.noMinLiquidity().noMinAge().noMinMarketScore().createRequest();
    assertEquals("q=%24dog+%26+cat&policy=strict&minLiquidityUsd=none&minAgeDays=none&minMarketScore=none", off.serialize());
    assertEquals("q=%24dog+%26+cat&policy=strict&minLiquidityUsd=250000.0", request.serialize(),
        "a built request keeps its gates"
    );
  }

  @Test
  void aSearchParameterCanBeUnset() {
    final var builder = TokenSearchRequest.build().query("dog").policy("strict").limit(3).omitSuppressed(true);
    assertEquals("q=dog&policy=strict&limit=3&includeSuppressed=false", builder.createRequest().serialize());
    final var unset = builder.query(null).policy(null).limit(0).omitSuppressed(false).createRequest();
    assertEquals("", unset.serialize());
    assertEquals("{\"candidates\":[]}", unset.toJson(List.of()));
  }

  @Test
  void aJudgementCarriesTheSearchParametersAndTheClaims() {
    final var candidate = JudgeCandidate.build(USDC)
        .symbol("USDC")
        .name("USD \"Coin\"\\\n")
        .decimals(6)
        .logoURI("https://x/y.png")
        .price(0.5)
        .liquidityUsd(1.25E8)
        .volume24hUsd(2)
        .marketCapUsd(3)
        .priceChange24hPercent(-4)
        .holderCount(5_000_000_000L)
        .createdAt(Instant.ofEpochSecond(1_600_000_000))
        .top10HoldersPercent(7)
        .uniqueWallets24h(8)
        .trades24h(9)
        .fdv(10)
        .circulatingSupply(11)
        .totalSupply(12)
        .mintable(true)
        .freezable(false)
        .lpLockedPercent(13)
        .createCandidate();
    final var request = TokenSearchRequest.build().query("USDC").noMinAge().limit(5).createRequest();
    assertEquals("""
            {"q":"USDC","minAgeDays":"none","limit":"5","candidates":[\
            {"mint":"EPjFWdd5AufqSSqeM2qN1xzybapC8G4wEGGkZwyTDt1v","symbol":"USDC","name":"USD \\"Coin\\"\\\\\\u000a",\
            "decimals":6,"logoURI":"https://x/y.png","price":0.5,"liquidityUsd":1.25E8,"volume24hUsd":2.0,\
            "marketCapUsd":3.0,"priceChange24hPercent":-4.0,"holderCount":5000000000,"createdAt":"2020-09-13T12:26:40Z",\
            "top10HoldersPercent":7.0,"uniqueWallets24h":8,"trades24h":9,"fdv":10.0,"circulatingSupply":11.0,\
            "totalSupply":12.0,"mintable":true,"freezable":false,"lpLockedPercent":13.0},\
            {"mint":"So11111111111111111111111111111111111111112"}]}""",
        request.toJson(List.of(candidate, JudgeCandidate.create(WSOL)))
    );
  }

  /// A space is the first character JSON carries as it is; U+001F, just below it, has to be escaped.
  @Test
  void onlyControlCharactersAreEscaped() {
    final var name = " " + Character.toString(0x1F) + "é";
    assertEquals("{\"mint\":\"" + WSOL + "\",\"name\":\" \\u001fé\"}",
        JudgeCandidate.build(WSOL).name(name).createCandidate().toJson()
    );
  }

  @Test
  void aClaimWithoutAValueIsLeftOut() {
    final var builder = JudgeCandidate.build(WSOL)
        .symbol(null)
        .price(Double.NaN)
        .liquidityUsd(Double.POSITIVE_INFINITY)
        .priceChange24hPercent(Double.NEGATIVE_INFINITY)
        .createdAt(null);
    final var candidate = builder.createCandidate();
    assertEquals(WSOL, candidate.mint());
    assertEquals("{\"mint\":\"" + WSOL + "\"}", candidate.toJson());
    builder.symbol("SOL");
    assertEquals("{\"mint\":\"" + WSOL + "\"}", candidate.toJson(), "a built candidate keeps its claims");
  }
}
