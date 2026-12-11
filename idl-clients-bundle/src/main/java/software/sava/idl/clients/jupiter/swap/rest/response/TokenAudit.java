package software.sava.idl.clients.jupiter.swap.rest.response;

import systems.comodal.jsoniter.FieldBufferPredicate;
import systems.comodal.jsoniter.JsonIterator;

import java.util.function.Supplier;

import static systems.comodal.jsoniter.JsonIterator.fieldEquals;

/// @param isSus Jupiter's suspicious-token flag; Jupiter sends it only for a flagged token, so false when absent, and its absence does not mean the token is safe
public record TokenAudit(boolean isSus,
                         boolean mintAuthorityDisabled,
                         boolean freezeAuthorityDisabled,
                         double topHoldersPercentage,
                         double devBalancePercentage,
                         int devMigrations,
                         int devMints) {

  public static TokenAudit parse(final JsonIterator ji) {
    return ji.parseObject(new Parser());
  }

  private static final class Parser implements FieldBufferPredicate, Supplier<TokenAudit> {

    private boolean isSus;
    private boolean mintAuthorityDisabled;
    private boolean freezeAuthorityDisabled;
    private double topHoldersPercentage;
    private double devBalancePercentage;
    private int devMigrations;
    private int devMints;

    @Override
    public TokenAudit get() {
      return new TokenAudit(
          isSus,
          mintAuthorityDisabled,
          freezeAuthorityDisabled,
          topHoldersPercentage,
          devBalancePercentage,
          devMigrations,
          devMints
      );
    }

    @Override
    public boolean test(final char[] buf, final int offset, final int len, final JsonIterator ji) {
      if (fieldEquals("isSus", buf, offset, len)) {
        this.isSus = ji.readBooleanOr(false);
      } else if (fieldEquals("mintAuthorityDisabled", buf, offset, len)) {
        this.mintAuthorityDisabled = ji.readBooleanOr(false);
      } else if (fieldEquals("freezeAuthorityDisabled", buf, offset, len)) {
        this.freezeAuthorityDisabled = ji.readBooleanOr(false);
      } else if (fieldEquals("topHoldersPercentage", buf, offset, len)) {
        this.topHoldersPercentage = ji.readDouble();
      } else if (fieldEquals("devBalancePercentage", buf, offset, len)) {
        this.devBalancePercentage = ji.readDouble();
      } else if (fieldEquals("devMigrations", buf, offset, len)) {
        this.devMigrations = ji.readInt();
      } else if (fieldEquals("devMints", buf, offset, len)) {
        this.devMints = ji.readInt();
      } else {
        ji.skip();
      }
      return true;
    }
  }
}
