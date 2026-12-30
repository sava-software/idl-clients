package software.sava.idl.clients.tokensxyz.rest.response;

import systems.comodal.jsoniter.FieldIndexPredicate;
import systems.comodal.jsoniter.FieldMatcher;
import systems.comodal.jsoniter.JsonIterator;

import java.util.function.Supplier;

/// A fact that supports what a token claims to be.
public record Attestation(String code,
                          String detail) {

  public static Attestation parse(final JsonIterator ji) {
    return ji.parseObject(Parser.FIELDS, new Parser());
  }

  static final class Parser implements FieldIndexPredicate, Supplier<Attestation> {

    static final FieldMatcher FIELDS = FieldMatcher.of(
        "code",
        "detail"
    );

    private String code;
    private String detail;

    @Override
    public Attestation get() {
      return new Attestation(
          code,
          detail
      );
    }

    @Override
    public boolean test(final int fieldIndex, final JsonIterator ji) {
      switch (fieldIndex) {
        case 0 -> code = ji.readString();
        case 1 -> detail = ji.readString();
        default -> ji.skip();
      }
      return true;
    }
  }
}
