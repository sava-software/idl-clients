package software.sava.idl.clients.tokensxyz.rest.response;

import systems.comodal.jsoniter.FieldIndexPredicate;
import systems.comodal.jsoniter.FieldMatcher;
import systems.comodal.jsoniter.JsonIterator;

import java.util.OptionalInt;
import java.util.OptionalLong;
import java.util.function.Supplier;

/// A chain tokens.xyz covers.
///
/// @param id           the name every `chain` parameter and `<chain>:<address>` key takes, such as `solana` or `base`
/// @param evmChainId   empty for Solana
/// @param variantCount empty while tokens.xyz cannot reach its data, as is `assetCount`
public record TokenChain(String id,
                         String caip2,
                         String family,
                         OptionalLong evmChainId,
                         String label,
                         ChainExplorer explorer,
                         ChainCapabilities capabilities,
                         OptionalInt variantCount,
                         OptionalInt assetCount) {

  public static TokenChain parse(final JsonIterator ji) {
    return ji.parseObject(Parser.FIELDS, new Parser());
  }

  static final class Parser implements FieldIndexPredicate, Supplier<TokenChain> {

    static final FieldMatcher FIELDS = FieldMatcher.of(
        "id",
        "caip2",
        "family",
        "evmChainId",
        "label",
        "explorer",
        "capabilities",
        "variantCount",
        "assetCount"
    );

    private String id;
    private String caip2;
    private String family;
    private OptionalLong evmChainId = OptionalLong.empty();
    private String label;
    private ChainExplorer explorer;
    private ChainCapabilities capabilities;
    private OptionalInt variantCount = OptionalInt.empty();
    private OptionalInt assetCount = OptionalInt.empty();

    @Override
    public TokenChain get() {
      return new TokenChain(
          id,
          caip2,
          family,
          evmChainId,
          label,
          explorer,
          capabilities,
          variantCount,
          assetCount
      );
    }

    @Override
    public boolean test(final int fieldIndex, final JsonIterator ji) {
      switch (fieldIndex) {
        case 0 -> id = ji.readString();
        case 1 -> caip2 = ji.readString();
        case 2 -> family = ji.readString();
        case 3 -> evmChainId = TokensXyzJson.readOptionalLong(ji);
        case 4 -> label = ji.readString();
        case 5 -> explorer = ji.readOrNull(ChainExplorer::parse);
        case 6 -> capabilities = ji.readOrNull(ChainCapabilities::parse);
        case 7 -> variantCount = TokensXyzJson.readOptionalInt(ji);
        case 8 -> assetCount = TokensXyzJson.readOptionalInt(ji);
        default -> ji.skip();
      }
      return true;
    }
  }
}
