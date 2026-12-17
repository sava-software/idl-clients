package software.sava.idl.clients.spl.programmatic_signer;

import org.junit.jupiter.api.Test;
import software.sava.core.accounts.PublicKey;
import software.sava.core.accounts.meta.AccountMeta;
import software.sava.core.tx.Instruction;
import software.sava.idl.clients.spl.programmatic_signer.TestMessages.Compiled;

import java.io.ByteArrayOutputStream;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static software.sava.idl.clients.spl.programmatic_signer.ProgrammaticSignerAccounts.ED25519;
import static software.sava.idl.clients.spl.programmatic_signer.TestMessages.key;
import static software.sava.idl.clients.spl.programmatic_signer.TestMessages.message;

/// `Execute` as `process_execute` and `verify_signers` require it
/// (`core/src/processor/execute.rs` of solana-program/programmatic-signer at aabffedc).
final class ExecuteTests {

  private static final PublicKey PROGRAM = ED25519.program();
  /// A devnet authority and its programmatic signer, as ProgrammaticSignerGeneratedClientTests pins them.
  private static final PublicKey COLD_KEY = PublicKey.fromBase58Encoded("CoLdbXsasikBa1rB1ynf4GcGzuH2521vPGiwxnr2Z6D5");
  private static final PublicKey PROGRAMMATIC_SIGNER = PublicKey.fromBase58Encoded("9ZFa5G57tEe3hAgbvtpS43gJqqn1xm56uWNgVK1PY8SW");
  private static final PublicKey NONCE_ACCOUNT = key(2);
  private static final PublicKey DESTINATION = key(3);
  private static final PublicKey OTHER_PROGRAM = key(4);
  private static final PublicKey COSIGNER = key(5);
  private static final byte[] NONCE = key(9).toByteArray();

  private static byte[] signature(final int fill) {
    final byte[] signature = new byte[64];
    Arrays.fill(signature, (byte) fill);
    return signature;
  }

  private static byte[] concat(final byte[]... parts) {
    final var out = new ByteArrayOutputStream();
    for (final byte[] part : parts) {
      out.writeBytes(part);
    }
    return out.toByteArray();
  }

  /// The data upstream wrote out by hand in `clients/js/test/resolvers.test.ts`
  /// ("matches the Rust Execute wire format including ShortU16 lengths"): a 130-byte instruction
  /// takes a two-byte length. Execute's data holds no address, so the message here has seven of
  /// its own under the header and instructions of that test.
  @Test
  void executesDataIsUpstreamsLiteral() {
    final byte[] largeData = new byte[130];
    Arrays.fill(largeData, (byte) 0xAB);
    final var message = ExecutionMessage.read(ED25519, message(
            2, 1, 2, NONCE,
            List.of(PROGRAMMATIC_SIGNER, COLD_KEY, NONCE_ACCOUNT, OTHER_PROGRAM, DESTINATION, key(6), PROGRAM),
            new Compiled(6, new byte[]{4}, 0, 2),
            new Compiled(3, largeData, 0, 4)
        )
    );

    final var execute = message.execute(Map.of(COLD_KEY, signature(9)), Set.of(COLD_KEY));

    assertArrayEquals(
        concat(
            new byte[]{3, 1, 1}, signature(9),
            new byte[]{1, 1, 2, 1, 2}, NONCE,
            new byte[]{2, 6, 2, 0, 2, 1, 4, 3, 2, 0, 4, (byte) 0x82, 0x01}, largeData
        ),
        execute.copyData()
    );
  }

  /// A cold key and its programmatic signer, which is the nonce authority and pays a transfer.
  private static ExecutionMessage coldTransfer() {
    return ExecutionMessage.read(ED25519, message(
            2, 1, 2, NONCE,
            List.of(PROGRAMMATIC_SIGNER, COLD_KEY, NONCE_ACCOUNT, DESTINATION, PROGRAM, OTHER_PROGRAM),
            new Compiled(4, new byte[]{4}, 0, 2),
            new Compiled(5, new byte[]{7}, 0, 3)
        )
    );
  }

