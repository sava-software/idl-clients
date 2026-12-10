package software.sava.idl.clients.kamino.scope.entries;

import software.sava.idl.clients.core.math.SafeMath;
import software.sava.idl.clients.kamino.scope.gen.types.OracleType;

import java.math.BigDecimal;

/// `exp` holds the program's u64 as written, so read it unsigned. `decimal` is `value * 10^-exp`,
/// or null when `exp` is past what a `BigDecimal`'s scale holds: the program puts no bound on it
/// (`fixed_price::validate_mapping`).
public record FixedPrice(int index, long value, long exp, BigDecimal decimal) implements ScopeEntry {

  public static FixedPrice createEntry(final int index, final long value, final long exp) {
    if (exp < 0 || exp > Integer.MAX_VALUE) {
      return new FixedPrice(index, value, exp, null);
    }
    final var decimal = SafeMath.toUnsignedBigDecimal(value);
    return new FixedPrice(index, value, exp, decimal.scaleByPowerOfTen((int) -exp).stripTrailingZeros());
  }

  @Override
  public OracleType oracleType() {
    return OracleType.FixedPrice;
  }
}
