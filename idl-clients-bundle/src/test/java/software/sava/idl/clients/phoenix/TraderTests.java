package software.sava.idl.clients.phoenix;

import org.junit.jupiter.api.Test;
import software.sava.core.accounts.PublicKey;
import software.sava.core.rpc.Filter;
import software.sava.idl.clients.phoenix.perpetuals.gen.types.Trader;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;
import static software.sava.core.encoding.ByteUtil.getInt32LE;

/// The program splits the trader account's eight bytes at `Trader.MAX_POSITIONS_OFFSET` into
/// `max_positions: u32` and `trader_preference_bits: u32` (`TraderHeader` in rise-public
/// `rust/accounts/src/trader/mod.rs`). Until the metadata IDL was rewritten in 2026-12 the `Trader`
/// account declared them as one `u64`, which read a trader with any preference bit set as
/// 2^32 + N, and this class recorded that gap. The IDL now declares the split; a mainnet account
/// with both halves set holds the generated reader and filter to it.
final class TraderTests {

  private static final String ADDRESS = "FajFEg2wqJdvsWZtFVbWYzw2bJ1bqwpXhTUbsSrsQCwM";

  /// Captured with `getAccountInfo` from mainnet at slot 447613095. The account was registered in
  /// `3iKV7GNv…`, whose `TraderRegisteredEvent` is in `/phoenix/market-events.txt`, with one max
  /// position and preference bit 0 set.
  private static byte[] accountData() {
    try (var in = TraderTests.class.getResourceAsStream("/phoenix/trader-" + ADDRESS + ".base64")) {
      assertNotNull(in, "fixture for " + ADDRESS + " is missing");
      return Base64.getDecoder().decode(new String(in.readAllBytes(), StandardCharsets.UTF_8).trim());
    } catch (final IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  /// The fixture is the ground truth, so this holds regardless of what the client declares: two
  /// `u32`s, both 1.
  @Test
  void theCapturedAccountHoldsTwoU32s() {
    final byte[] data = accountData();
    assertEquals(280, data.length);
    assertArrayEquals(Trader.DISCRIMINATOR.data(), Arrays.copyOf(data, 8));

    assertEquals(1, getInt32LE(data, Trader.MAX_POSITIONS_OFFSET), "max_positions");
    assertEquals(1, getInt32LE(data, Trader.MAX_POSITIONS_OFFSET + Integer.BYTES), "trader_preference_bits");
  }

  @Test
  void theRecordReadsTheTwoHalvesApart() {
    final var trader = Trader.read(PublicKey.fromBase58Encoded(ADDRESS), accountData());
    assertEquals(1L, trader.maxPositions());
    assertEquals(1L, trader.traderPreferenceBits());
  }

  /// A scan by maximum positions compares the four bytes of `max_positions` alone, so it finds a
  /// trader whatever its preference bits.
  @Test
  void theMaxPositionsFilterMatchesTradersWithPreferenceBits() {
    final byte[] data = accountData();
    final byte[] fourBytes = {1, 0, 0, 0};

    assertEquals(Filter.createMemCompFilter(Trader.MAX_POSITIONS_OFFSET, fourBytes), Trader.createMaxPositionsFilter(1L));
    assertArrayEquals(fourBytes,
        Arrays.copyOfRange(data, Trader.MAX_POSITIONS_OFFSET, Trader.MAX_POSITIONS_OFFSET + Integer.BYTES));
  }

  /// Everything around the split agrees with the registration event for this account.
  @Test
  void theFieldsAroundItReadWhatTheRegistrationEventSaid() {
    final var trader = Trader.read(PublicKey.fromBase58Encoded(ADDRESS), accountData());

    assertEquals(ADDRESS, trader.key().toBase58());
    assertEquals("8TcjkkM5wDWtPCZv36i66d4KYG5aeLhMPALc3nTYZaXP", trader.authority().toBase58());
    assertEquals(1, trader.traderPdaIndex());
    assertEquals(74, trader.traderSubaccountIndex());
  }
}
