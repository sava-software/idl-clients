package software.sava.idl.clients.jupiter.swap.rest.response;

import org.junit.jupiter.api.Test;
import systems.comodal.jsoniter.JsonIterator;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.*;

@SuppressWarnings("deprecation")
final class JupiterSwapInstructionsTests {

  private static final String WALLET_B58 = "So11111111111111111111111111111111111111112";
  private static final String PROGRAM_B58 = "ComputeBudget111111111111111111111111111111";
  private static final String TABLE_B58 = "SysvarC1ock11111111111111111111111111111111";

  private static String instructionJson(final String programId) {
    return """
        {"programId":"%s",\
        "accounts":[{"pubkey":"%s","isSigner":true,"isWritable":true},\
        {"pubkey":"%s","isSigner":false,"isWritable":false}],\
        "data":"AQID"}""".formatted(programId, WALLET_B58, TABLE_B58);
  }

  private static JsonIterator ji(final String json) {
    return JsonIterator.parse(json.getBytes(UTF_8));
  }

  /// Each account flag combination maps to a different `AccountMeta` factory, so
  /// the parser's four-way branch is driven end to end.
  @Test
  void accountFlagsSelectTheRightMetaKind() {
    final String template = """
        {"pubkey":"%s","isSigner":%s,"isWritable":%s}""";

    final var writableSigner = JupiterSwapInstructions.parseInstruction(ji(
        """
            {"programId":"%s","accounts":[%s],"data":"AQ=="}"""
            .formatted(PROGRAM_B58, template.formatted(WALLET_B58, "true", "true"))));
    assertTrue(writableSigner.accounts().getFirst().signer());
    assertTrue(writableSigner.accounts().getFirst().write());

    final var readOnlySigner = JupiterSwapInstructions.parseInstruction(ji(
        """
            {"programId":"%s","accounts":[%s],"data":"AQ=="}"""
            .formatted(PROGRAM_B58, template.formatted(WALLET_B58, "true", "false"))));
    assertTrue(readOnlySigner.accounts().getFirst().signer());
    assertFalse(readOnlySigner.accounts().getFirst().write());

    final var writable = JupiterSwapInstructions.parseInstruction(ji(
        """
            {"programId":"%s","accounts":[%s],"data":"AQ=="}"""
            .formatted(PROGRAM_B58, template.formatted(WALLET_B58, "false", "true"))));
    assertFalse(writable.accounts().getFirst().signer());
    assertTrue(writable.accounts().getFirst().write());

    final var readOnly = JupiterSwapInstructions.parseInstruction(ji(
        """
            {"programId":"%s","accounts":[%s],"data":"AQ=="}"""
            .formatted(PROGRAM_B58, template.formatted(WALLET_B58, "false", "false"))));
    assertFalse(readOnly.accounts().getFirst().signer());
    assertFalse(readOnly.accounts().getFirst().write());

    // unknown fields are skipped rather than derailing the parse
    final var extra = JupiterSwapInstructions.parseInstruction(ji(
        """
            {"unknown":123,"programId":"%s","accounts":[],"data":"AQ==","alsoUnknown":{"a":[1]}}"""
            .formatted(PROGRAM_B58)));
    assertEquals(PROGRAM_B58, extra.programId().publicKey().toBase58());

    // ... at every nesting level: inside an account object, in the full
    // instructions response, and in the swap-instruction wrapper — each parser
    // has its own skip, and a dropped one misreads every field after it
    final var accountExtra = JupiterSwapInstructions.parseInstruction(ji(
        """
            {"programId":"%s","accounts":[{"unknownAcct":{"n":[1]},"pubkey":"%s",\
            "isSigner":true,"unknownMid":2.5,"isWritable":true,"unknownTail":false}],"data":"AQ=="}"""
            .formatted(PROGRAM_B58, WALLET_B58)));
    assertEquals(WALLET_B58, accountExtra.accounts().getFirst().publicKey().toBase58());
    assertTrue(accountExtra.accounts().getFirst().signer());
    assertTrue(accountExtra.accounts().getFirst().write());

    final var response = JupiterSwapInstructions.parseInstructions(ji(
        """
            {"unknownLeading":{"a":1},"computeBudgetInstructions":[],"setupInstructions":[],\
            "unknownMid":[true],"swapInstruction":%s,"cleanupInstruction":null,\
            "otherInstructions":[],"addressLookupTableAddresses":["%s"],"unknownTrailing":"x"}"""
            .formatted(instructionJson(PROGRAM_B58), TABLE_B58)));
    assertEquals(PROGRAM_B58, response.swapInstruction().programId().publicKey().toBase58());
    assertEquals(TABLE_B58, response.addressLookupTableAddresses().getFirst().toBase58());

    final var swapIx = JupiterSwapIx.parse(ji(
        """
            {"unknownLeading":0,"swapInstruction":%s,"unknownMid":{"z":[]},\
            "addressLookupTableAddresses":["%s"],"unknownTrailing":[1]}"""
            .formatted(instructionJson(PROGRAM_B58), TABLE_B58)));
    assertEquals(PROGRAM_B58, swapIx.swapInstruction().programId().publicKey().toBase58());
    assertEquals(TABLE_B58, swapIx.addressLookupTableAddresses().iterator().next().toBase58());
    assertArrayEquals(new byte[]{1}, extra.data());
  }

