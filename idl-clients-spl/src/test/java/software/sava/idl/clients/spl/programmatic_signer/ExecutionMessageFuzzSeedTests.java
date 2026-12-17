package software.sava.idl.clients.spl.programmatic_signer;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.*;

/// Holds the `executionMessage` seed corpus to the devnet capture it is cut from, one seed per
/// `Execute`. A finding is a seed beside them.
final class ExecutionMessageFuzzSeedTests {

  private static final String SEEDS = "/fuzz/executionMessage";

  private static TreeMap<String, byte[]> seeds() throws IOException, URISyntaxException {
    final var url = ExecutionMessageFuzzSeedTests.class.getResource(SEEDS);
    assertNotNull(url, SEEDS);
    final var seeds = new TreeMap<String, byte[]>();
    try (final var files = Files.list(Path.of(url.toURI()))) {
      for (final var file : files.toList()) {
        seeds.put(file.getFileName().toString(), Files.readAllBytes(file));
      }
    }
    return seeds;
  }

  @Test
  void everyMessageDevnetExecutedIsASeedTheReaderAccepts() throws Exception {
    final var seeds = seeds();
    final var executes = DevnetTestCapture.instructions("execute");
    assertEquals(51, executes.size());
    for (final var captured : executes) {
      final byte[] seed = seeds.get(captured.signature() + "." + captured.instructionIndex());
      assertArrayEquals(captured.message(), seed, captured.signature());
      // Not read, a seed would leave the harness before its comparison.
      assertDoesNotThrow(() -> ExecutionMessage.read(ProgrammaticSignerAccounts.ED25519, seed), captured.signature());
    }
  }

  @Test
  void everySeedPassesTheHarness() throws Exception {
    for (final var seed : seeds().entrySet()) {
      assertDoesNotThrow(() -> ExecutionMessageFuzz.fuzzerTestOneInput(seed.getValue()), seed.getKey());
    }
  }

  /// A finding of 2026-12-15: bytes that open 0x81 0x00, which sava reads as a legacy transaction
  /// of one signature, were read as a v1 message at its fixed offsets.
  @Test
  void aLegacyTransactionThatOpensLikeAV1MessageIsNotRead() throws Exception {
    final byte[] finding = seeds().get("legacy-framed-v1");
    assertThrows(IllegalArgumentException.class, () -> ExecutionMessage.read(ProgrammaticSignerAccounts.ED25519, finding));
  }

  @Test
  void bytesThatAreNoMessageAreNotAFinding() {
    assertDoesNotThrow(() -> ExecutionMessageFuzz.fuzzerTestOneInput(new byte[0]));
    assertDoesNotThrow(() -> ExecutionMessageFuzz.fuzzerTestOneInput(new byte[42]));
  }
}