  /// The roles are the message's own. What the program passes on is narrower: a signer its
  /// signature over the message covers does not sign `Execute`.
  @Test
  void thePayloadCarriesTheMessagesRoles() {
    final var message = ExecutionMessage.read(ED25519, message(
            2, 1, 3, NONCE,
            List.of(PROGRAMMATIC_SIGNER, COLD_KEY, NONCE_ACCOUNT, DESTINATION, key(6), PROGRAM, OTHER_PROGRAM),
            new Compiled(5, new byte[]{4}, 0, 2),
            new Compiled(6, new byte[]{7}, 3, 1, 0)
        )
    );
    assertEquals(
        List.of(
            AccountMeta.createMeta(DESTINATION, true, false),
            AccountMeta.createMeta(COLD_KEY, false, true),
            AccountMeta.createMeta(PROGRAMMATIC_SIGNER, true, true)
        ),
        message.payload().getLast().accounts()
    );
    final var execute = message.execute(Map.of(COLD_KEY, signature(1)), Set.of());
    assertEquals(List.of(true, false, true, true, false, false, false), writable(execute));
    assertTrue(execute.accounts().stream().noneMatch(AccountMeta::signer));
  }

  @Test
  void theAssembledMessageIsTheOneDevnetVerified() {
    final var captured = DevnetTestCapture.instructions("execute").stream()
        .filter(landed -> landed.signature().startsWith("4Dj8HaMJ1KWvXDPkri7cUBB9"))
        .findFirst().orElseThrow();
    assertArrayEquals(
        captured.message(),
        message(
            2, 1, 2,
            PublicKey.fromBase58Encoded("4Vxjr9iJqFPZWeaYJEkh1vndsr4wQJVFEEQ2A3MTwyYp").toByteArray(),
            captured.accounts().stream().map(DevnetTestCapture.Account::key).toList(),
            new Compiled(4, new byte[]{4}, 0, 2),
            new Compiled(5, new byte[]{2, 0, 0, 0, 0, (byte) 0xCA, (byte) 0x9A, 0x3B, 0, 0, 0, 0}, 0, 3)
        )
    );
  }

  /// A key outside the message has no index for `Execute` to carry.
  @Test
  void aSignerOutsideTheMessageIsRefused() {
    final var message = coldTransfer();
    final var refusal = "Signers that are not accounts of the message: [" + COSIGNER.toBase58() + "].";
    final var besideASignature = assertThrows(IllegalArgumentException.class, () -> message.execute(Map.of(COLD_KEY, signature(1), COSIGNER, signature(2)), Set.of()));
    assertEquals(refusal, besideASignature.getMessage());
    final var asARelaySigner = assertThrows(IllegalArgumentException.class, () -> message.execute(Map.of(COLD_KEY, signature(1)), Set.of(COSIGNER)));
    assertEquals(refusal, asARelaySigner.getMessage());
    final var asTheOnlySignature = assertThrows(IllegalArgumentException.class, () -> message.execute(Map.of(COSIGNER, signature(2)), Set.of(COLD_KEY)));
    assertEquals(refusal, asTheOnlySignature.getMessage());
  }

  @Test
  void executeWritesLengthsAsShortU16() {
    for (final var lengthAndEncoding : List.of(
        Map.entry(127, new byte[]{0x7F}),
        Map.entry(128, new byte[]{(byte) 0x80, 0x01}),
        Map.entry(16_383, new byte[]{(byte) 0xFF, 0x7F}),
        Map.entry(16_384, new byte[]{(byte) 0x80, (byte) 0x80, 0x01}),
        Map.entry(0xFFFF, new byte[]{(byte) 0xFF, (byte) 0xFF, 0x03})
    )) {
      final byte[] data = new byte[lengthAndEncoding.getKey()];
      Arrays.fill(data, (byte) 0x5A);
      final var message = ExecutionMessage.read(ED25519, message(
              1, 0, 2, NONCE,
              List.of(key(1), NONCE_ACCOUNT, PROGRAM, OTHER_PROGRAM),
              new Compiled(2, new byte[]{4}, 0, 1),
              new Compiled(3, data)
          )
      );
      final var execute = message.execute(Map.of(), Set.of(key(1)));
      assertArrayEquals(
          concat(new byte[]{3, 0, 1, 0, 1, 0, 2}, NONCE, new byte[]{2, 2, 2, 0, 1, 1, 4, 3, 0}, lengthAndEncoding.getValue(), data),
          execute.copyData()
      );
      assertArrayEquals(message.message(), TestMessages.rebuild(execute));
    }
  }

