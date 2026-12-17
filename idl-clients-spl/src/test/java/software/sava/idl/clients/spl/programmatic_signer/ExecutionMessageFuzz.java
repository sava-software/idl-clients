package software.sava.idl.clients.spl.programmatic_signer;

import software.sava.core.accounts.PublicKey;
import software.sava.core.accounts.meta.AccountMeta;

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

    // A signer reviews the accounts and instructions that read shows, so they must be the signed bytes'.
    final var accounts = message.accounts();
    final int numSigners = data[1] & 0xFF;
    final int numWritableSigners = numSigners - (data[2] & 0xFF);
    final int numWritable = accounts.size() - (data[3] & 0xFF);
    for (int i = 0; i < accounts.size(); ++i) {
      final var account = accounts.get(i);
      final boolean signer = i < numSigners;
      final boolean write = signer ? i < numWritableSigners : i < numWritable;
      if (account.signer() != signer || account.write() != write) {
        throw new IllegalStateException("read shows a role other than the header's for account " + i);
      }
    }
    final var addresses = accounts.stream().map(AccountMeta::publicKey).toList();
    final var instructions = message.instructions().stream().map(instruction -> new TestMessages.Compiled(
        addresses.indexOf(instruction.programId().publicKey()),
        instruction.copyData(),
        instruction.accounts().stream().mapToInt(account -> addresses.indexOf(account.publicKey())).toArray()
    )).toArray(TestMessages.Compiled[]::new);
    final byte[] shown = TestMessages.message(
        data[1], data[2], data[3], message.expectedNonce(), addresses, instructions
    );
    if (!Arrays.equals(data, shown)) {
      throw new IllegalStateException("read shows a message other than the one that was signed");
    }
  }

  private ExecutionMessageFuzz() {
  }
}
