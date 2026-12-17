package software.sava.idl.clients.spl.programmatic_signer;

import org.junit.jupiter.api.Test;
import software.sava.core.accounts.PublicKey;
import software.sava.core.accounts.SolanaAccounts;
import software.sava.core.accounts.meta.AccountMeta;
import software.sava.core.tx.Instruction;
import software.sava.idl.clients.spl.programmatic_signer.TestMessages.Compiled;
import software.sava.idl.clients.spl.programmatic_signer.gen.Ed25519ProgrammaticSignerProgram;
import software.sava.idl.clients.spl.programmatic_signer.gen.types.Nonce;
import software.sava.idl.clients.spl.system.gen.SystemProgram;

import java.util.Arrays;
import java.util.Base64;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static software.sava.idl.clients.spl.programmatic_signer.ProgrammaticSignerAccounts.ED25519;
import static software.sava.idl.clients.spl.programmatic_signer.TestMessages.key;

final class ExecutionMessageBuilderTests {

  private record Role(boolean signer, boolean write) {
  }

  private static Map<PublicKey, Role> roles(final ExecutionMessage message) {
    final var roles = new HashMap<PublicKey, Role>();
    for (final var account : message.accounts()) {
      assertNull(roles.put(account.publicKey(), new Role(account.signer(), account.write())));
    }
    return roles;
  }

  private record Invoked(PublicKey program, List<PublicKey> accounts, String data) {
  }

  private static List<Invoked> invoked(final List<Instruction> instructions) {
    return instructions.stream().map(instruction -> new Invoked(
        instruction.programId().publicKey(),
        instruction.accounts().stream().map(AccountMeta::publicKey).toList(),
        Base64.getEncoder().encodeToString(instruction.copyData())
    )).toList();
  }

  /// The builder is given what the message's author had: each account no instruction names is an
  /// added signer if it signs, and a cancellation's salt if not.
  @Test
  void everyMessageThatExecutedIsRebuiltWithItsAccountsRolesAndPayload() {
    int addedSigners = 0;
    int salts = 0;
    int firstSignersThePayloadDoesNotName = 0;
    for (final var captured : DevnetTestCapture.instructions("execute")) {
      final var id = captured.signature();
      final var signed = ExecutionMessage.read(ED25519, captured.message());
      final var payload = signed.payload();
      final var named = new HashSet<PublicKey>();
      named.add(signed.nonceAuthority());
      named.add(signed.nonceAccount());
      named.add(ED25519.program());
      for (final var instruction : payload) {
        named.add(instruction.programId().publicKey());
        for (final var account : instruction.accounts()) {
          named.add(account.publicKey());
        }
      }
      final var accounts = signed.accounts();
      final var first = accounts.getFirst().publicKey();
      final var builder = ExecutionMessageBuilder
          .createBuilder(ED25519, first, signed.nonceAccount(), signed.nonceAuthority(), signed.expectedNonce())
          .addInstructions(payload);
      for (final var account : accounts) {
        if (!named.contains(account.publicKey()) && !account.publicKey().equals(first)) {
          if (account.signer()) {
            builder.addSigner(account.publicKey());
            ++addedSigners;
          } else {
            builder.salt(account.publicKey().toByteArray());
            ++salts;
          }
        }
      }
      final var built = builder.createMessage();

      assertEquals(captured.message().length, built.message().length, id);
      assertEquals(roles(signed), roles(built), id);
      assertEquals(first, built.accounts().getFirst().publicKey(), id);
      if (payload.stream().noneMatch(
          instruction -> instruction.accounts().stream().anyMatch(account -> account.publicKey().equals(first)))) {
        ++firstSignersThePayloadDoesNotName;
      }
      assertEquals(signed.nonceAuthority(), built.nonceAuthority(), id);
      assertEquals(signed.nonceAccount(), built.nonceAccount(), id);
      assertArrayEquals(signed.expectedNonce(), built.expectedNonce(), id);
      assertEquals(invoked(payload), invoked(built.payload()), id);

      // Only the signer identities carry over. The captured signatures cover the original bytes.
      final var signatures = new HashMap<PublicKey, byte[]>();
      for (final var signature : captured.authoritySignatures()) {
        signatures.put(signature.key(), new byte[64]);
      }
      assertEquals(accounts.size(), built.execute(signatures, captured.relaySignerKeys()).accounts().size(), id);
    }
    assertTrue(addedSigners > 0);
    assertTrue(salts > 0);
    assertTrue(firstSignersThePayloadDoesNotName > 0);
  }

