package software.sava.idl.clients.spl.programmatic_signer;

import software.sava.core.accounts.ProgramDerivedAddress;
import software.sava.core.accounts.PublicKey;
import software.sava.core.accounts.meta.AccountMeta;
import software.sava.idl.clients.spl.programmatic_signer.gen.Ed25519ProgrammaticSignerPDAs;

public interface ProgrammaticSignerAccounts {

  /// The Ed25519 Programmatic Signer is deployed on devnet only.
  ProgrammaticSignerAccounts ED25519 = createAccounts("Ed255nx6SsXdu34c2k3tJV8qcitpg2CHbW1bmPNLpsDm");

  static ProgrammaticSignerAccounts createAccounts(final PublicKey program) {
    return new ProgrammaticSignerAccountsRecord(AccountMeta.createInvoked(program));
  }

  static ProgrammaticSignerAccounts createAccounts(final String program) {
    return createAccounts(PublicKey.fromBase58Encoded(program));
  }

  AccountMeta invokedProgram();

  default PublicKey program() {
    return invokedProgram().publicKey();
  }

  /// The address the program signs for once `authority` has signed an execution message that
  /// names it as a required signer.
  default ProgramDerivedAddress programmaticSigner(final PublicKey authority) {
    return Ed25519ProgrammaticSignerPDAs.programmaticSignerPDA(program(), authority);
  }
}
