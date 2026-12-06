package software.sava.idl.clients.jupiter.perpetuals;

import org.junit.jupiter.api.Test;
import software.sava.core.accounts.PublicKey;
import software.sava.core.accounts.meta.AccountMeta;
import software.sava.idl.clients.jupiter.perpetuals.gen.PerpetualsProgram;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/// Jupiter Perpetuals' published IDL gives `close_position_request3` one account fewer than the
/// program reads, and this records the shortfall rather than working around it.
///
/// As deployed at slots 465131236 and 477642367, the program reads 15 accounts for it: the IDL's
/// first 12, `keeper` through `associated_token_program`, then an account it names
/// `dispensing_custody`, then `event_authority` and `program`.
/// `PerpetualsProgram.closePositionRequest3` sends the IDL's 14 accounts, so the program reads the
/// event-authority PDA at index 12 as `dispensing_custody`, and every call built with it fails:
/// 3012 `AccountNotInitialized`, for as long as that PDA holds no lamports.
///
/// The deploy at slot 477642367 removed `close_position_request2`, so this is the program's only
/// way to close a request. A caller inserts the program id at index 12 of a copy of the list
/// `closePositionRequest3Keys` returns, which is immutable. The program reads it as no custody,
/// Anchor's placeholder for an absent optional account, and it adds no key to the transaction.
/// Owners close that way: each of the five owner closes among 338 transactions read after that
/// deploy (slots 477965994 to 477966874) did so and succeeded, while keepers passed either the
/// program id or a writable Custody. Simulated against four live trigger requests at slots
/// 477967558 to 477967590, the program id there closed each one, a writable Custody there did too
/// for about 11,000 CU more, and the Pool there failed 3002 `AccountDiscriminatorMismatch`.
///
/// The account list is upstream's to fix, so there is no hand-written builder and no override in
/// main_net_programs.json. The client is generated from the anchor IDL account
/// `38GK1i4cQPAxqrbfKX4RRMNfXpKRn5PgLFHVJeXm1C8Y`, last written at slot 391647676, before the
/// program's last three deploys.
///
/// A corrected IDL, once regenerated, either gives `closePositionRequest3Keys` a parameter for
/// `dispensing_custody`, which stops this class compiling, or a 15th account, which fails the
/// tripwire. Either way, rewrite this class then to pin the corrected order against a live call,
/// and drop this warning.
final class ClosePositionRequest3Tests {

  private static final HexFormat HEX = HexFormat.of();

  private static final PublicKey PERP = key("PERPHjGBqRHArX4DySjwM6UJHiR3sWAatqfdBS2qQJu");
  private static final PublicKey TOKEN_PROGRAM = key("TokenkegQfeZyiNwAJbNbGKPFXCWuBvf9Ss623VQ5DA");
  private static final PublicKey SYSTEM_PROGRAM = key("11111111111111111111111111111111");
  private static final PublicKey ATA_PROGRAM = key("ATokenGPvbdGVxr1b2hvZbsiqW5xWH25efTNsLJA8knL");
  private static final PublicKey USDC = key("EPjFWdd5AufqSSqeM2qN1xzybapC8G4wEGGkZwyTDt1v");
  /// The program's only Pool.
  private static final PublicKey POOL = key("5BUwFW4nRbftYTDMbgxykoFWqWHPzahFSNAaaaJtVKsq");
  private static final PublicKey SOL_CUSTODY = key("7xS2gz2bTp3fwCC7knJvUWTEU9Tycczu6VhJYKgi1wdz");
  /// The program's Anchor `__event_authority` PDA, as both live calls carry it.
  private static final PublicKey EVENT_AUTHORITY = key("37hJBDnntwqhGbK7L6M1bLyvccj4u55CCUiLPdYkiqBN");

  /// The data both live calls below carry, the discriminator alone.
  private static final byte[] DATA = HEX.parseHex("7a822112d32ca13a");