  @Test
  void aRelaySignerSignsExecuteAndMaySignTheMessageToo() {
    final var message = coldTransfer();
    final var execute = message.execute(Map.of(COLD_KEY, signature(1)), Set.of(COLD_KEY));
    assertEquals(
        List.of(false, true, false, false, false, false),
        execute.accounts().stream().map(AccountMeta::signer).toList()
    );
    assertArrayEquals(new byte[]{1, 1}, Arrays.copyOfRange(execute.copyData(), 2 + 65, 2 + 65 + 2));

    // One `Execute`'s relay signers are its own: the next from the same message has none.
    assertTrue(
        message.execute(Map.of(COLD_KEY, signature(1)), Set.of()).accounts().stream().noneMatch(AccountMeta::signer)
    );
  }

  @Test
  void signaturesAndRelaySignersAreWrittenInAccountOrder() {
    final var first = key(1);
    final var message = ExecutionMessage.read(ED25519, message(
            3, 0, 1, NONCE,
            List.of(first, COSIGNER, key(6), NONCE_ACCOUNT, PROGRAM),
            new Compiled(4, new byte[]{4}, 0, 3)
        )
    );
    final var signatures = new LinkedHashMap<PublicKey, byte[]>();
    signatures.put(key(6), signature(6));
    signatures.put(COSIGNER, signature(5));
    signatures.put(first, signature(1));
    final var relaySigners = new LinkedHashSet<PublicKey>(List.of(key(6), first));

    final byte[] data = message.execute(signatures, relaySigners).copyData();

    assertArrayEquals(
        concat(
            new byte[]{3, 3, 0}, signature(1), new byte[]{1}, signature(5), new byte[]{2}, signature(6),
            new byte[]{2, 0, 2, 3, 0, 1}, NONCE,
            new byte[]{1, 4, 2, 0, 3, 1, 4}
        ),
        data
    );
  }

  private static List<Boolean> writable(final Instruction execute) {
    return execute.accounts().stream().map(AccountMeta::write).toList();
  }

  /// A signer the message lists first and uses nowhere stays read-only.
  @Test
  void executeWritesTheNonceAccountAndThePayloadsWritableAccounts() {
    final var authority = key(1);
    final var unused = key(7);
    final var readOnly = key(8);
    final var keys = List.of(unused, authority, NONCE_ACCOUNT, DESTINATION, key(6), readOnly, PROGRAM, OTHER_PROGRAM);
    final var consume = new Compiled(6, new byte[]{4}, 1, 2);
    final var relaySigners = Set.of(unused, authority);

    final var cancellation = ExecutionMessage.read(ED25519, message(2, 0, 3, NONCE, keys, consume));
    assertEquals(
        List.of(false, false, true, false, false, false, false, false),
        writable(cancellation.execute(Map.of(), relaySigners))
    );

    final var payload = ExecutionMessage.read(ED25519, message(
            2, 0, 3, NONCE, keys, consume, new Compiled(7, new byte[]{7}, 1, 3, 5, 7)
        )
    );
    assertEquals(
        List.of(false, true, true, true, false, false, false, false),
        writable(payload.execute(Map.of(), relaySigners))
    );
  }

  /// solana-message's `is_maybe_writable` strips writability from invoked programs, including
  /// the program of `ConsumeNonce`, unless the message lists the upgradeable loader.
  @Test
  void aProgramTheMessageInvokesIsWritableOnlyBesideTheUpgradeableLoader() {
    final var authority = key(1);
    final var another = key(8);
    final var loader = PublicKey.fromBase58Encoded("BPFLoaderUpgradeab1e11111111111111111111111");
    final var consume = new Compiled(3, new byte[]{4}, 0, 1);
    // The payload invokes the other program and names both programs as writable accounts.
    final var naming = new Compiled(2, new byte[]{7}, 0, 2, 3);

    final var demoted = ExecutionMessage.read(ED25519, message(
            1, 0, 1, NONCE, List.of(authority, NONCE_ACCOUNT, OTHER_PROGRAM, PROGRAM, another), consume, naming
        )
    );
    assertEquals(List.of(true, true, false, false, false), writable(demoted.execute(Map.of(), Set.of(authority))));
    assertEquals(List.of(true, true, true), demoted.payload().getFirst().accounts().stream().map(AccountMeta::write).toList());

    final var besideTheLoader = ExecutionMessage.read(ED25519, message(
            1, 0, 1, NONCE, List.of(authority, NONCE_ACCOUNT, OTHER_PROGRAM, PROGRAM, loader), consume, naming
        )
    );
    assertEquals(List.of(true, true, true, true, false), writable(besideTheLoader.execute(Map.of(), Set.of(authority))));

    // A writable account that no instruction invokes keeps its flag.
    final var invokingAnother = ExecutionMessage.read(ED25519, message(
            1, 0, 1, NONCE, List.of(authority, NONCE_ACCOUNT, OTHER_PROGRAM, PROGRAM, another),
            consume, new Compiled(4, new byte[]{7}, 0, 2)
        )
    );
    assertEquals(List.of(true, true, true, false, false), writable(invokingAnother.execute(Map.of(), Set.of(authority))));
  }

