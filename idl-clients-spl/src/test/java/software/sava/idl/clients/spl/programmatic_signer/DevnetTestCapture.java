package software.sava.idl.clients.spl.programmatic_signer;

import software.sava.core.accounts.PublicKey;
import systems.comodal.jsoniter.JsonIterator;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/// What the deployed program executed on devnet, as `tools/programmatic-signer-devnet.mjs`
/// captured it. The script's header says what a record is evidence of.
final class DevnetTestCapture {

  private static final String TRANSACTIONS = "/programmatic_signer/devnet/transactions.jsonl";

  record Account(PublicKey key, boolean signer, boolean writable) {
  }

  record Signature(PublicKey key, byte[] signature) {
  }

  /// An instruction the transaction's metadata records under the captured one. A stack height of
  /// 2 is an instruction the program invoked itself.
  record Invoked(int stackHeight, PublicKey program, List<PublicKey> accounts, byte[] data) {
  }

  record Captured(String signature,
                  int instructionIndex,
                  String kind,
                  PublicKey feePayer,
                  Set<PublicKey> sharedAccounts,
                  byte[] data,
                  List<Account> accounts,
                  byte[] message,
                  int[] header,
                  byte[] expectedNonce,
                  PublicKey nonceAuthority,
                  PublicKey nonceAccount,
                  List<Signature> authoritySignatures,
                  int[] relaySigners,
                  byte[] nextNonce,
                  List<Invoked> innerInstructions) {

    /// A transaction holds one signer flag and one writable flag per key, so an account's flags
    /// are this instruction's own only when nothing else in the transaction uses the key.
    boolean flagsAreItsOwn(final PublicKey key) {
      return !key.equals(feePayer) && !sharedAccounts.contains(key);
    }

    Set<PublicKey> relaySignerKeys() {
      return Arrays.stream(relaySigners).mapToObj(index -> accounts.get(index).key()).collect(Collectors.toSet());
    }
  }

  static List<Captured> instructions(final String kind) {
    try (final var input = DevnetTestCapture.class.getResourceAsStream(TRANSACTIONS)) {
      assertNotNull(input, TRANSACTIONS);
      return new String(input.readAllBytes(), UTF_8).lines()
          .map(DevnetTestCapture::parse)
          .filter(captured -> captured.kind().equals(kind))
          .toList();
    } catch (final IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  private static PublicKey key(final JsonIterator ji) {
    return PublicKey.fromBase58Encoded(ji.readString());
  }

  private static byte[] base64(final JsonIterator ji) {
    return Base64.getDecoder().decode(ji.readString());
  }

  private static List<PublicKey> keys(final JsonIterator ji) {
    final var keys = new ArrayList<PublicKey>();
    while (ji.readArray()) {
      keys.add(key(ji));
    }
    return keys;
  }

  private static Account account(final JsonIterator ji) {
    final var key = new PublicKey[1];
    final boolean[] flags = new boolean[2];
    ji.testObject((buf, offset, len, j) -> {
      switch (new String(buf, offset, len)) {
        case "key" -> key[0] = key(j);
        case "signer" -> flags[0] = j.readBoolean();
        case "writable" -> flags[1] = j.readBoolean();
        default -> j.skip();
      }
      return true;
    });
    return new Account(key[0], flags[0], flags[1]);
  }

  private static Signature signature(final JsonIterator ji) {
    final var key = new PublicKey[1];
    final byte[][] signature = new byte[1][];
    ji.testObject((buf, offset, len, j) -> {
      switch (new String(buf, offset, len)) {
        case "key" -> key[0] = key(j);
        case "signature" -> signature[0] = base64(j);
        default -> j.skip();
      }
      return true;
    });
    return new Signature(key[0], signature[0]);
  }

  private static Invoked invoked(final JsonIterator ji) {
    final int[] stackHeight = new int[1];
    final var program = new PublicKey[1];
    final var accounts = new ArrayList<PublicKey>();
    final byte[][] data = new byte[1][];
    ji.testObject((buf, offset, len, j) -> {
      switch (new String(buf, offset, len)) {
        case "stackHeight" -> stackHeight[0] = j.readInt();
        case "program" -> program[0] = key(j);
        case "accounts" -> accounts.addAll(keys(j));
        case "data" -> data[0] = base64(j);
        default -> j.skip();
      }
      return true;
    });
    return new Invoked(stackHeight[0], program[0], List.copyOf(accounts), data[0]);
  }

  private static final class Fields {

    private String signature;
    private int instructionIndex;
    private String kind;
    private PublicKey feePayer;
    private Set<PublicKey> sharedAccounts;
    private byte[] data;
    private final List<Account> accounts = new ArrayList<>();
    private byte[] message;
    private int[] header;
    private byte[] expectedNonce;
    private PublicKey nonceAuthority;
    private PublicKey nonceAccount;
    private final List<Signature> authoritySignatures = new ArrayList<>();
    private int[] relaySigners;
    private byte[] nextNonce;
    private final List<Invoked> innerInstructions = new ArrayList<>();
  }

  private static Captured parse(final String line) {
    final var fields = new Fields();
    JsonIterator.parse(line).testObject((buf, offset, len, ji) -> {
      switch (new String(buf, offset, len)) {
        case "signature" -> fields.signature = ji.readString();
        case "instructionIndex" -> fields.instructionIndex = ji.readInt();
        case "kind" -> fields.kind = ji.readString();
        case "feePayer" -> fields.feePayer = key(ji);
        case "sharedAccounts" -> fields.sharedAccounts = Set.copyOf(keys(ji));
        case "data" -> fields.data = base64(ji);
        case "accounts" -> {
          while (ji.readArray()) {
            fields.accounts.add(account(ji));
          }
        }
        case "message" -> fields.message = base64(ji);
        case "header" -> fields.header = ji.readIntArray();
        case "expectedNonce" -> fields.expectedNonce = key(ji).toByteArray();
        case "nonceAuthority" -> fields.nonceAuthority = key(ji);
        case "nonceAccount" -> fields.nonceAccount = key(ji);
        case "authoritySignatures" -> {
          while (ji.readArray()) {
            fields.authoritySignatures.add(signature(ji));
          }
        }
        case "relaySigners" -> fields.relaySigners = ji.readIntArray();
        case "nextNonce" -> fields.nextNonce = key(ji).toByteArray();
        case "innerInstructions" -> {
          while (ji.readArray()) {
            fields.innerInstructions.add(invoked(ji));
          }
        }
        default -> ji.skip();
      }
      return true;
    });
    assertNotNull(fields.feePayer, line);
    assertNotNull(fields.sharedAccounts, line);
    return new Captured(
        fields.signature, fields.instructionIndex, fields.kind, fields.feePayer, fields.sharedAccounts, fields.data,
        List.copyOf(fields.accounts), fields.message, fields.header, fields.expectedNonce,
        fields.nonceAuthority, fields.nonceAccount, List.copyOf(fields.authoritySignatures),
        fields.relaySigners, fields.nextNonce, List.copyOf(fields.innerInstructions)
    );
  }

  private DevnetTestCapture() {
  }
}
