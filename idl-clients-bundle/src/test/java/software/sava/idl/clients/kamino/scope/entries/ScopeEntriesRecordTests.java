package software.sava.idl.clients.kamino.scope.entries;

import org.junit.jupiter.api.Test;
import software.sava.core.accounts.PublicKey;
import software.sava.core.encoding.ByteUtil;
import software.sava.idl.clients.kamino.KaminoAccounts;
import software.sava.idl.clients.kamino.lend.gen.types.*;
import software.sava.idl.clients.kamino.scope.gen.types.*;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/// Price-chain resolution over a parsed entry set, plus the price scaling
/// helpers. Resolving a chain wrong yields a wrong price chain, not a failure.
final class ScopeEntriesRecordTests {

  private static final int SLOTS = OracleMappings.PRICE_INFO_ACCOUNTS_LEN; // 512
  private static final int CHAIN_END = 0xFFFF;

  private static PublicKey key(final int fill) {
    final byte[] publicKey = new byte[PublicKey.PUBLIC_KEY_LENGTH];
    Arrays.fill(publicKey, (byte) fill);
    return PublicKey.createPubKey(publicKey);
  }

  private static ScopeEntries entries() {
    final var scopeEntries = new ScopeEntry[SLOTS];
    for (int i = 0; i < 8; ++i) {
      scopeEntries[i] = FixedPrice.createEntry(i, 100L + i, 2);
    }
    return entriesRecord(key(1), 42L, scopeEntries);
  }

  /// A price chain is a list of slot indices, and slot N is a different token in a
  /// different feed — so resolving a reserve's chain against the wrong feed's entries
  /// yields a plausible wrong price rather than an error. `ScopeConfiguration.priceFeed`
  /// names the feed's *prices* account (klend compares it against `scope_prices`, not
  /// against the mappings account), so entries that were told which feed they came from
  /// can tell the two apart.
  @Test
  void chainsRefuseAReserveFromADifferentFeed() {
    final var prices = key(0x50);
    final var scopeEntries = new ScopeEntry[SLOTS];
    for (int i = 0; i < 8; ++i) {
      scopeEntries[i] = FixedPrice.createEntry(i, 100L + i, 2);
    }
    final var bound = entriesRecord(key(1), prices, 42L, scopeEntries);
    final int[] chain = {0, CHAIN_END, CHAIN_END, CHAIN_END};
    final int[] noTwap = {CHAIN_END, CHAIN_END, CHAIN_END, CHAIN_END};

    // same feed: resolves
    assertNotNull(bound.readPriceChains(key(9), new ScopeConfiguration(prices, chain, noTwap)));

    // a different feed: refused, naming both
    final var otherFeed = key(0x51);
    final var ex = assertThrows(IllegalArgumentException.class,
        () -> bound.readPriceChains(key(9), new ScopeConfiguration(otherFeed, chain, noTwap))
    );
    assertTrue(ex.getMessage().contains(otherFeed.toBase58()), ex.getMessage());
    assertTrue(ex.getMessage().contains(prices.toBase58()), ex.getMessage());

    // scope pricing disabled: there is no chain to hand back, and a disabled config can
    // keep stale indices, which resolving would turn into a price
    assertNull(bound.readPriceChains(key(9), new ScopeConfiguration(PublicKey.NONE, chain, noTwap)));
    assertNull(bound.readPriceChains(key(9), new ScopeConfiguration(KaminoAccounts.NULL_KEY, chain, noTwap)));
    assertNull(entries().readPriceChains(key(9), new ScopeConfiguration(PublicKey.NONE, chain, noTwap)));

    // and entries parsed without a feed cannot make the check at all
    assertNotNull(entries().readPriceChains(key(9), new ScopeConfiguration(otherFeed, chain, noTwap)));
  }

  @Test
  void chainsResolveAndTrimAtTheTerminator() {
    final var priceChains = entries().readPriceChains(
        key(9),
        new ScopeConfiguration(key(2), new int[]{3, 1, CHAIN_END, CHAIN_END}, new int[]{5, CHAIN_END, CHAIN_END, CHAIN_END})
    );

    assertNotNull(priceChains);
    final var priceChain = priceChains.priceChain();
    assertEquals(2, priceChain.length, "trimmed at the first terminator");
    // resolved in chain order, not index order
    assertEquals(3, ((FixedPrice) priceChain[0]).index());
    assertEquals(1, ((FixedPrice) priceChain[1]).index());

    final var twapChain = priceChains.twapChain();
    assertEquals(1, twapChain.length);
    assertEquals(5, ((FixedPrice) twapChain[0]).index());
  }

