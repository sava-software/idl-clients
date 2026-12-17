package software.sava.idl.clients.spl.programmatic_signer;

import software.sava.core.accounts.PublicKey;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Map;

import static software.sava.idl.clients.spl.programmatic_signer.ProgrammaticSignerAccounts.ED25519;

/// The program verifies signatures over the message it rebuilds from `Execute`, so
/// [TestMessages#rebuild] must reproduce the input bytes. A [RuntimeException] while reading
/// means invalid input. Any other throwable is a finding.
///
/// Avoid Jazzer imports so the harness compiles with the regular tests.
public final class ExecutionMessageFuzz {

  public static void fuzzerTestOneInput(final byte[] data) {
    final ExecutionMessage message;
    try {
      message = ExecutionMessage.read(ED25519, data);
    } catch (final RuntimeException notAMessage) {
      return;
    }
    final var keys = new HashSet<PublicKey>();
    final var relaySigners = new HashSet<PublicKey>();
    for (final var account : message.accounts()) {
      keys.add(account.publicKey());
      if (account.signer()) {
        relaySigners.add(account.publicKey());
      }
    }
    // `Execute` names an account by its address, and the program refuses an address listed twice.
    if (keys.size() != message.accounts().size()) {
      return;
    }
    if (!Arrays.equals(data, TestMessages.rebuild(message.execute(Map.of(), relaySigners)))) {
      throw new IllegalStateException("Execute does not rebuild to the message it was built from");
    }
  }

  private ExecutionMessageFuzz() {
  }
}