  private static final PublicKey NONCE_ACCOUNT = key(2);
  private static final PublicKey DESTINATION = key(3);
  private static final byte[] NONCE = key(9).toByteArray();
  private static final AccountMeta SYSTEM_PROGRAM = SolanaAccounts.MAIN_NET.invokedSystemProgram();

  @Test
  void aKeyThatSignsForItsProgrammaticSignerBeginsTheMessage() {
    final var coldKey = key(7);
    final var programmaticSigner = ED25519.programmaticSigner(coldKey).publicKey();
    final var transfer = SystemProgram.transferSol(SYSTEM_PROGRAM, programmaticSigner, DESTINATION, 1_000_000_000L);
    final var message = ExecutionMessageBuilder
        .createBuilder(ED25519, coldKey, NONCE_ACCOUNT, programmaticSigner, NONCE)
        .addInstruction(transfer)
        .createMessage();

    assertEquals(coldKey, message.accounts().getFirst().publicKey());
    assertEquals(Map.of(
            programmaticSigner, new Role(true, true),
            coldKey, new Role(true, true),
            NONCE_ACCOUNT, new Role(false, true),
            DESTINATION, new Role(false, true),
            ED25519.program(), new Role(false, false),
            SYSTEM_PROGRAM.publicKey(), new Role(false, false)
        ), roles(message)
    );
    assertEquals(programmaticSigner, message.nonceAuthority());
    assertEquals(NONCE_ACCOUNT, message.nonceAccount());
    assertArrayEquals(NONCE, message.expectedNonce());
    assertEquals(invoked(List.of(transfer)), invoked(message.payload()));
    assertEquals(6, message.execute(Map.of(coldKey, new byte[64]), Set.of()).accounts().size());
  }

  /// Devnet executed this builder's two transfers and nonce account close in sequence. The
  /// program invoked itself for the close. Each message after the first uses the preceding
  /// message's next nonce.
  @Test
  void messagesChainedOnOneNonceAccountAreTheOnesDevnetExecuted() {
    final var landed = landedMessages();
    final var coldKey = PublicKey.fromBase58Encoded("9tSqDby5bz32FqEUiJa1EKe6at9mSGKvAHhvXuiPDS4X");
    final var nonceAccount = PublicKey.fromBase58Encoded("AvKmUNbYDiyhuSEkSvHp67auVAKoVEW1UMNnxFD4o1ce");
    final var relayer = PublicKey.fromBase58Encoded("3bxA3xechQvo8FR9xzBiGWyfdjMJ8SQbWb7WCRxezYEn");
    final var programmaticSigner = ED25519.programmaticSigner(coldKey).publicKey();
    final var transfer = SystemProgram.transferSol(SYSTEM_PROGRAM, programmaticSigner, relayer, 10_000_000);
    final var close = Ed25519ProgrammaticSignerProgram.closeNonce(
        ED25519.invokedProgram(), programmaticSigner, nonceAccount, relayer
    );

    byte[] nonce = PublicKey.fromBase58Encoded("Hps2UK8fmJjtu5DNCmyC7h4wHm9mnbBoFZgwPt8t3Ktk").toByteArray();
    for (final var executed : List.of(
        Map.entry("33aQVZUeJJJdtvA8hHpjv7KPhicaQKJH83aE8RZF3x2iyvKGyN6s48iteGuENgyUeBGGKxv8Ar1qYAJLtMUELYa3", transfer),
        Map.entry("5wKvB21k8GTC4G3v7ptC2qrGJggcydoEwzMtprvLT9Pw7C69d6GYRHpUR7h3pJg6huyJFawyV2KfqQe3FG8fgXAt", transfer),
        Map.entry("42mEWxBo1CdFnh5jGgZxQHCqRWWYbesnGK9cF9qhYkEPRkZowJWk4PUTyHu7tHRxS1snRePSXHW5C9y2vBXHNAHS", close)
    )) {
      final var message = ExecutionMessageBuilder
          .createBuilder(ED25519, executed.getValue() == close ? coldKey : programmaticSigner, nonceAccount, programmaticSigner, nonce)
          .addSigner(coldKey)
          .addInstruction(executed.getValue())
          .createMessage();
      assertArrayEquals(landed.get(executed.getKey()), message.message(), executed.getKey());
      nonce = message.nextNonce();
    }
  }

