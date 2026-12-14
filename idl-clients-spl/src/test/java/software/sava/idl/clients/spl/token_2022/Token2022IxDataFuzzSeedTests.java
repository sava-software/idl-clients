package software.sava.idl.clients.spl.token_2022;

import org.junit.jupiter.api.Test;
import software.sava.idl.clients.core.gen.SerDe;
import software.sava.idl.clients.spl.token_2022.gen.Token2022Program.InitializeMetadataPointerIxData;
import software.sava.idl.clients.spl.token_2022.gen.Token2022Program.InitializeTokenMetadataIxData;
import software.sava.idl.clients.spl.token_2022.gen.Token2022Program.InitializeTransferHookIxData;
import software.sava.idl.clients.spl.token_2022.gen.Token2022Program.UpdateMetadataPointerIxData;
import software.sava.idl.clients.spl.token_2022.gen.Token2022Program.UpdateTokenMetadataFieldIxData;
import software.sava.idl.clients.spl.token_2022.gen.Token2022Program.UpdateTransferHookIxData;
import software.sava.idl.clients.spl.token_2022.gen.types.TokenMetadataField;

import java.io.IOException;
import java.util.Arrays;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

/// Holds each named `token2022IxData` fuzz seed to the instruction it is named for.
///
/// A seed's first byte indexes the reader table of [Token2022IxDataFuzz], so a table that gains
/// or loses an entry ahead of a seed's reader hands that seed's payload to another
/// instruction's reader. The harness tolerates the rejection that follows, and the seed replay
/// with it, so nothing else says that a seed has stopped reaching the reader it was cut for.
final class Token2022IxDataFuzzSeedTests {

  @Test
  void seedsDecodeAsTheInstructionTheyAreNamedFor() throws IOException {
    assertSeed("initialize-transfer-hook", InitializeTransferHookIxData.class);
    assertSeed("update-transfer-hook", UpdateTransferHookIxData.class);
    assertSeed("initialize-metadata-pointer", InitializeMetadataPointerIxData.class);
    assertSeed("update-metadata-pointer", UpdateMetadataPointerIxData.class);
    assertSeed("initialize-token-metadata", InitializeTokenMetadataIxData.class);
    // the two shapes of one instruction: a field that carries nothing, and one that carries its own string
    final var symbol = assertSeed("update-token-metadata-field-symbol", UpdateTokenMetadataFieldIxData.class);
    assertInstanceOf(TokenMetadataField.symbol.class, symbol.field());
    final var key = assertSeed("update-token-metadata-field-key", UpdateTokenMetadataFieldIxData.class);
    assertEquals("stage2", assertInstanceOf(TokenMetadataField.key.class, key.field())._val());
  }

  private static <T extends SerDe> T assertSeed(final String name, final Class<T> instruction) throws IOException {
    final byte[] seed;
    try (final var in = Objects.requireNonNull(
        Token2022IxDataFuzzSeedTests.class.getResourceAsStream("/fuzz/token2022IxData/" + name), name)) {
      seed = in.readAllBytes();
    }
    final var decoded = Token2022IxDataFuzz.decode(seed);
    assertEquals(instruction, decoded.getClass(), name + " reaches another instruction's reader");
    final byte[] written = new byte[decoded.l()];
    assertEquals(written.length, decoded.write(written, 0), name);
    assertArrayEquals(Arrays.copyOfRange(seed, 1, seed.length), written,
                      name + " does not write back the payload it was read from");
    return instruction.cast(decoded);
  }
}