  @Test
  void fullChainIsNotTrimmed() {
    final var priceChains = entries().readPriceChains(
        key(9),
        new ScopeConfiguration(key(2), new int[]{0, 1, 2, 3}, new int[]{CHAIN_END, CHAIN_END, CHAIN_END, CHAIN_END})
    );

    assertEquals(4, priceChains.priceChain().length);
    assertEquals(0, priceChains.twapChain().length);
  }

  /// The chains klend's `ScopeConfiguration::is_chain_valid` refuses.
  private static final List<int[]> REFUSED_CHAINS = List.of(
      new int[]{CHAIN_END, CHAIN_END, CHAIN_END, CHAIN_END},
      new int[]{0, 0, 0, 0},
      // only 65535 is padding: any other index past the mappings refuses the whole chain
      new int[]{3, 1, SLOTS, SLOTS},
      new int[]{3, 1, SLOTS, CHAIN_END},
      new int[]{3, 1, CHAIN_END - 1, CHAIN_END},
      new int[]{SLOTS, CHAIN_END, CHAIN_END, CHAIN_END},
      new int[]{0, 1, 2, SLOTS},
      // nothing follows the padding
      new int[]{3, CHAIN_END, 1, CHAIN_END},
      new int[]{3, CHAIN_END, CHAIN_END, 0},
      new int[]{CHAIN_END, 3, 1, CHAIN_END}
  );

  /// klend treats a reserve whose price chain it refuses as one with no feed at all, so a
  /// valid TWAP chain beside it prices nothing either.
  @Test
  void aRefusedPriceChainResolvesToNull() {
    final int[] twapChain = {5, CHAIN_END, CHAIN_END, CHAIN_END};
    for (final int[] priceChain : REFUSED_CHAINS) {
      assertNull(
          entries().readPriceChains(key(9), new ScopeConfiguration(key(2), priceChain, twapChain)),
          () -> Arrays.toString(priceChain)
      );
    }
  }

  /// A refused TWAP chain is no TWAP; the price chain beside it still resolves.
  @Test
  void aRefusedTwapChainResolvesToEmpty() {
    final int[] priceChain = {3, CHAIN_END, CHAIN_END, CHAIN_END};
    for (final int[] twapChain : REFUSED_CHAINS) {
      final var priceChains = entries().readPriceChains(key(9), new ScopeConfiguration(key(2), priceChain, twapChain));
      assertNotNull(priceChains, () -> Arrays.toString(twapChain));
      assertEquals(1, priceChains.priceChain().length, () -> Arrays.toString(twapChain));
      assertEquals(0, priceChains.twapChain().length, () -> Arrays.toString(twapChain));
    }
  }

  /// The first and last slots are ordinary indices: only four zeros read as an unset chain.
  @Test
  void theFirstAndLastSlotsResolve() {
    final var scopeEntries = new ScopeEntry[SLOTS];
    scopeEntries[0] = FixedPrice.createEntry(0, 100L, 2);
    scopeEntries[SLOTS - 1] = FixedPrice.createEntry(SLOTS - 1, 200L, 2);
    final var priceChains = entriesRecord(key(1), 42L, scopeEntries).readPriceChains(
        key(9),
        new ScopeConfiguration(key(2), new int[]{0, CHAIN_END, CHAIN_END, CHAIN_END}, new int[]{0, 0, 0, SLOTS - 1})
    );

    assertArrayEquals(new ScopeEntry[]{scopeEntries[0]}, priceChains.priceChain());
    assertArrayEquals(
        new ScopeEntry[]{scopeEntries[0], scopeEntries[0], scopeEntries[0], scopeEntries[SLOTS - 1]},
        priceChains.twapChain()
    );
  }

  /// A chain index inside the capacity must resolve to a parsed entry; a hole
  /// is an inconsistency between the mappings and the configuration.
  @Test
  void chainPointingAtAMissingEntryThrows() {
    assertThrows(IllegalStateException.class, () -> entries().readPriceChains(
            key(9),
            new ScopeConfiguration(key(2), new int[]{100, CHAIN_END, CHAIN_END, CHAIN_END}, new int[]{CHAIN_END, CHAIN_END, CHAIN_END, CHAIN_END})
        )
    );
  }