  /// The same three on another nonce account, each beginning with the cold key, so the transfers
  /// have two writable signers.
  @Test
  void messagesThatBeginWithTheColdKeyAreTheOnesDevnetExecuted() {
    final var landed = landedMessages();
    final var coldKey = PublicKey.fromBase58Encoded("8xXAqBd7JPtQcgFxaud8TVb78Zj969H25E3XZCBRbmeG");
    final var nonceAccount = PublicKey.fromBase58Encoded("C37VaQnCJFGekWVtghQ1nuq86TN6WSy32Q5qjXFDT4EH");
    final var relayer = PublicKey.fromBase58Encoded("3bxA3xechQvo8FR9xzBiGWyfdjMJ8SQbWb7WCRxezYEn");
    final var programmaticSigner = ED25519.programmaticSigner(coldKey).publicKey();
    final var transfer = SystemProgram.transferSol(SYSTEM_PROGRAM, programmaticSigner, relayer, 10_000_000);
    final var close = Ed25519ProgrammaticSignerProgram.closeNonce(
        ED25519.invokedProgram(), programmaticSigner, nonceAccount, relayer
    );

    final var firstTransfer = "2HYnLdnXduk6B5Qy5nhdmbaiVLR7baRc5bTyowkjnEqwVzAEPksY13GDuSyZvZQSZU9kkd4bSDKqM8T5SQU9CZKM";
    final var secondTransfer = "2cXdK7Rr4YCLj4KLE9uUJEF2KvoTRezjMx1XkB6zLSCE5qMt7eNHuPvJPtaVK8UAhtNpBaBy8U1FhNqmpyHspQkT";
    var builder = ExecutionMessageBuilder.createBuilder(ED25519, coldKey, new Nonce(
            nonceAccount, PublicKey.fromBase58Encoded("9Ts5tJj1oz4NTVrg9e1HCgAgEsBFfUztYtMNQDgdUu43"), programmaticSigner, 0
        )
    );
    for (final var executed : List.of(
        Map.entry(firstTransfer, transfer),
        Map.entry(secondTransfer, transfer),
        Map.entry("5W24hfToVhjTVkAM9cXXDW37qNA8XspharTG9UB17H1vMRANT6GJdC83ZAmKfGULCoucDTFu694PYhQubokotzfu", close)
    )) {
      final var message = builder.addInstruction(executed.getValue()).createMessage();
      assertArrayEquals(landed.get(executed.getKey()), message.message(), executed.getKey());
      builder = message.nextBuilder();
    }

    // The relayer and cold machine have only the message bytes.
    assertArrayEquals(
        landed.get(secondTransfer),
        ExecutionMessage.read(ED25519, landed.get(firstTransfer)).nextBuilder().addInstruction(transfer).createMessage().message()
    );
  }

  @Test
  void theNextMessageKeepsTheFirstSignerAndTheNonceAccountAndNothingElse() {
    final var authority = key(1);
    final var first = key(5);
    final var cancellation = ExecutionMessageBuilder
        .createBuilder(ED25519, first, NONCE_ACCOUNT, authority, NONCE)
        .addSigner(key(8))
        .salt(key(6).toByteArray())
        .createMessage();
    final var next = cancellation.nextBuilder().createMessage();

    assertEquals(first, next.accounts().getFirst().publicKey());
    assertEquals(
        Map.of(
            first, new Role(true, true),
            authority, new Role(true, false),
            NONCE_ACCOUNT, new Role(false, true),
            ED25519.program(), new Role(false, false)
        ),
        roles(next)
    );
    assertEquals(authority, next.nonceAuthority());
    assertEquals(NONCE_ACCOUNT, next.nonceAccount());
    assertTrue(next.payload().isEmpty());
  }

