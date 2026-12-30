package software.sava.idl.clients.tokensxyz.rest.response;

import systems.comodal.jsoniter.FieldIndexPredicate;
import systems.comodal.jsoniter.FieldMatcher;
import systems.comodal.jsoniter.JsonIterator;

import java.util.function.Supplier;

/// @param tokenUrlTemplate holds the placeholder `{address}`
public record ChainExplorer(String name,
                            String tokenUrlTemplate) {

  public static ChainExplorer parse(final JsonIterator ji) {
    return ji.parseObject(Parser.FIELDS, new Parser());
  }

  static final class Parser implements FieldIndexPredicate, Supplier<ChainExplorer> {

    static final FieldMatcher FIELDS = FieldMatcher.of(
        "name",
        "tokenUrlTemplate"
    );

    private String name;
    private String tokenUrlTemplate;

    @Override
    public ChainExplorer get() {
      return new ChainExplorer(
          name,
          tokenUrlTemplate
      );
    }

    @Override
    public boolean test(final int fieldIndex, final JsonIterator ji) {
      switch (fieldIndex) {
        case 0 -> name = ji.readString();
        case 1 -> tokenUrlTemplate = ji.readString();
        default -> ji.skip();
      }
      return true;
    }
  }
}
