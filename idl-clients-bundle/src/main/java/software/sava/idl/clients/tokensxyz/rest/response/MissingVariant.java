package software.sava.idl.clients.tokensxyz.rest.response;

import systems.comodal.jsoniter.FieldIndexPredicate;
import systems.comodal.jsoniter.FieldMatcher;
import systems.comodal.jsoniter.JsonIterator;

import java.util.function.Supplier;

/// A requested key that tokens.xyz has no variant for.
public record MissingVariant(String key,
                             String chain,
                             String address) {

  public static MissingVariant parse(final JsonIterator ji) {
    return ji.parseObject(Parser.FIELDS, new Parser());
  }

  static final class Parser implements FieldIndexPredicate, Supplier<MissingVariant> {

    static final FieldMatcher FIELDS = FieldMatcher.of(
        "key",
        "chain",
        "address"
    );

    private String key;
    private String chain;
    private String address;

    @Override
    public MissingVariant get() {
      return new MissingVariant(
          key,
          chain,
          address
      );
    }

    @Override
    public boolean test(final int fieldIndex, final JsonIterator ji) {
      switch (fieldIndex) {
        case 0 -> key = ji.readString();
        case 1 -> chain = ji.readString();
        case 2 -> address = ji.readString();
        default -> ji.skip();
      }
      return true;
    }
  }
}