  /// An empty array collapses to the shared empty list rather than allocating.
  @Test
  void anEmptyInstructionListIsTheSharedConstant() {
    assertTrue(JupiterSwapInstructions.parseInstructionsList(ji("[]")).isEmpty());
    assertSame(
        JupiterSwapInstructions.parseInstructionsList(ji("[]")),
        JupiterSwapInstructions.parseInstructionsList(ji("[]"))
    );

    final var one = JupiterSwapInstructions.parseInstructionsList(
        ji("[" + instructionJson(PROGRAM_B58) + "]"));
    assertEquals(1, one.size());
  }

  /// `parseSwapInstruction` and `parseLookupTables` scan forward for their field
  /// and, on a miss, rewind to the start and scan again — so a field positioned
  /// *before* the cursor is still found. Both orderings are exercised, plus the
  /// genuinely-absent case that must survive the second miss.
  @Test
  void fieldLookupRewindsWhenTheFieldPrecedesTheCursor() {
    final String swapField = "\"swapInstruction\":" + instructionJson(PROGRAM_B58);
    final String tablesField = "\"addressLookupTableAddresses\":[\"" + TABLE_B58 + "\"]";

    // swap field first, then the tables field: finding the tables requires no rewind
    final var forward = ji("{" + swapField + "," + tablesField + "}");
    assertNotNull(JupiterSwapInstructions.parseSwapInstruction(forward));

    // tables first: locating the swap instruction requires the rewind
    final var backward = ji("{" + tablesField + "," + swapField + "}");
    assertNotNull(JupiterSwapInstructions.parseSwapInstruction(backward));

    // genuinely absent -> null, after both the forward scan and the rewind fail
    assertNull(JupiterSwapInstructions.parseSwapInstruction(ji("{" + tablesField + "}")));

    // the same shape for the lookup tables
    assertEquals(1, JupiterSwapInstructions.parseLookupTables(
        ji("{" + swapField + "," + tablesField + "}")).size()
    );
    assertEquals(1, JupiterSwapInstructions.parseLookupTables(
        ji("{" + tablesField + "," + swapField + "}")).size()
    );
    assertTrue(JupiterSwapInstructions.parseLookupTables(ji("{" + swapField + "}")).isEmpty());
  }

  /// The whole-response parse, including a null cleanup instruction, which
  /// Jupiter sends as a literal `null` rather than omitting the field.
  @Test
  void parsesAFullResponseWithANullCleanup() {
    final var json = """
        {"computeBudgetInstructions":[%s],\
        "setupInstructions":[],\
        "swapInstruction":%s,\
        "cleanupInstruction":null,\
        "otherInstructions":[],\
        "addressLookupTableAddresses":["%s"]}"""
        .formatted(instructionJson(PROGRAM_B58), instructionJson(PROGRAM_B58), TABLE_B58);

    final var parsed = JupiterSwapInstructions.parseInstructions(ji(json));

    assertEquals(1, parsed.computeBudgetInstructions().size());
    assertTrue(parsed.setupInstructions().isEmpty());
    assertNotNull(parsed.swapInstruction());
    assertNull(parsed.cleanupInstruction(), "an explicit JSON null is not an instruction");
    assertTrue(parsed.otherInstructions().isEmpty());
    assertEquals(1, parsed.addressLookupTableAddresses().size());
  }

