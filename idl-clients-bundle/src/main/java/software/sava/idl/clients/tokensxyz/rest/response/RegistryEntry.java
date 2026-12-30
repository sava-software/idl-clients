package software.sava.idl.clients.tokensxyz.rest.response;

import systems.comodal.jsoniter.FieldIndexPredicate;
import systems.comodal.jsoniter.FieldMatcher;
import systems.comodal.jsoniter.JsonIterator;

import java.time.Instant;
import java.util.function.Supplier;

/// One registry row looked up by mint. The API's `upstream`, the same row in the registry's own spelling, is not modelled.
///
/// @param generatedAt when the row's snapshot was taken
/// @param syncedAt    when tokens.xyz last saw the row
public record RegistryEntry(RegistryToken token,
                            Instant generatedAt,
                            Instant syncedAt,
                            RegistryProvider provider) {

  public static RegistryEntry parse(final JsonIterator ji) {
    return ji.parseObject(Parser.FIELDS, new Parser());
  }

  static final class Parser implements FieldIndexPredicate, Supplier<RegistryEntry> {

    static final FieldMatcher FIELDS = FieldMatcher.of(RegistryToken.Parser.FIELDS,
        "generatedAt",
        "syncedAt",
        "provider"
    );

    private final RegistryToken.Parser token = new RegistryToken.Parser();
    private Instant generatedAt;
    private Instant syncedAt;
    private RegistryProvider provider;

    @Override
    public RegistryEntry get() {
      return new RegistryEntry(
          token.get(),
          generatedAt,
          syncedAt,
          provider
      );
    }

    @Override
    public boolean test(final int fieldIndex, final JsonIterator ji) {
      switch (fieldIndex) {
        case 15 -> generatedAt = ji.readInstant();
        case 16 -> syncedAt = TokensXyzJson.readTimestamp(ji);
        case 17 -> provider = ji.readOrNull(RegistryProvider::parse);
        default -> token.test(fieldIndex, ji);
      }
      return true;
    }
  }
}