  /// 128 accounts take a two-byte count in `Execute`.
  @Test
  void executeRebuildsToTheMessage() {
    final byte[] data = new byte[300];
    for (int i = 0; i < data.length; ++i) {
      data[i] = (byte) (i * 31);
    }
    final int[] manyAccounts = new int[128];
    Arrays.setAll(manyAccounts, i -> i % 4);
    final byte[] bytes = message(
        2, 1, 2, NONCE,
        List.of(PROGRAMMATIC_SIGNER, COLD_KEY, NONCE_ACCOUNT, DESTINATION, PROGRAM, OTHER_PROGRAM),
        new Compiled(4, new byte[]{4}, 0, 2),
        new Compiled(5, data, 3, 0, 3),
        new Compiled(5, new byte[]{7}, manyAccounts),
        new Compiled(5, new byte[]{9}, 1)
    );
    final var message = ExecutionMessage.read(ED25519, bytes);
    assertSame(bytes, message.message());
    final var payload = message.payload();
    assertEquals(
        List.of(DESTINATION, PROGRAMMATIC_SIGNER, DESTINATION),
        payload.getFirst().accounts().stream().map(AccountMeta::publicKey).toList()
    );
    assertArrayEquals(data, payload.getFirst().copyData());
    assertArrayEquals(new byte[]{9}, payload.getLast().copyData());
    assertArrayEquals(bytes, TestMessages.rebuild(message.execute(Map.of(COLD_KEY, signature(1)), Set.of())));
  }

  /// The program rebuilds a v1 message without configuration values from `Execute` and nothing
  /// else, so a signature or a next nonce over other bytes would be for a message it never sees.
  @Test
  void bytesTheProgramWouldNotRebuildAreRefused() {
    final byte[] bytes = coldTransfer().message();
    assertThrows(IllegalArgumentException.class, () -> ExecutionMessage.read(ED25519, Arrays.copyOf(bytes, bytes.length + 1)));
    assertThrows(IllegalArgumentException.class, () -> ExecutionMessage.read(ED25519, Arrays.copyOf(bytes, bytes.length - 1)));
    for (int maskByte = 4; maskByte < 8; ++maskByte) {
      final byte[] configured = bytes.clone();
      configured[maskByte] = 1;
      assertThrows(IllegalArgumentException.class, () -> ExecutionMessage.read(ED25519, configured));
    }
    final byte[] versionZero = bytes.clone();
    versionZero[0] = (byte) 0x80;
    assertThrows(IllegalArgumentException.class, () -> ExecutionMessage.read(ED25519, versionZero));
    final byte[] noSigner = bytes.clone();
    noSigner[1] = 0;
    assertThrows(IllegalArgumentException.class, () -> ExecutionMessage.read(ED25519, noSigner));
  }

  /// Only the first instruction distinguishes an execution message from a v1 transaction.
  /// A validator can land the latter once signed.
  @Test
  void aTransactionIsNotAnExecutionMessage() {
    final var keys = List.of(COLD_KEY, NONCE_ACCOUNT, DESTINATION, PROGRAM, OTHER_PROGRAM);
    for (final var first : List.of(
        new Compiled(4, new byte[]{2, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0, 0}, 0, 2),
        new Compiled(4, new byte[]{4}, 0, 1),
        new Compiled(3, new byte[]{2}, 0, 1, 2),
        new Compiled(3, new byte[]{4, 0}, 0, 1),
        new Compiled(3, new byte[]{}, 0, 1)
    )) {
      assertThrows(IllegalArgumentException.class, () -> ExecutionMessage.read(ED25519, message(1, 0, 2, NONCE, keys, first)));
    }
    assertEquals(COLD_KEY, ExecutionMessage.read(ED25519, message(1, 0, 2, NONCE, keys, new Compiled(3, new byte[]{4}, 0, 1))).nonceAuthority());
  }
}
