package software.sava.idl.clients.tokensxyz.rest.response;

import systems.comodal.jsoniter.FieldIndexPredicate;
import systems.comodal.jsoniter.FieldMatcher;
import systems.comodal.jsoniter.JsonIterator;

import java.util.function.Supplier;

/// @param reason why the slug cannot be claimed, `invalid`, `reserved`, `taken` or `held`; null when it can
public record SlugAvailability(String slug,
                               boolean available,
                               String reason) {

  public static SlugAvailability parse(final JsonIterator ji) {
    return ji.parseObject(Parser.FIELDS, new Parser());
  }

  static final class Parser implements FieldIndexPredicate, Supplier<SlugAvailability> {

    static final FieldMatcher FIELDS = FieldMatcher.of(
        "slug",
        "available",
        "reason"
    );

    private String slug;
    private boolean available;
    private String reason;

    @Override
    public SlugAvailability get() {
      return new SlugAvailability(
          slug,
          available,
          reason
      );
    }

    @Override
    public boolean test(final int fieldIndex, final JsonIterator ji) {
      switch (fieldIndex) {
        case 0 -> slug = ji.readString();
        case 1 -> available = ji.readBooleanOr(false);
        case 2 -> reason = ji.readString();
        default -> ji.skip();
      }
      return true;
    }
  }
}