  /// The rejected call, the last top-level instruction of
  /// `43o1RU3b7uvPRQKhQGXhJ7mefJFEdAHQ27Lga5Mujb2ijJMVAfGXQb218YKZD7rtsqBJMVSwSFWBZcsyTtLerfA8`
  /// (slot 465213541), which failed with `AnchorError caused by account: dispensing_custody. Error
  /// Code: AccountNotInitialized`: its 14 accounts in order, and the indexes its message made
  /// writable.
  private static final List<String> REJECTED_ACCOUNTS = List.of(
      "PERPHjGBqRHArX4DySjwM6UJHiR3sWAatqfdBS2qQJu", // keeper: none, so the program id
      "3RMzZL2oEcUDtv5igCXUQhCpYU2dEJtQZSWMpor3ptLD", // owner
      "81A85hgTNgHKnPyo7E5JKgNgX88JkzDVNqDcoN99tSqT", // owner_ata
      "5BUwFW4nRbftYTDMbgxykoFWqWHPzahFSNAaaaJtVKsq", // pool
      "3qDtmTLacMK6zdn8phdC2tsDZbw3CdVzUestYRQ6CLun", // position_request
      "FNGPxt9Zv7D9qoBszdzoPojd2xfNdLbSkd6qTJygWNus", // position_request_ata
      "J4Sd5oi45v2RWkmUQsLU9hRoAHDWgADmpSjs1HLsYq4D", // position
      "7xS2gz2bTp3fwCC7knJvUWTEU9Tycczu6VhJYKgi1wdz", // custody, SOL's
      "EPjFWdd5AufqSSqeM2qN1xzybapC8G4wEGGkZwyTDt1v", // mint, USDC
      "TokenkegQfeZyiNwAJbNbGKPFXCWuBvf9Ss623VQ5DA", // token_program
      "11111111111111111111111111111111", // system_program
      "ATokenGPvbdGVxr1b2hvZbsiqW5xWH25efTNsLJA8knL", // associated_token_program
      "37hJBDnntwqhGbK7L6M1bLyvccj4u55CCUiLPdYkiqBN", // event_authority, read as dispensing_custody
      "PERPHjGBqRHArX4DySjwM6UJHiR3sWAatqfdBS2qQJu" // program
  );
  private static final Set<Integer> REJECTED_WRITABLE = Set.of(1, 2, 3, 4, 5, 7);
  private static final PublicKey REJECTED_OWNER = key("3RMzZL2oEcUDtv5igCXUQhCpYU2dEJtQZSWMpor3ptLD");
  private static final PublicKey REJECTED_REQUEST = key("3qDtmTLacMK6zdn8phdC2tsDZbw3CdVzUestYRQ6CLun");
  private static final PublicKey REJECTED_POSITION = key("J4Sd5oi45v2RWkmUQsLU9hRoAHDWgADmpSjs1HLsYq4D");

