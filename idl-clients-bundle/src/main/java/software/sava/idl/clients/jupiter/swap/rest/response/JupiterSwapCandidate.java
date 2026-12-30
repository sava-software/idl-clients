package software.sava.idl.clients.jupiter.swap.rest.response;

import systems.comodal.jsoniter.FieldBufferPredicate;
import systems.comodal.jsoniter.JsonIterator;

import java.math.BigDecimal;
import java.util.function.Supplier;

import static systems.comodal.jsoniter.JsonIterator.fieldEquals;

/// A Dynamic Swap venue. The unsigned output amount and share describe the quote. Even a venue
/// with zero quoted basis points can receive input at execution.
public record JupiterSwapCandidate(String ammKey, String label, long outAmount, BigDecimal bps) {

  public static JupiterSwapCandidate parse(final JsonIterator ji) {
    return ji.parseObject(new Parser());
  }

  private static final class Parser implements FieldBufferPredicate, Supplier<JupiterSwapCandidate> {

    private String ammKey;
    private String label;
    private long outAmount;
    private BigDecimal bps;

    @Override
    public JupiterSwapCandidate get() {
      return new JupiterSwapCandidate(ammKey, label, outAmount, bps);
    }

    @Override
    public boolean test(final char[] buf, final int offset, final int len, final JsonIterator ji) {
      if (fieldEquals("ammKey", buf, offset, len)) {
        ammKey = ji.readString();
      } else if (fieldEquals("label", buf, offset, len)) {
        label = ji.readString();
      } else if (fieldEquals("outAmount", buf, offset, len)) {
        outAmount = SwapV2Json.readU64(ji);
      } else if (fieldEquals("bps", buf, offset, len)) {
        bps = ji.readBigDecimal();
      } else {
        ji.skip();
      }
      return true;
    }
  }
}
