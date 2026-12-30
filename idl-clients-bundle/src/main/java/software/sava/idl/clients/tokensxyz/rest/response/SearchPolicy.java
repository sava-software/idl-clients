package software.sava.idl.clients.tokensxyz.rest.response;

import systems.comodal.jsoniter.FieldIndexPredicate;
import systems.comodal.jsoniter.FieldMatcher;
import systems.comodal.jsoniter.JsonIterator;
import systems.comodal.jsoniter.ValueType;

import java.util.List;
import java.util.function.Supplier;

/// The policy a search was judged under.
///
/// @param id        the preset: `strict`, `default` or `degen`
/// @param gates     the gates in force, overrides included; null for a list-token search, which does not report them
/// @param overrides the gates the request changed from the preset; empty for a list-token search even when it changed some
public record SearchPolicy(String id, PolicyGates gates, List<String> overrides) {

  public static SearchPolicy parse(final JsonIterator ji) {
    return ji.whatIsNext() == ValueType.STRING
        ? new SearchPolicy(ji.readString(), null, List.of())
        : ji.parseObject(Parser.FIELDS, new Parser());
  }

  static final class Parser implements FieldIndexPredicate, Supplier<SearchPolicy> {

    static final FieldMatcher FIELDS = FieldMatcher.of(
        "id",
        "gates",
        "overrides"
    );

    private String id;
    private PolicyGates gates;
    private List<String> overrides = List.of();

    @Override
    public SearchPolicy get() {
      return new SearchPolicy(id, gates, overrides);
    }

    @Override
    public boolean test(final int fieldIndex, final JsonIterator ji) {
      switch (fieldIndex) {
        case 0 -> id = ji.readString();
        case 1 -> gates = ji.readOrNull(PolicyGates::parse);
        case 2 -> overrides = ji.readList(JsonIterator::readString);
        default -> ji.skip();
      }
      return true;
    }
  }
}
