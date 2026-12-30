package software.sava.idl.clients.tokensxyz.rest.response;

import software.sava.core.accounts.PublicKey;
import software.sava.rpc.json.PublicKeyEncoding;
import systems.comodal.jsoniter.FieldIndexPredicate;
import systems.comodal.jsoniter.FieldMatcher;
import systems.comodal.jsoniter.JsonIterator;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/// A Solana token as a search policy judged it.
///
/// The codes in `reasons`, `warnings` and `badges` are listed at https://docs.tokens.xyz/v2/concepts/risk-aware-search
///
/// @param verified    whether the mint is a variant of a curated asset
/// @param dataSources where the `market`, `holders` and `security` data came from: `snapshot`, `provider`, `caller` or `none`
/// @param confidence  from 0 to 1 on [TokenResolution#best()], NaN elsewhere
/// @param inLists     only a list-token search fills it
public record JudgedToken(PublicKey mint,
                          TokenClaims claims,
                          TokenMarket market,
                          TokenScore score,
                          List<String> reasons,
                          List<String> warnings,
                          List<String> badges,
                          boolean verified,
                          Map<String, String> dataSources,
                          double confidence,
                          List<String> inLists) {

  public static JudgedToken parse(final JsonIterator ji) {
    return ji.parseObject(Parser.FIELDS, new Parser());
  }

  static final class Parser implements FieldIndexPredicate, Supplier<JudgedToken> {

    static final FieldMatcher FIELDS = FieldMatcher.of(
        "mint",
        "claims",
        "market",
        "score",
        "reasons",
        "warnings",
        "badges",
        "verified",
        "dataSources",
        "confidence",
        "inLists"
    );

    private PublicKey mint;
    private TokenClaims claims;
    private TokenMarket market;
    private TokenScore score;
    private List<String> reasons = List.of();
    private List<String> warnings = List.of();
    private List<String> badges = List.of();
    private boolean verified;
    private Map<String, String> dataSources = Map.of();
    private double confidence = Double.NaN;
    private List<String> inLists = List.of();

    @Override
    public JudgedToken get() {
      return new JudgedToken(
          mint,
          claims,
          market,
          score,
          reasons,
          warnings,
          badges,
          verified,
          dataSources,
          confidence,
          inLists
      );
    }

    @Override
    public boolean test(final int fieldIndex, final JsonIterator ji) {
      switch (fieldIndex) {
        case 0 -> mint = PublicKeyEncoding.parseBase58Encoded(ji);
        case 1 -> claims = ji.readOrNull(TokenClaims::parse);
        case 2 -> market = ji.readOrNull(TokenMarket::parse);
        case 3 -> score = ji.readOrNull(TokenScore::parse);
        case 4 -> reasons = ji.readList(JsonIterator::readString);
        case 5 -> warnings = ji.readList(JsonIterator::readString);
        case 6 -> badges = ji.readList(JsonIterator::readString);
        case 7 -> verified = ji.readBooleanOr(false);
        case 8 -> dataSources = TokensXyzJson.readMap(ji, JsonIterator::readString);
        case 9 -> confidence = ji.readDoubleOr(Double.NaN);
        case 10 -> inLists = ji.readList(JsonIterator::readString);
        default -> ji.skip();
      }
      return true;
    }
  }
}
