package software.sava.idl.clients.spl.programmatic_signer;

import org.junit.jupiter.api.Test;
import software.sava.core.accounts.PublicKey;
import software.sava.core.accounts.meta.AccountMeta;
import software.sava.idl.clients.spl.programmatic_signer.DevnetTestCapture.Account;

import java.util.HashMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static software.sava.idl.clients.spl.programmatic_signer.ProgrammaticSignerAccounts.ED25519;

final class ExecutionMessageDevnetTests {

  @Test
  void everyExecuteThatLandedIsBuiltFromItsMessage() {
    final var executes = DevnetTestCapture.instructions("execute");
    assertEquals(51, executes.size());
    int nextNonces = 0;
    int ownFlags = 0;
    int invokedInstructions = 0;
    int programmaticNonceAuthorities = 0;
    for (final var captured : executes) {
      final var id = captured.signature();
      final var message = ExecutionMessage.read(ED25519, captured.message());
      assertArrayEquals(captured.message(), message.message(), id);
      assertEquals(captured.nonceAuthority(), message.nonceAuthority(), id);
      assertEquals(captured.nonceAccount(), message.nonceAccount(), id);
      assertArrayEquals(captured.expectedNonce(), message.expectedNonce(), id);

      final var keys = captured.accounts().stream().map(Account::key).toList();
      final int[] header = captured.header();
      final var accounts = message.accounts();
      assertEquals(keys, accounts.stream().map(AccountMeta::publicKey).toList(), id);
      for (int i = 0; i < accounts.size(); ++i) {
        assertEquals(i < header[0], accounts.get(i).signer(), id);
        assertEquals(
            i < header[0] - header[1] || (i >= header[0] && i < keys.size() - header[2]),
            accounts.get(i).write(),
            id
        );
      }

      final var signatures = new HashMap<PublicKey, byte[]>();
      for (final var signature : captured.authoritySignatures()) {
        signatures.put(signature.key(), signature.signature());
      }
      final var relaySigners = captured.relaySignerKeys();
      // The chain let the nonce authority sign what the program invoked, and without a relay
      // signature only its authority's signature over the message does that.
      if (!relaySigners.contains(captured.nonceAuthority())) {
        assertTrue(
            signatures.keySet().stream().anyMatch(
                authority -> ED25519.programmaticSigner(authority).publicKey().equals(captured.nonceAuthority())
            ),
            id
        );
        ++programmaticNonceAuthorities;
      }

      final var execute = message.execute(signatures, relaySigners);
      assertEquals(ED25519.program(), execute.programId().publicKey(), id);
      assertArrayEquals(captured.data(), execute.copyData(), id);
      final var metas = execute.accounts();
      assertEquals(keys, metas.stream().map(AccountMeta::publicKey).toList(), id);
      for (int i = 0; i < metas.size(); ++i) {
        final var landed = captured.accounts().get(i);
        final var meta = metas.get(i);
        assertEquals(relaySigners.contains(landed.key()), meta.signer(), id + " account " + i);
        if (captured.flagsAreItsOwn(landed.key())) {
          assertEquals(landed.signer(), meta.signer(), id + " account " + i);
          assertEquals(landed.writable(), meta.write(), id + " account " + i);
          ++ownFlags;
        } else {
          assertTrue(landed.writable() || !meta.write(), id + " account " + i);
        }
      }

      if (captured.nextNonce() != null) {
        assertArrayEquals(captured.nextNonce(), message.nextNonce(), id);
        ++nextNonces;
      }

      final var invoked = captured.innerInstructions().stream().filter(inner -> inner.stackHeight() == 2).toList();
      final var payload = message.payload();
      final var instructions = message.instructions();
      assertEquals(invoked.size(), payload.size(), id);
      assertEquals(invoked.size() + 1, instructions.size(), id);
      final var consumeNonce = instructions.getFirst();
      assertEquals(ED25519.program(), consumeNonce.programId().publicKey(), id);
      assertEquals(
          List.of(captured.nonceAuthority(), captured.nonceAccount()),
          consumeNonce.accounts().stream().map(AccountMeta::publicKey).toList(),
          id
      );
      assertArrayEquals(new byte[]{4}, consumeNonce.copyData(), id);
      for (int i = 0; i < invoked.size(); ++i) {
        for (final var instruction : List.of(payload.get(i), instructions.get(i + 1))) {
          assertEquals(invoked.get(i).program(), instruction.programId().publicKey(), id);
          assertEquals(invoked.get(i).accounts(), instruction.accounts().stream().map(AccountMeta::publicKey).toList(), id);
          assertArrayEquals(invoked.get(i).data(), instruction.copyData(), id);
        }
        ++invokedInstructions;
      }
    }
    assertEquals(43, nextNonces);
    assertEquals(304, ownFlags);
    assertEquals(68, invokedInstructions);
    assertEquals(49, programmaticNonceAuthorities);
  }

