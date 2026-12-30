package software.sava.idl.clients.tokensxyz.rest.response;

import systems.comodal.jsoniter.FieldIndexPredicate;
import systems.comodal.jsoniter.FieldMatcher;
import systems.comodal.jsoniter.JsonIterator;

import java.time.Instant;
import java.util.function.Supplier;

/// A warning about a token.
///
/// @param status `caution`, `compromised` or `blocked`
/// @param key    the variant it concerns, as are `chain`, `address` and `variantId`. They are set in [Asset#advisories()] and
///               null on the advisory of a variant or list token, which concerns that token.
public record TokenAdvisory(String status,
                            String reason,
                            String url,
                            Instant since,
                            String source,
                            String key,
                            String chain,
                            String address,
                            String variantId) {

  public static TokenAdvisory parse(final JsonIterator ji) {
    return ji.parseObject(Parser.FIELDS, new Parser());
  }

  static final class Parser implements FieldIndexPredicate, Supplier<TokenAdvisory> {

    static final FieldMatcher FIELDS = FieldMatcher.of(
        "status",
        "reason",
        "url",
        "since",
        "source",
        "key",
        "chain",
        "address",
        "variantId"
    );

    private String status;
    private String reason;
    private String url;
    private Instant since;
    private String source;
    private String key;
    private String chain;
    private String address;
    private String variantId;

    @Override
    public TokenAdvisory get() {
      return new TokenAdvisory(
          status,
          reason,
          url,
          since,
          source,
          key,
          chain,
          address,
          variantId
      );
    }

    @Override
    public boolean test(final int fieldIndex, final JsonIterator ji) {
      switch (fieldIndex) {
        case 0 -> status = ji.readString();
        case 1 -> reason = ji.readString();
        case 2 -> url = ji.readString();
        case 3 -> since = TokensXyzJson.readTimestamp(ji);
        case 4 -> source = ji.readString();
        case 5 -> key = ji.readString();
        case 6 -> chain = ji.readString();
        case 7 -> address = ji.readString();
        case 8 -> variantId = ji.readString();
        default -> ji.skip();
      }
      return true;
    }
  }
}
