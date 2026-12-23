package software.sava.idl.clients.meteora;

import software.sava.core.accounts.ProgramDerivedAddress;
import software.sava.core.accounts.PublicKey;
import software.sava.core.encoding.ByteUtil;
import software.sava.idl.clients.core.gen.SerDeUtil;
import software.sava.idl.clients.meteora.dlmm.gen.LbClmmPDAs;

import java.util.Arrays;
import java.util.List;

import static java.nio.charset.StandardCharsets.US_ASCII;

public final class MeteoraPDAs {

  // Every LbPair flavour seeds its two mints as min then max, and the program orders them as Rust
  // orders `Pubkey`: by unsigned bytes (`min`/`max` in dlmm-sdk's commons/src/pda.rs).

  private static final byte[] ILM_BASE_KEY = PublicKey.fromBase58Encoded("MFGQxwAmB91SwuYX36okv2Qmdc9aMuHTwWGUrp4AtB1").toByteArray();

  public static ProgramDerivedAddress lbPairPDA(final PublicKey xMint,
                                                final PublicKey yMint,
                                                final int binStep,
                                                final int baseFactor,
                                                final PublicKey programId) {
    final PublicKey minKey;
    final PublicKey maxKey;
    if (Arrays.compareUnsigned(xMint.toByteArray(), yMint.toByteArray()) < 0) {
      minKey = xMint;
      maxKey = yMint;
    } else {
      minKey = yMint;
      maxKey = xMint;
    }

    final byte[] binStepBytes = new byte[Short.BYTES];
    ByteUtil.putInt16LE(binStepBytes, 0, binStep);
    final byte[] baseFactorBytes = new byte[Short.BYTES];
    ByteUtil.putInt16LE(baseFactorBytes, 0, baseFactor);

    return PublicKey.findProgramAddress(List.of(
            minKey.toByteArray(),
            maxKey.toByteArray(),
            binStepBytes,
            baseFactorBytes
        ), programId
    );
  }

  public static ProgramDerivedAddress customizablePermissionlessLbPairPDA(final PublicKey xMint,
                                                                          final PublicKey yMint,
                                                                          final PublicKey programId) {
    final PublicKey minKey;
    final PublicKey maxKey;
    if (Arrays.compareUnsigned(xMint.toByteArray(), yMint.toByteArray()) < 0) {
      minKey = xMint;
      maxKey = yMint;
    } else {
      minKey = yMint;
      maxKey = xMint;
    }

    return PublicKey.findProgramAddress(List.of(
            ILM_BASE_KEY,
            minKey.toByteArray(),
            maxKey.toByteArray()
        ), programId
    );
  }

  public static ProgramDerivedAddress permissionLbPairPDA(final PublicKey baseKey,
                                                          final PublicKey xMint,
                                                          final PublicKey yMint,
                                                          final int binStep,
                                                          final PublicKey programId) {
    final PublicKey minKey;
    final PublicKey maxKey;
    if (Arrays.compareUnsigned(xMint.toByteArray(), yMint.toByteArray()) < 0) {
      minKey = xMint;
      maxKey = yMint;
    } else {
      minKey = yMint;
      maxKey = xMint;
    }

    final byte[] binStepBytes = new byte[Short.BYTES];
    ByteUtil.putInt16LE(binStepBytes, 0, binStep);

    return PublicKey.findProgramAddress(List.of(
            baseKey.toByteArray(),
            minKey.toByteArray(),
            maxKey.toByteArray(),
            binStepBytes
        ), programId
    );
  }

  public static ProgramDerivedAddress positionPDA(final PublicKey lbPair,
                                                  final PublicKey baseKey,
                                                  final int lowerBinId,
                                                  final int width,
                                                  final PublicKey programId) {
    return LbClmmPDAs.positionPDA(
        programId,
        lbPair,
        baseKey,
        SerDeUtil.int32LESeed(lowerBinId),
        SerDeUtil.int32LESeed(width)
    );
  }

  public static ProgramDerivedAddress binArrayPdA(final PublicKey lbPair,
                                                  final int binArrayIndex,
                                                  final PublicKey programId) {
    return LbClmmPDAs.binArrayPDA(programId, lbPair, SerDeUtil.int64LESeed(binArrayIndex));
  }

  public static ProgramDerivedAddress reservePDA(final PublicKey lbPair,
                                                 final PublicKey tokenMint,
                                                 final PublicKey programId) {
    return PublicKey.findProgramAddress(List.of(
            lbPair.toByteArray(),
            tokenMint.toByteArray()
        ), programId
    );
  }

  public static ProgramDerivedAddress rewardVaultPDA(final PublicKey lbPair,
                                                     final long rewardIndex,
                                                     final PublicKey programId) {
    return LbClmmPDAs.rewardVaultPDA(programId, lbPair, SerDeUtil.int64LESeed(rewardIndex));
  }

  public static ProgramDerivedAddress presetParameterPDA(final int ixIndex,
                                                         final PublicKey programId) {
    final byte[] ixIndexBytes = new byte[Short.BYTES];
    ByteUtil.putInt16LE(ixIndexBytes, 0, ixIndex);
    return LbClmmPDAs.presetParameterPDA(programId, ixIndexBytes);
  }

  public static ProgramDerivedAddress lbPairWithPresetParamPDA(final PublicKey presetParameter,
                                                               final PublicKey xMint,
                                                               final PublicKey yMint,
                                                               final PublicKey programId) {
    final PublicKey minKey;
    final PublicKey maxKey;
    if (Arrays.compareUnsigned(xMint.toByteArray(), yMint.toByteArray()) < 0) {
      minKey = xMint;
      maxKey = yMint;
    } else {
      minKey = yMint;
      maxKey = xMint;
    }

    return PublicKey.findProgramAddress(List.of(
            presetParameter.toByteArray(),
            minKey.toByteArray(),
            maxKey.toByteArray()
        ), programId
    );
  }

  /// The account the program signs its events with; its IDL declares no seeds for it
  /// (`derive_event_authority_pda` in dlmm-sdk's commons/src/pda.rs).
  public static ProgramDerivedAddress eventAuthorityPDA(final PublicKey programId) {
    return PublicKey.findProgramAddress(List.of("__event_authority".getBytes(US_ASCII)), programId);
  }

  private MeteoraPDAs() {
  }
}