  /// The none-mint sentinels mean "no scope configuration" — null, not an
  /// empty chain.
  @Test
  void noneMintsResolveToNull() {
    final var config = new ScopeConfiguration(key(2), new int[]{0, CHAIN_END, CHAIN_END, CHAIN_END}, new int[]{CHAIN_END, CHAIN_END, CHAIN_END, CHAIN_END});
    assertNull(entries().readPriceChains(PublicKey.NONE, config));
    assertNull(entries().readPriceChains(KaminoAccounts.NULL_KEY, config));
    // a real mint resolves
    assertNotNull(entries().readPriceChains(key(9), config));
  }

  @Test
  void oracleEntriesFiltersByTypeAndAccount() {
    final var oracle = key(5);
    final var scopeEntries = new ScopeEntry[]{
        new Securitize(0, oracle, java.util.Set.of(), null, java.util.OptionalInt.empty()),
        new Securitize(1, key(6), java.util.Set.of(), null, java.util.OptionalInt.empty()),
        new RedStone(2, oracle, java.util.Set.of()),
        // not an OracleEntry at all: must be filtered, not crash the stream
        new Unused(3),
        new Securitize(4, oracle, java.util.Set.of(), null, java.util.OptionalInt.empty())
    };
    final var record = entriesRecord(key(1), 42L, scopeEntries);

    final var matches = record.oracleEntries(oracle, OracleType.Securitize);
    assertEquals(
        List.of(scopeEntries[0], scopeEntries[4]),
        matches,
        "same oracle AND same type only"
    );
    assertEquals(List.of(scopeEntries[2]), record.oracleEntries(oracle, OracleType.RedStone));
    assertEquals(List.of(), record.oracleEntries(key(7), OracleType.Securitize));

    assertEquals(5, record.numEntries());
    assertSame(scopeEntries[3], record.scopeEntry(3));
    assertEquals(key(1), record.pubKey());
    assertEquals(42L, record.slot());
  }

  // ---------------------------------------------------------------------------
  // Price scaling
  // ---------------------------------------------------------------------------

  @Test
  void scaleScopePriceFromDatedPrice() {
    final var scaled = ScopeReader.scaleScopePrice(
        new DatedPrice(new Price(1234500L, 4L), 0L, 0L, new byte[DatedPrice.GENERIC_DATA_LEN]));
    assertEquals(0, new BigDecimal("123.45").compareTo(scaled));

    // the value is a u64: the sign bit is magnitude, not a negative price
    final var unsigned = ScopeReader.scaleScopePrice(
        new DatedPrice(new Price(-1L, 0L), 0L, 0L, new byte[DatedPrice.GENERIC_DATA_LEN]));
    assertEquals(new BigDecimal("18446744073709551615"), unsigned);
    assertTrue(unsigned.signum() > 0);
  }

  @Test
  void scaleScopePriceFromRawAccountData() {
    // an OraclePrices account with two dated prices; read the second by index
    final byte[] data = new byte[OraclePrices.PRICES_OFFSET + (DatedPrice.BYTES * 2)];
    final int secondOffset = OraclePrices.PRICES_OFFSET + DatedPrice.BYTES;
    ByteUtil.putInt64LE(data, secondOffset, 987_650L); // value
    ByteUtil.putInt64LE(data, secondOffset + Long.BYTES, 4L); // exp

    assertEquals(0, new BigDecimal("98.765").compareTo(ScopeReader.scaleScopePrice(data, 1)));

    // a zero value is ZERO itself
    assertSame(BigDecimal.ZERO, ScopeReader.scaleScopePrice(data, 0));

    // u64 magnitude on the raw path too
    ByteUtil.putInt64LE(data, OraclePrices.PRICES_OFFSET, -1L);
    ByteUtil.putInt64LE(data, OraclePrices.PRICES_OFFSET + Long.BYTES, 0L);
    assertEquals(new BigDecimal("18446744073709551615"), ScopeReader.scaleScopePrice(data, 0));
  }