  /// An accepted call after the deploy at slot 477642367, the sixth top-level instruction of
  /// `4Y7fzyecaBZdiruiN74hXboB61i6dTRFm8rNZwhYsQ79iZfmUpZAdoYpAVivwc34rjHvRf23qY8ihkEiSrEj6RLM`
  /// (slot 477966720), an owner closing their own trigger request before replacing it: its 15
  /// accounts in order, with the program id at index 12, and the indexes its message made writable.
  private static final List<String> ACCEPTED_ACCOUNTS = List.of(
      "PERPHjGBqRHArX4DySjwM6UJHiR3sWAatqfdBS2qQJu", // keeper: none, so the program id
      "3ng9Z2zSBouAkr26QTJzTYm3nKic2wWAJmrH6KZd44Vx", // owner
      "9spkFa8xaajtsNfZf8rBzydJjhVUN5sNLW7fR1yfft2v", // owner_ata
      "5BUwFW4nRbftYTDMbgxykoFWqWHPzahFSNAaaaJtVKsq", // pool
      "9UurTrhMGe3UrvLqsGzcTdkLt6SP99iByocioW6Ax53s", // position_request
      "2yK1TvEPDpx7MLQsSEXjYFZcL3FArmKBfkdSnjEhdbf8", // position_request_ata
      "TfyK37Cr92ozBvYzBFYXnB5D3R5Dk2uBw7h4zXUwoYi", // position
      "7xS2gz2bTp3fwCC7knJvUWTEU9Tycczu6VhJYKgi1wdz", // custody, SOL's
      "So11111111111111111111111111111111111111112", // mint, wrapped SOL
      "TokenkegQfeZyiNwAJbNbGKPFXCWuBvf9Ss623VQ5DA", // token_program
      "11111111111111111111111111111111", // system_program
      "ATokenGPvbdGVxr1b2hvZbsiqW5xWH25efTNsLJA8knL", // associated_token_program
      "PERPHjGBqRHArX4DySjwM6UJHiR3sWAatqfdBS2qQJu", // dispensing_custody: none, so the program id
      "37hJBDnntwqhGbK7L6M1bLyvccj4u55CCUiLPdYkiqBN", // event_authority
      "PERPHjGBqRHArX4DySjwM6UJHiR3sWAatqfdBS2qQJu" // program
  );
  /// Without `custody` at 7: the IDL marks it writable, and this message loaded it read-only from a
  /// lookup table, which the program accepted.
  private static final Set<Integer> ACCEPTED_WRITABLE = Set.of(1, 2, 3, 4, 5);
  private static final PublicKey ACCEPTED_OWNER = key("3ng9Z2zSBouAkr26QTJzTYm3nKic2wWAJmrH6KZd44Vx");
  private static final PublicKey ACCEPTED_REQUEST = key("9UurTrhMGe3UrvLqsGzcTdkLt6SP99iByocioW6Ax53s");
  private static final PublicKey ACCEPTED_POSITION = key("TfyK37Cr92ozBvYzBFYXnB5D3R5Dk2uBw7h4zXUwoYi");
  private static final PublicKey WSOL = key("So11111111111111111111111111111111111111112");

  /// What the tripwire says when it breaks.
  private static final String STALE_IDL = "the deployed program reads index 12 of close_position_request3 as "
      + "dispensing_custody, and the generated builder put the event authority there, so every call failed 3012 "
      + "AccountNotInitialized (live at slot 465213541, simulated at 465223978, 465277435 and 477967558). The builder has "
      + "changed: if a corrected IDL was regenerated, rewrite ClosePositionRequest3Tests to pin the corrected "
      + "15-account order against a live call, and drop the stale-IDL warning from its javadoc";

  private static PublicKey key(final String base58) {
    return PublicKey.fromBase58Encoded(base58);
  }

  private static List<String> base58(final List<AccountMeta> keys) {
    return keys.stream().map(meta -> meta.publicKey().toBase58()).toList();
  }

  private static PublicKey ata(final PublicKey owner, final PublicKey mint) {
    return PublicKey.findProgramAddress(
        List.of(owner.toByteArray(), TOKEN_PROGRAM.toByteArray(), mint.toByteArray()), ATA_PROGRAM
    ).publicKey();
  }

  private static PublicKey eventAuthority() {
    return PublicKey.findProgramAddress(List.of("__event_authority".getBytes(StandardCharsets.US_ASCII)), PERP)
        .publicKey();
  }

  /// The rejected call's list as a caller builds it, from the request, its owner, position, custody
  /// and mint, with the ATAs and the event authority derived.
  private static List<AccountMeta> rejectedCallKeys() {
    return PerpetualsProgram.closePositionRequest3Keys(
        AccountMeta.createInvoked(PERP),
        null,
        REJECTED_OWNER,
        ata(REJECTED_OWNER, USDC),
        POOL,
        REJECTED_REQUEST,
        ata(REJECTED_REQUEST, USDC),
        REJECTED_POSITION,
        SOL_CUSTODY,
        USDC,
        TOKEN_PROGRAM,
        SYSTEM_PROGRAM,
        ATA_PROGRAM,
        eventAuthority(),
        PERP
    );
  }

