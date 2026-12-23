package software.sava.idl.clients.kamino.scope.entries;

import software.sava.idl.clients.kamino.scope.gen.types.OracleType;

public record DiscountToMaturity(int index) implements ScopeEntry {

  @Override
  public OracleType oracleType() {
    return OracleType.DiscountToMaturity;
  }
}