  /// A present cleanup instruction is parsed into its own slot — Jupiter sends
  /// one whenever wrapped SOL has to be closed. A dropped `cleanupInstruction`
  /// branch silently skips it and the transaction leaks the wSOL account.
  @Test
  void parsesAFullResponseWithAPresentCleanup() {
    final String cleanupProgram = TABLE_B58; // any valid base58, distinct from PROGRAM_B58
    final var json = """
        {"computeBudgetInstructions":[],\
        "setupInstructions":[],\
        "swapInstruction":%s,\
        "cleanupInstruction":%s,\
        "otherInstructions":[],\
        "addressLookupTableAddresses":[]}"""
        .formatted(instructionJson(PROGRAM_B58), instructionJson(cleanupProgram));

    final var parsed = JupiterSwapInstructions.parseInstructions(ji(json));
    assertNotNull(parsed.cleanupInstruction());
    assertEquals(cleanupProgram, parsed.cleanupInstruction().programId().publicKey().toBase58());
  }

  /// The rewind is only *needed* when the cursor already sits past the field —
  /// a fresh iterator finds any field by scanning forward. These cases drive
  /// the retry to a successful find, and pin which occurrence wins when the
  /// field appears twice: the cursor-forward one, not a restart-from-zero one.
  @Test
  void fieldLookupRetrySucceedsFromAnAdvancedCursor() {
    final String swapField = "\"swapInstruction\":" + instructionJson(PROGRAM_B58);
    final String tablesField = "\"addressLookupTableAddresses\":[\"" + TABLE_B58 + "\"]";

    // consume past the swap field first: the second lookup must rewind and find it
    final var swapBehind = ji("{" + swapField + "," + tablesField + "}");
    assertEquals(1, JupiterSwapInstructions.parseLookupTables(swapBehind).size());
    assertNotNull(JupiterSwapInstructions.parseSwapInstruction(swapBehind),
        "the swap instruction sits before the cursor and is found only via the rewind"
    );

    // and symmetrically for the lookup tables
    final var tablesBehind = ji("{" + tablesField + "," + swapField + "}");
    assertNotNull(JupiterSwapInstructions.parseSwapInstruction(tablesBehind));
    assertEquals(1, JupiterSwapInstructions.parseLookupTables(tablesBehind).size(),
        "the tables sit before the cursor and are found only via the rewind"
    );

    // two occurrences with the cursor between them: the forward scan wins, so
    // the second occurrence is returned — a retry-always mutant restarts at
    // zero and resurrects the first
    final String firstSwap = "\"swapInstruction\":" + instructionJson(PROGRAM_B58);
    final String secondSwap = "\"swapInstruction\":" + instructionJson(TABLE_B58);
    final var twoSwaps = ji("{" + firstSwap + "," + secondSwap + "}");
    assertEquals(PROGRAM_B58,
        JupiterSwapInstructions.parseSwapInstruction(twoSwaps).programId().publicKey().toBase58()
    );
    assertEquals(TABLE_B58,
        JupiterSwapInstructions.parseSwapInstruction(twoSwaps).programId().publicKey().toBase58(),
        "the cursor-forward occurrence wins"
    );

    final String firstTables = "\"addressLookupTableAddresses\":[\"" + TABLE_B58 + "\"]";
    final String secondTables = "\"addressLookupTableAddresses\":[\"" + PROGRAM_B58 + "\",\"" + TABLE_B58 + "\"]";
    final var twoTables = ji("{" + firstTables + "," + secondTables + "}");
    assertEquals(1, JupiterSwapInstructions.parseLookupTables(twoTables).size());
    assertEquals(2, JupiterSwapInstructions.parseLookupTables(twoTables).size(),
        "the cursor-forward occurrence wins"
    );
  }
}