  /// Compares the flags from index 1 on, because index 0 is `keeper`, which neither live call
  /// passes: the generated builder then puts the program id there writable, where both live
  /// messages carry it read-only. The builder marks no account a signer, as the IDL makes none but
  /// `keeper` one; the owner at index 1 signs each live message as its fee payer.
  private static void assertFlagsFromIndexOne(final Set<Integer> liveWritable, final List<AccountMeta> keys) {
    for (int i = 1; i < keys.size(); ++i) {
      final var meta = keys.get(i);
      assertEquals(liveWritable.contains(i), meta.write(), "writable at index " + i);
      assertFalse(meta.signer(), "signer at index " + i);
    }
  }

  /// The derived accounts are checked against the live call before the builder is: then a failure
  /// below is the builder's.
  @Test
  void theGeneratedBuilderReproducesTheRejectedLiveCall() {
    assertEquals(key(REJECTED_ACCOUNTS.get(2)), ata(REJECTED_OWNER, USDC), "the owner's USDC ATA");
    assertEquals(key(REJECTED_ACCOUNTS.get(5)), ata(REJECTED_REQUEST, USDC), "the request's USDC ATA");
    assertEquals(EVENT_AUTHORITY, eventAuthority(), "the program's event authority");

    final var keys = rejectedCallKeys();
    assertEquals(REJECTED_ACCOUNTS, base58(keys), "the accounts are the ones the program rejected");
    assertFlagsFromIndexOne(REJECTED_WRITABLE, keys);

    final var ix = PerpetualsProgram.closePositionRequest3(AccountMeta.createInvoked(PERP), keys);
    assertArrayEquals(DATA, ix.data(), "the discriminator, and no arguments");
  }

  /// The tripwire: the shortfall the class javadoc describes, stated as the builder's output.
  @Test
  void theBuilderIsStillOneAccountShort() {
    final var keys = rejectedCallKeys();
    assertEquals(14, keys.size(), STALE_IDL);
    assertEquals(EVENT_AUTHORITY, keys.get(12).publicKey(), STALE_IDL);
  }

  /// The insertion the class javadoc gives callers, held to an accepted call.
  @Test
  void theProgramIdAtIndex12ReproducesAnAcceptedLiveCall() {
    assertEquals(key(ACCEPTED_ACCOUNTS.get(2)), ata(ACCEPTED_OWNER, WSOL), "the owner's wrapped SOL ATA");
    assertEquals(key(ACCEPTED_ACCOUNTS.get(5)), ata(ACCEPTED_REQUEST, WSOL), "the request's wrapped SOL ATA");

    final var keys = new ArrayList<>(PerpetualsProgram.closePositionRequest3Keys(
        AccountMeta.createInvoked(PERP),
        null,
        ACCEPTED_OWNER,
        ata(ACCEPTED_OWNER, WSOL),
        POOL,
        ACCEPTED_REQUEST,
        ata(ACCEPTED_REQUEST, WSOL),
        ACCEPTED_POSITION,
        SOL_CUSTODY,
        WSOL,
        TOKEN_PROGRAM,
        SYSTEM_PROGRAM,
        ATA_PROGRAM,
        eventAuthority(),
        PERP
    ));
    keys.add(12, AccountMeta.createRead(PERP));
    assertEquals(ACCEPTED_ACCOUNTS, base58(keys), "the accounts are the ones the program accepted");

    final var writable = new HashSet<>(ACCEPTED_WRITABLE);
    writable.add(7);
    assertFlagsFromIndexOne(writable, keys);

    final var ix = PerpetualsProgram.closePositionRequest3(AccountMeta.createInvoked(PERP), keys);
    assertArrayEquals(DATA, ix.data(), "the discriminator, and no arguments");
  }
}
