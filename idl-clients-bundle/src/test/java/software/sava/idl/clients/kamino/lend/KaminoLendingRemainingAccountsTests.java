package software.sava.idl.clients.kamino.lend;

import org.junit.jupiter.api.Test;
import software.sava.core.accounts.PublicKey;
import software.sava.core.accounts.meta.AccountMeta;
import software.sava.core.tx.Instruction;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/// `refreshObligation`'s tail order is strict — deposits, then borrows, then
/// one referrer token state per borrow — and klend fails the whole refresh on
/// a misordered list with nothing pointing at the caller. The tests pin order,
/// flags, and the null-referrer shape.
final class KaminoLendingRemainingAccountsTests {

  private static PublicKey key(final int fill) {
    final byte[] publicKey = new byte[PublicKey.PUBLIC_KEY_LENGTH];
    Arrays.fill(publicKey, (byte) fill);
    return PublicKey.createPubKey(publicKey);
  }

  private static Instruction ix() {
    return Instruction.createInstruction(
        AccountMeta.createInvoked(key(0x10)),
        List.of(AccountMeta.createWrite(key(0x11))),
        new byte[]{1});
  }

  private static List<PublicKey> keys(final List<AccountMeta> metas, final int from) {
    return metas.subList(from, metas.size()).stream().map(AccountMeta::publicKey).toList();
  }

  @Test
  void obligationRefreshOrdersDepositsBorrowsThenReferrers() {
    final var deposit = key(0x21);
    final var borrowA = key(0x22);
    final var borrowB = key(0x23);
    final var referrerA = key(0x24);
    final var referrerB = key(0x25);

    final var appended = KaminoLendingRemainingAccounts.appendObligationRefreshAccounts(
        ix(), List.of(deposit), List.of(borrowA, borrowB), List.of(referrerA, referrerB));
    final var accounts = appended.accounts();
    assertEquals(List.of(deposit, borrowA, borrowB, referrerA, referrerB), keys(accounts, 1));
    assertTrue(accounts.subList(1, accounts.size()).stream().allMatch(AccountMeta::write));

    // no referrer: deposits then borrows only
    final var noReferrer = KaminoLendingRemainingAccounts.appendObligationRefreshAccounts(
        ix(), List.of(deposit), List.of(borrowA), null);
    assertEquals(List.of(deposit, borrowA), keys(noReferrer.accounts(), 1));
  }

  /// An obligation borrowing against fewer deposits than it has borrows is ordinary; every
  /// account is still appended. The list is sized from the two counts added together, and
  /// this shape is what tells that sum from their difference, which an `ArrayList` rejects.
  @Test
  void moreBorrowsThanDepositsAppendEveryReserve() {
    final var deposit = key(0x21);
    final var borrowA = key(0x22);
    final var borrowB = key(0x23);

    final var appended = KaminoLendingRemainingAccounts.appendObligationRefreshAccounts(
        ix(), List.of(deposit), List.of(borrowA, borrowB), null);
    assertEquals(List.of(deposit, borrowA, borrowB), keys(appended.accounts(), 1));
  }

  /// klend skips a borrow whose reserve's stored referral rate is zero when it reads the referrer
  /// states, so the caller puts that borrow's state last and the helper keeps the order it is given.
  /// Oracle: `test_referrer_token_states_zero_take_rate_reserves_padded_last` in klend-interface.
  @Test
  void referrerStatesKeepTheCallersOrder() {
    final var zeroRateBorrow = key(0x22);
    final var borrow = key(0x23);
    final var zeroRateState = key(0x24);
    final var state = key(0x25);

    final var appended = KaminoLendingRemainingAccounts.appendObligationRefreshAccounts(
        ix(), List.of(), List.of(zeroRateBorrow, borrow), List.of(state, zeroRateState));
    assertEquals(List.of(zeroRateBorrow, borrow, state, zeroRateState), keys(appended.accounts(), 1));
  }

  /// A referrer list is one `ReferrerTokenState` per borrow, or
  /// nothing at all; an empty list is the same as none. Anything else would be rejected
  /// by the program, so it is rejected here, before the instruction is built.
  @Test
  void aReferrerListIsEmptyOrOnePerBorrow() {
    final var deposit = key(0x21);
    final var borrowA = key(0x22);
    final var borrowB = key(0x23);
    final var referrerA = key(0x24);

    final var noReferrers = KaminoLendingRemainingAccounts.appendObligationRefreshAccounts(
        ix(), List.of(deposit), List.of(borrowA, borrowB), List.of());
    assertEquals(List.of(deposit, borrowA, borrowB), keys(noReferrers.accounts(), 1));

    final var tooFew = assertThrows(IllegalArgumentException.class, () ->
        KaminoLendingRemainingAccounts.appendObligationRefreshAccounts(
            ix(), List.of(deposit), List.of(borrowA, borrowB), List.of(referrerA)));
    assertTrue(tooFew.getMessage().contains("1 referrer(s) for 2 borrow(s)"), tooFew.getMessage());

    assertThrows(IllegalArgumentException.class, () ->
        KaminoLendingRemainingAccounts.appendObligationRefreshAccounts(
            ix(), List.of(deposit), List.of(borrowA), List.of(referrerA, key(0x25), key(0x26))));
  }

  @Test
  void depositReservesAppendWritableAndThePermissionAccountSigns() {
    final var reserveA = key(0x31);
    final var reserveB = key(0x32);
    final var withReserves = KaminoLendingRemainingAccounts.appendDepositReserves(
        ix(), List.of(reserveA, reserveB));
    final var accounts = withReserves.accounts();
    assertEquals(List.of(reserveA, reserveB), keys(accounts, 1));
    assertTrue(accounts.get(1).write());
    assertTrue(accounts.get(2).write());

    // klend checks the permission account against the market's permissioning_authority
    // and then requires is_signer, so a read-only meta is rejected as AccountNotSigner.
    final var permission = key(0x33);
    final var withPermission = KaminoLendingRemainingAccounts.appendPermissionAccount(ix(), permission);
    final var tail = withPermission.accounts().getLast();
    assertEquals(permission, tail.publicKey());
    assertFalse(tail.write());
    assertTrue(tail.signer());
  }
}