  private static Map<String, byte[]> landedMessages() {
    final var landed = new HashMap<String, byte[]>();
    for (final var captured : DevnetTestCapture.instructions("execute")) {
      landed.put(captured.signature(), captured.message());
    }
    return landed;
  }

  @Test
  void messagesAreWrittenInTheBuildersOrder() {
    final var authority = key(1);
    final var cosigner = key(5);
    final var otherProgram = key(4);
    assertArrayEquals(
        TestMessages.message(
            2, 1, 2, NONCE,
            List.of(authority, cosigner, NONCE_ACCOUNT, DESTINATION, otherProgram, ED25519.program()),
            new Compiled(5, new byte[]{4}, 0, 2),
            new Compiled(4, new byte[]{7}, 0, 3)
        ),
        ExecutionMessageBuilder.createBuilder(ED25519, authority, NONCE_ACCOUNT, authority, NONCE)
            .addSigner(cosigner)
            .addInstruction(Instruction.createInstruction(
                otherProgram,
                List.of(AccountMeta.createWritableSigner(authority), AccountMeta.createWrite(DESTINATION)),
                new byte[]{7}
            ))
            .createMessage()
            .message()
    );

    final var salt = key(6);
    assertArrayEquals(
        TestMessages.message(
            2, 1, 2, NONCE,
            List.of(authority, cosigner, NONCE_ACCOUNT, ED25519.program(), salt),
            new Compiled(3, new byte[]{4}, 0, 2)
        ),
        ExecutionMessageBuilder.createBuilder(ED25519, authority, NONCE_ACCOUNT, authority, NONCE)
            .addSigner(cosigner)
            .salt(salt.toByteArray())
            .createMessage()
            .message()
    );
  }

  @Test
  void thePayloadKeepsItsOrder() {
    final var authority = key(1);
    final var first = SystemProgram.transferSol(SYSTEM_PROGRAM, authority, DESTINATION, 1);
    final var second = SystemProgram.transferSol(SYSTEM_PROGRAM, authority, key(4), 2);
    final var third = SystemProgram.transferSol(SYSTEM_PROGRAM, authority, key(5), 3);
    final var message = ExecutionMessageBuilder
        .createBuilder(ED25519, authority, NONCE_ACCOUNT, authority, NONCE)
        .addInstruction(first)
        .addInstructions(List.of(second, third))
        .createMessage();
    assertEquals(invoked(List.of(first, second, third)), invoked(message.payload()));
  }

  @Test
  void theFirstSignerLeavesTheOtherSignersAsTheyAre() {
    final var authority = key(1);
    final var payer = key(8);
    final var message = ExecutionMessageBuilder
        .createBuilder(ED25519, payer, NONCE_ACCOUNT, authority, NONCE)
        .addInstruction(SystemProgram.transferSol(SYSTEM_PROGRAM, payer, DESTINATION, 1))
        .createMessage();
    assertEquals(payer, message.accounts().getFirst().publicKey());
    assertEquals(new Role(true, false), roles(message).get(authority));
  }

  /// A cancellation writes to no signer: the first signer is the one writable signer it has.
  @Test
  void theFirstSignerBeginsTheMessageAsAWritableSigner() {
    final var authority = key(1);
    final var first = key(5);
    final var message = ExecutionMessageBuilder
        .createBuilder(ED25519, first, NONCE_ACCOUNT, authority, NONCE)
        .createMessage();
    assertEquals(first, message.accounts().getFirst().publicKey());
    assertEquals(new Role(true, true), roles(message).get(first));
    assertEquals(new Role(true, false), roles(message).get(authority));

    final var addedToo = ExecutionMessageBuilder
        .createBuilder(ED25519, first, NONCE_ACCOUNT, authority, NONCE)
        .addSigner(first)
        .createMessage();
    assertEquals(first, addedToo.accounts().getFirst().publicKey());
    assertEquals(
        Map.of(
            first, new Role(true, true),
            authority, new Role(true, false),
            NONCE_ACCOUNT, new Role(false, true),
            ED25519.program(), new Role(false, false)
        ),
        roles(addedToo)
    );
    assertThrows(
        NullPointerException.class,
        () -> ExecutionMessageBuilder.createBuilder(ED25519, null, NONCE_ACCOUNT, authority, NONCE)
    );
  }

