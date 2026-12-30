package software.sava.idl.clients.tokensxyz.rest.response;

import software.sava.core.accounts.PublicKey;
import software.sava.rpc.json.PublicKeyEncoding;
import systems.comodal.jsoniter.FieldIndexPredicate;
import systems.comodal.jsoniter.FieldMatcher;
import systems.comodal.jsoniter.JsonIterator;

import java.time.Instant;
import java.util.List;
import java.util.OptionalInt;
import java.util.function.Supplier;

/// A Solana token in a token list.
///
/// @param verified whether the mint is a variant of a curated asset
/// @param advisory null when there is none. Blocked tokens are left out of every list; treat `compromised` as do not trade.
/// @param note     the list owner's, usually null
/// @param addedAt  null in a curated list and in a [TokenListUnion]
/// @param lists    which of the requested lists hold it; only a [TokenListUnion] fills it
public record ListToken(PublicKey mint,
                        String symbol,
                        String name,
                        OptionalInt decimals,
                        String logoURI,
                        boolean verified,
                        int rank,
                        TokenAdvisory advisory,
                        String note,
                        Instant addedAt,
                        List<String> lists) {

  public static ListToken parse(final JsonIterator ji) {
    return ji.parseObject(Parser.FIELDS, new Parser());
  }

  static final class Parser implements FieldIndexPredicate, Supplier<ListToken> {

    static final FieldMatcher FIELDS = FieldMatcher.of(
        "mint",
        "symbol",
        "name",
        "decimals",
        "logoURI",
        "verified",
        "rank",
        "advisory",
        "note",
        "addedAt",
        "lists"
    );

    private PublicKey mint;
    private String symbol;
    private String name;
    private OptionalInt decimals = OptionalInt.empty();
    private String logoURI;
    private boolean verified;
    private int rank;
    private TokenAdvisory advisory;
    private String note;
    private Instant addedAt;
    private List<String> lists = List.of();

    @Override
    public ListToken get() {
      return new ListToken(
          mint,
          symbol,
          name,
          decimals,
          logoURI,
          verified,
          rank,
          advisory,
          note,
          addedAt,
          lists
      );
    }

    @Override
    public boolean test(final int fieldIndex, final JsonIterator ji) {
      switch (fieldIndex) {
        case 0 -> mint = PublicKeyEncoding.parseBase58Encoded(ji);
        case 1 -> symbol = ji.readString();
        case 2 -> name = ji.readString();
        case 3 -> decimals = TokensXyzJson.readOptionalInt(ji);
        case 4 -> logoURI = ji.readString();
        case 5 -> verified = ji.readBooleanOr(false);
        case 6 -> rank = ji.readInt();
        case 7 -> advisory = ji.readOrNull(TokenAdvisory::parse);
        case 8 -> note = ji.readString();
        case 9 -> addedAt = TokensXyzJson.readTimestamp(ji);
        case 10 -> lists = ji.readList(JsonIterator::readString);
        default -> ji.skip();
      }
      return true;
    }
  }
}
