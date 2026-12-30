package software.sava.idl.clients.tokensxyz.rest.response;

import systems.comodal.jsoniter.FieldIndexPredicate;
import systems.comodal.jsoniter.FieldMatcher;
import systems.comodal.jsoniter.JsonIterator;

import java.util.function.Supplier;

/// @param name      set for a curated list
/// @param id        set for a community list; the same for every list of one owner
/// @param projectId set for your own project's lists
public record TokenListOwner(String name,
                             String id,
                             String projectId) {

  public static TokenListOwner parse(final JsonIterator ji) {
    return ji.parseObject(Parser.FIELDS, new Parser());
  }

  static final class Parser implements FieldIndexPredicate, Supplier<TokenListOwner> {

    static final FieldMatcher FIELDS = FieldMatcher.of(
        "name",
        "id",
        "projectId"
    );

    private String name;
    private String id;
    private String projectId;

    @Override
    public TokenListOwner get() {
      return new TokenListOwner(
          name,
          id,
          projectId
      );
    }

    @Override
    public boolean test(final int fieldIndex, final JsonIterator ji) {
      switch (fieldIndex) {
        case 0 -> name = ji.readString();
        case 1 -> id = ji.readString();
        case 2 -> projectId = ji.readString();
        default -> ji.skip();
      }
      return true;
    }
  }
}
