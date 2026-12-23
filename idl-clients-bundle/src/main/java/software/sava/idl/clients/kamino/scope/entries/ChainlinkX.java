package software.sava.idl.clients.kamino.scope.entries;

import software.sava.core.accounts.PublicKey;
import software.sava.idl.clients.kamino.scope.gen.types.EmaType;
import software.sava.idl.clients.kamino.scope.gen.types.OracleType;

import java.util.Set;

/// Prices a Chainlink v10 report: the report's price times the multiplier it carries. It
/// is refreshed only by `refresh_chainlink_price`, which since Scope 0.43.0 rejects a
/// report observed more than 120 seconds before the refresh.
///
/// The state the refresh keeps lives in the *prices* account's `DatedPrice.genericData`
/// as [software.sava.idl.clients.kamino.scope.gen.types.ChainlinkXPriceData], whose
/// fields follow the suspended flag: while suspended, the activation the report
/// announced and the multiplier a resume approved, absent until one does; otherwise the
/// period start, zero when the mapping sets no auto approval threshold, and the reference.
public record ChainlinkX(int index, PublicKey oracle, Set<EmaType> emaTypes) implements OracleEntry {

  @Override
  public OracleType oracleType() {
    return OracleType.ChainlinkX;
  }
}
