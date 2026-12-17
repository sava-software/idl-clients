package software.sava.idl.clients.spl.programmatic_signer;

import software.sava.core.accounts.PublicKey;
import software.sava.core.accounts.meta.AccountMeta;
import software.sava.core.encoding.CompactU16Encoding;
import software.sava.core.tx.Instruction;

import java.io.ByteArrayOutputStream;
import java.util.Arrays;
import java.util.List;

/// The v1 message fixtures and `Execute` reconstruction are independent of the client under test.
final class TestMessages {

  record Compiled(int programIndex, byte[] data, int... accounts) {
  }

  static PublicKey key(final int fill) {
    final byte[] bytes = new byte[PublicKey.PUBLIC_KEY_LENGTH];
    Arrays.fill(bytes, (byte) fill);
    return PublicKey.createPubKey(bytes);
  }

  /// solana-message 5.1.0's `v1::Message::serialize`, for a message with no configuration values.
  static byte[] message(final int numRequiredSignatures,
                        final int numReadonlySigned,
                        final int numReadonlyUnsigned,
                        final byte[] lifetime,
                        final List<PublicKey> keys,
                        final Compiled... instructions) {
    final var out = new ByteArrayOutputStream();
    out.write(0x81);
    out.write(numRequiredSignatures);
    out.write(numReadonlySigned);
    out.write(numReadonlyUnsigned);
    out.writeBytes(new byte[4]);
    out.writeBytes(lifetime);
    out.write(instructions.length);
    out.write(keys.size());
    for (final var key : keys) {
      out.writeBytes(key.toByteArray());
    }
    for (final var instruction : instructions) {
      out.write(instruction.programIndex());
      out.write(instruction.accounts().length);
      out.write(instruction.data().length);
      out.write(instruction.data().length >>> 8);
    }
    for (final var instruction : instructions) {
      for (final int account : instruction.accounts()) {
        out.write(account);
      }
      out.writeBytes(instruction.data());
    }
    return out.toByteArray();
  }

  /// The message `process_execute` rebuilds: `Execute`'s data as `core/src/instruction.rs` of
  /// solana-program/programmatic-signer lays it out, over the instruction's accounts in order.
  static byte[] rebuild(final Instruction execute) {
    final byte[] data = execute.copyData();
    int i = 0;
    if (data[i++] != 3) {
      throw new IllegalStateException("not Execute");
    }
    i += 1 + (data[i] & 0xFF) * 65;
    i += 1 + (data[i] & 0xFF);
    final int numRequiredSignatures = data[i++] & 0xFF;
    final int numReadonlySigned = data[i++] & 0xFF;
    final int numReadonlyUnsigned = data[i++] & 0xFF;
    final byte[] expectedNonce = Arrays.copyOfRange(data, i, i + 32);
    i += 32;
    final var instructions = new Compiled[data[i++] & 0xFF];
    for (int ix = 0; ix < instructions.length; ++ix) {
      final int programIndex = data[i++] & 0xFF;
      final int[] accounts = new int[shortU16(data, i)];
      i += CompactU16Encoding.getByteLen(accounts.length);
      for (int a = 0; a < accounts.length; ++a) {
        accounts[a] = data[i++] & 0xFF;
      }
      final int dataLength = shortU16(data, i);
      i += CompactU16Encoding.getByteLen(dataLength);
      instructions[ix] = new Compiled(programIndex, Arrays.copyOfRange(data, i, i + dataLength), accounts);
      i += dataLength;
    }
    if (i != data.length) {
      throw new IllegalStateException(data.length - i + " bytes follow Execute's instructions");
    }
    return message(
        numRequiredSignatures, numReadonlySigned, numReadonlyUnsigned, expectedNonce,
        execute.accounts().stream().map(AccountMeta::publicKey).toList(),
        instructions
    );
  }

  /// The program's ShortU16 refuses a length written in more bytes than it needs.
  private static int shortU16(final byte[] data, final int offset) {
    final int length = CompactU16Encoding.decode(data, offset);
    if (CompactU16Encoding.getByteLen(data, offset) != CompactU16Encoding.getByteLen(length)) {
      throw new IllegalStateException("the length " + length + " is not written in its shortest form");
    }
    return length;
  }

  private TestMessages() {
  }
}
