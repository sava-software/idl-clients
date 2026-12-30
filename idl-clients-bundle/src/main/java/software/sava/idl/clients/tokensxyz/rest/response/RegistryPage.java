package software.sava.idl.clients.tokensxyz.rest.response;

import systems.comodal.jsoniter.FieldIndexPredicate;
import systems.comodal.jsoniter.FieldMatcher;
import systems.comodal.jsoniter.JsonIterator;

import java.time.Instant;
import java.util.List;
import java.util.function.Supplier;

/// A page of the asset registry.
///
/// @param generatedAt when the registry's snapshot was taken
/// @param syncedAt    when tokens.xyz last read it, which is the measure of freshness
/// @param total       how many rows match, on every page
public record RegistryPage(Instant generatedAt,
                           Instant syncedAt,
                           int total,
                           List<RegistryToken> tokens) {

  public static RegistryPage parse(final JsonIterator ji) {
    return ji.parseObject(Parser.FIELDS, new Parser());
  }

  static final class Parser implements FieldIndexPredicate, Supplier<RegistryPage> {

    static final FieldMatcher FIELDS = FieldMatcher.of(
        "generatedAt",
        "syncedAt",
        "total",
        "items"
    );

    private Instant generatedAt;
    private Instant syncedAt;
    private int total;
    private List<RegistryToken> tokens = List.of();

    @Override
    public RegistryPage get() {
      return new RegistryPage(
          generatedAt,
          syncedAt,
          total,
          tokens
      );
    }

    @Override
    public boolean test(final int fieldIndex, final JsonIterator ji) {
      switch (fieldIndex) {
        case 0 -> generatedAt = ji.readInstant();
        case 1 -> syncedAt = TokensXyzJson.readTimestamp(ji);
        case 2 -> total = ji.readInt();
        case 3 -> tokens = ji.readList(RegistryToken::parse);
        default -> ji.skip();
      }
      return true;
    }
  }
}