  /// In devnet transaction 4Dj8HaMJ1KWvXDPkri7cUBB9BnQ6yJExVXxQdMgjnHgM74bNjbQZH42CWdfQr2e1djJzqqEVDuAkYaptiBhLvY1x,
  /// a cold key moved one SOL from its programmatic signer. ProgrammaticSignerGeneratedClientTests
  /// pins the signer's derivation.
  @Test
  void aColdKeysTransferNamesItsProgrammaticSigner() {
    final var captured = DevnetTestCapture.instructions("execute").stream()
        .filter(execute -> execute.signature().startsWith("4Dj8HaMJ1KWvXDPkri7cUBB9"))
        .findFirst().orElseThrow();
    final var programmaticSigner = PublicKey.fromBase58Encoded("9ZFa5G57tEe3hAgbvtpS43gJqqn1xm56uWNgVK1PY8SW");
    final var coldKey = PublicKey.fromBase58Encoded("CoLdbXsasikBa1rB1ynf4GcGzuH2521vPGiwxnr2Z6D5");
    final var nonceAccount = PublicKey.fromBase58Encoded("FG79JH8GsqJWk553WaKxBEajDeuoPdKx2cRxaykV1jJ5");
    final var destination = PublicKey.fromBase58Encoded("Hot1SAVKAXxtRRJ5reXFiZSh7iVo5y9CRmYgCgrQZqbP");
    final var systemProgram = PublicKey.fromBase58Encoded("11111111111111111111111111111111");

    final var message = ExecutionMessage.read(ED25519, captured.message());
    assertEquals(programmaticSigner, message.nonceAuthority());
    assertEquals(nonceAccount, message.nonceAccount());
    assertEquals("4Vxjr9iJqFPZWeaYJEkh1vndsr4wQJVFEEQ2A3MTwyYp", PublicKey.createPubKey(message.expectedNonce()).toBase58());

    final var payload = message.payload();
    assertEquals(1, payload.size());
    final var transfer = payload.getFirst();
    assertEquals(systemProgram, transfer.programId().publicKey());
    assertEquals(
        List.of(AccountMeta.createMeta(programmaticSigner, true, true), AccountMeta.createMeta(destination, true, false)),
        transfer.accounts()
    );
    assertArrayEquals(new byte[]{2, 0, 0, 0, 0, (byte) 0xCA, (byte) 0x9A, 0x3B, 0, 0, 0, 0}, transfer.copyData());

    final var execute = message.execute(coldKey, captured.authoritySignatures().getFirst().signature());
    assertArrayEquals(captured.data(), execute.copyData());
    assertEquals(
        List.of(
            AccountMeta.createMeta(programmaticSigner, true, false),
            AccountMeta.createMeta(coldKey, false, false),
            AccountMeta.createMeta(nonceAccount, true, false),
            AccountMeta.createMeta(destination, true, false),
            AccountMeta.createMeta(ED25519.program(), false, false),
            AccountMeta.createMeta(systemProgram, false, false)
        ),
        execute.accounts()
    );
  }
}
