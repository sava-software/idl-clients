package software.sava.idl.clients.tokensxyz.rest.response;

import systems.comodal.jsoniter.FieldIndexPredicate;
import systems.comodal.jsoniter.FieldMatcher;
import systems.comodal.jsoniter.JsonIterator;

import java.time.Instant;
import java.util.function.Supplier;

/// The name and logo stored for a mint that tokens.xyz has none of its own for.
///
/// @param fetchedAt null when none was needed
public record RegistryProvider(String name,
                               String logoURI,
                               Instant fetchedAt) {

  public static RegistryProvider parse(final JsonIterator ji) {
    return ji.parseObject(Parser.FIELDS, new Parser());
  }

  static final class Parser implements FieldIndexPredicate, Supplier<RegistryProvider> {

    static final FieldMatcher FIELDS = FieldMatcher.of(
        "name",
        "logoURI",
        "fetchedAt"
    );

    private String name;
    private String logoURI;
    private Instant fetchedAt;

    @Override
    public RegistryProvider get() {
      return new RegistryProvider(
          name,
          logoURI,
          fetchedAt
      );
    }

    @Override
    public boolean test(final int fieldIndex, final JsonIterator ji) {
      switch (fieldIndex) {
        case 0 -> name = ji.readString();
        case 1 -> logoURI = ji.readString();
        case 2 -> fetchedAt = TokensXyzJson.readTimestamp(ji);
        default -> ji.skip();
      }
      return true;
    }
  }
}
