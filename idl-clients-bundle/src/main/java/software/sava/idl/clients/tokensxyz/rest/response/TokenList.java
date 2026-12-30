package software.sava.idl.clients.tokensxyz.rest.response;

import systems.comodal.jsoniter.FieldIndexPredicate;
import systems.comodal.jsoniter.FieldMatcher;
import systems.comodal.jsoniter.JsonIterator;

import java.time.Instant;
import java.util.function.Supplier;

/// A token list without its tokens.
///
/// @param description null for a community list
/// @param curated     whether tokens.xyz maintains it, rather than a community project
/// @param status      `draft`, `unlisted`, `published` or `archived` for your own project's lists, otherwise null
/// @param truncated   whether [TokenListUnion] left out its tail because the list is too long
public record TokenList(String slug,
                        String name,
                        String description,
                        boolean curated,
                        TokenListOwner owner,
                        int tokenCount,
                        Instant updatedAt,
                        String status,
                        boolean truncated) {

  public static TokenList parse(final JsonIterator ji) {
    return ji.parseObject(Parser.FIELDS, new Parser());
  }

  static final class Parser implements FieldIndexPredicate, Supplier<TokenList> {

    static final FieldMatcher FIELDS = FieldMatcher.of(
        "slug",
        "name",
        "description",
        "curated",
        "owner",
        "tokenCount",
        "updatedAt",
        "status",
        "truncated"
    );

    private String slug;
    private String name;
    private String description;
    private boolean curated;
    private TokenListOwner owner;
    private int tokenCount;
    private Instant updatedAt;
    private String status;
    private boolean truncated;

    @Override
    public TokenList get() {
      return new TokenList(
          slug,
          name,
          description,
          curated,
          owner,
          tokenCount,
          updatedAt,
          status,
          truncated
      );
    }

    @Override
    public boolean test(final int fieldIndex, final JsonIterator ji) {
      switch (fieldIndex) {
        case 0 -> slug = ji.readString();
        case 1 -> name = ji.readString();
        case 2 -> description = ji.readString();
        case 3 -> curated = ji.readBooleanOr(false);
        case 4 -> owner = ji.readOrNull(TokenListOwner::parse);
        case 5 -> tokenCount = ji.readInt();
        case 6 -> updatedAt = TokensXyzJson.readTimestamp(ji);
        case 7 -> status = ji.readString();
        case 8 -> truncated = ji.readBooleanOr(false);
        default -> ji.skip();
      }
      return true;
    }
  }
}