  /// The exponent is a u64 as well. Past what a decimal's scale holds, each overload refuses it,
  /// whatever the value: with its top bit set it is not a negative exponent, which would multiply
  /// the value, and past 32 bits it is not its low half.
  @Test
  void scaleScopePriceRefusesAnExponentPastADecimalsScale() {
    final var widest = new BigDecimal(BigInteger.valueOf(5), Integer.MAX_VALUE);
    assertEquals(widest, ScopeReader.scaleScopePrice(datedPrice(5L, Integer.MAX_VALUE)));
    assertEquals(widest, ScopeReader.scaleScopePrice(oraclePrices(5L, Integer.MAX_VALUE), 0));

    for (final long exp : new long[]{1L << 31, 1L << 32, (1L << 32) + 4, -1L}) {
      for (final long value : new long[]{5L, 0L}) {
        final var price = value + " e-" + Long.toUnsignedString(exp);
        assertThrows(ArithmeticException.class, () -> ScopeReader.scaleScopePrice(datedPrice(value, exp)), price);
        assertThrows(ArithmeticException.class, () -> ScopeReader.scaleScopePrice(oraclePrices(value, exp), 0), price);
      }
    }
  }

  private static DatedPrice datedPrice(final long value, final long exp) {
    return new DatedPrice(new Price(value, exp), 0L, 0L, new byte[DatedPrice.GENERIC_DATA_LEN]);
  }

  /// An OraclePrices account whose first dated price is `value` and `exp`.
  private static byte[] oraclePrices(final long value, final long exp) {
    final byte[] data = new byte[OraclePrices.PRICES_OFFSET + DatedPrice.BYTES];
    ByteUtil.putInt64LE(data, OraclePrices.PRICES_OFFSET, value);
    ByteUtil.putInt64LE(data, OraclePrices.PRICES_OFFSET + Long.BYTES, exp);
    return data;
  }

  /// The `Reserve` overload reads exactly two paths out of a fetched reserve —
  /// the liquidity mint and the token info's scope configuration — and must
  /// agree with the explicit two-arg call on both, including the null-mint
  /// sentinel short-circuit.
  @Test
  void reserveOverloadReadsTheMintAndScopeConfiguration() {
    final var mint = key(9);
    final var scopeConfig = new ScopeConfiguration(
        key(2), new int[]{3, 1, CHAIN_END, CHAIN_END}, new int[]{5, CHAIN_END, CHAIN_END, CHAIN_END});
    final var entries = entries();

    final var fromReserve = entries.readPriceChains(reserve(mint, scopeConfig));
    final var explicit = entries.readPriceChains(mint, scopeConfig);
    assertNotNull(fromReserve);
    assertArrayEquals(explicit.priceChain(), fromReserve.priceChain());
    assertArrayEquals(explicit.twapChain(), fromReserve.twapChain());

    // the null-mint sentinels short-circuit through the reserve path too
    assertNull(entries.readPriceChains(reserve(PublicKey.NONE, scopeConfig)));
    assertNull(entries.readPriceChains(reserve(KaminoAccounts.NULL_KEY, scopeConfig)));
  }

  /// Only the two paths the overload reads are populated; a generated record
  /// accepts null/zero for everything else.
  private static Reserve reserve(final PublicKey mint, final ScopeConfiguration scopeConfiguration) {
    final var liquidity = new ReserveLiquidity(
        mint, null, null, 0, null, null, 0, 0, 0, 0, null, null, null, null, null, null, 0, null, null, null);
    final var tokenInfo = new TokenInfo(
        null, null, 0, 0, 0, scopeConfiguration, null, 0, null, null);
    final var config = new ReserveConfig(
        0, 0, 0, 0, 0, 0, 0, 0, null, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, null, null, 0, 0, 0,
        tokenInfo, null, null, null, 0, 0, 0, 0, 0, null, 0, 0, 0, 0, 0
    );
    return new Reserve(
        null, null, 0, null, null, null, null, liquidity, null, null, null, config, null, 0, null, null, null);
  }

  /// The per-slot mapping views are not part of record identity and are not exercised
  /// here, so they are built empty: no frozen flags, no reference prices, and a
  /// reference-price index out of range on every slot, which is how a mapping with
  /// none configured reads.
  private static ScopeEntriesRecord entriesRecord(final PublicKey pubKey,
                                                  final long slot,
                                                  final ScopeEntry[] entries) {
    return entriesRecord(pubKey, null, slot, entries);
  }

  private static ScopeEntriesRecord entriesRecord(final PublicKey pubKey,
                                                  final PublicKey oraclePrices,
                                                  final long slot,
                                                  final ScopeEntry[] entries) {
    final int n = entries.length;
    final int[] none = new int[n];
    java.util.Arrays.fill(none, 0xFFFF);
    return new ScopeEntriesRecord(pubKey, oraclePrices, slot, entries, new byte[n], new ScopeEntry[n], none, none);
  }

}
