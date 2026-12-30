package software.sava.idl.clients.jupiter.swap.rest.response;

import systems.comodal.jsoniter.FieldBufferPredicate;
import systems.comodal.jsoniter.JsonIterator;

import java.util.function.Supplier;

import static systems.comodal.jsoniter.JsonIterator.fieldEquals;

/// @param jupEarn [Double#NaN] when Jupiter omits the rate from the APY object.
public record TokenApy(double jupEarn) {

  static TokenApy parse(final JsonIterator ji) {
    return ji.parseObject(new Parser());
  }

  private static final class Parser implements FieldBufferPredicate, Supplier<TokenApy> {

    private double jupEarn = Double.NaN;

    @Override
    public TokenApy get() {
      return new TokenApy(jupEarn);
    }

    @Override
    public boolean test(final char[] buf, final int offset, final int len, final JsonIterator ji) {
      if (fieldEquals("jupEarn", buf, offset, len)) {
        this.jupEarn = ji.readDouble();
      } else {
        ji.skip();
      }
      return true;
    }
  }
}