  @Test
  void theFirstSignerIsWritableToEachInstructionThatNamesIt() {
    final var authority = key(1);
    final var other = key(5);
    final var naming = Instruction.createInstruction(
        SYSTEM_PROGRAM,
        List.of(AccountMeta.createWritableSigner(authority), AccountMeta.createRead(other)),
        new byte[]{7}
    );
    final var added = ExecutionMessageBuilder
        .createBuilder(ED25519, authority, NONCE_ACCOUNT, authority, NONCE)
        .addSigner(other)
        .addInstruction(naming)
        .createMessage();
    assertEquals(authority, added.accounts().getFirst().publicKey());
    assertEquals(new Role(true, false), roles(added).get(other));
    assertFalse(added.payload().getFirst().accounts().getLast().write());

    final var first = ExecutionMessageBuilder
        .createBuilder(ED25519, other, NONCE_ACCOUNT, authority, NONCE)
        .addInstruction(naming)
        .createMessage();
    assertEquals(other, first.accounts().getFirst().publicKey());
    assertEquals(new Role(true, true), roles(first).get(other));
    assertTrue(first.payload().getFirst().accounts().getLast().write());
  }

  @Test
  void aSaltIsAReadOnlyAccountThatMovesTheNextNonce() {
    final var authority = key(1);
    final var message = ExecutionMessageBuilder
        .createBuilder(ED25519, authority, NONCE_ACCOUNT, authority, NONCE)
        .salt(key(6).toByteArray())
        .createMessage();
    assertEquals(new Role(false, false), roles(message).get(key(6)));

    final var other = ExecutionMessageBuilder
        .createBuilder(ED25519, authority, NONCE_ACCOUNT, authority, NONCE)
        .salt(key(8).toByteArray())
        .createMessage();
    assertFalse(Arrays.equals(message.nextNonce(), other.nextNonce()));

    final var builder = ExecutionMessageBuilder.createBuilder(ED25519, authority, NONCE_ACCOUNT, authority, NONCE);
    assertThrows(IllegalArgumentException.class, () -> builder.salt(new byte[31]));
    assertThrows(IllegalArgumentException.class, () -> builder.salt(new byte[33]));
  }

  @Test
  void whatAMessageCannotHoldIsRefused() {
    final var authority = key(1);
    final var tooLong = ExecutionMessageBuilder
        .createBuilder(ED25519, authority, NONCE_ACCOUNT, authority, NONCE)
        .addInstruction(Instruction.createInstruction(SYSTEM_PROGRAM, List.of(), new byte[0x1_0000]));
    assertThrowsExactly(IllegalStateException.class, tooLong::createMessage);

    final var firstIsAProgram = ExecutionMessageBuilder
        .createBuilder(ED25519, SYSTEM_PROGRAM.publicKey(), NONCE_ACCOUNT, authority, NONCE)
        .addInstruction(SystemProgram.transferSol(SYSTEM_PROGRAM, authority, DESTINATION, 1));
    assertThrowsExactly(IllegalStateException.class, firstIsAProgram::createMessage);
  }

  @Test
  void theExpectedNonceIsThirtyTwoBytes() {
    for (final int length : new int[]{31, 33}) {
      final var builder = ExecutionMessageBuilder.createBuilder(ED25519, key(1), NONCE_ACCOUNT, key(1), new byte[length]);
      assertThrowsExactly(IllegalArgumentException.class, builder::createMessage);
    }
  }
}
