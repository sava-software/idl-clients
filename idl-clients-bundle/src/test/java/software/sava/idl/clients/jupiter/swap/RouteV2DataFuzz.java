package software.sava.idl.clients.jupiter.swap;

import software.sava.idl.clients.core.gen.RustEnum;
import software.sava.idl.clients.core.gen.SerDe;
import software.sava.idl.clients.jupiter.swap.gen.JupiterProgram;
import software.sava.idl.clients.jupiter.swap.gen.types.RoutePlanStepV2;

import java.lang.reflect.RecordComponent;
import java.util.Arrays;
import java.util.function.Function;

import static software.sava.idl.clients.jupiter.swap.gen.JupiterProgram.*;

/// Jazzer entry point exercising the Jupiter v2 route instruction parsers. The first
/// byte selects the discriminator (bit 0 for shared accounts and bit 7 for attestation).
/// The harness writes the discriminator so coverage does not require an 8-byte magic value.
/// The rest of the input is the instruction payload.
///
/// Any payload either parses — in which case RouteV2Data must agree with the generated
/// ix record, and write/read must reach a byte-identical fixed point — or is rejected
/// with a runtime exception. Unknown top-level Swap ordinals fail while the route plan
/// is read; unknown nested Rust-enum ordinals in fixed-size records survive as null, so
/// the harness rejects those sentinels explicitly before asking the generated record to
/// write itself.
///
/// Deliberately has no Jazzer imports so it compiles with the regular test sources;
/// the raw `byte[]` signature is all the driver needs.
///
/// Run with `./gradlew :idl-clients-bundle:fuzzRouteV2 [-PmaxFuzzTime=<seconds>]`.
public final class RouteV2DataFuzz {

  private static int variant(final byte[] data) {
    return data[0] & 0x81;
  }

  /// The instruction data an input stands for: the discriminator its first byte selects, then
  /// the rest of the input. Tests read a seed through it, outside the catch below.
  static byte[] instructionData(final byte[] data) {
    final var discriminator = switch (variant(data)) {
      case 0 -> ROUTE_V_2_DISCRIMINATOR;
      case 1 -> SHARED_ACCOUNTS_ROUTE_V_2_DISCRIMINATOR;
      case 0x80 -> ROUTE_WITH_ATTESTATION_DISCRIMINATOR;
      case 0x81 -> SHARED_ACCOUNTS_ROUTE_WITH_ATTESTATION_DISCRIMINATOR;
      default -> throw new AssertionError("Invalid route selector");
    };
    final byte[] ix = new byte[discriminator.length() + data.length - 1];
    discriminator.write(ix, 0);
    System.arraycopy(data, 1, ix, discriminator.length(), data.length - 1);
    return ix;
  }

  public static void fuzzerTestOneInput(final byte[] data) {
    if (data.length == 0) {
      return;
    }
    final byte[] ix = instructionData(data);

    final RouteV2Data route;
    try {
      route = RouteV2Data.readData(ix, 0);
    } catch (final RuntimeException rejected) {
      // Truncation, an invalid option tag, an unbacked length prefix, or an unknown
      // Swap ordinal: every RuntimeException from parsing is a documented rejection.
      return;
    }
    if (hasUnknownNestedVariant(route.routePlan())) {
      return;
    }

    switch (variant(data)) {
      case 0 -> {
        final var ixData = JupiterProgram.RouteV2IxData.read(ix, 0);
        expectProjection(route, ixData.inAmount(), ixData.quotedOutAmount(), ixData.slippageBps(),
            ixData.platformFeeBps(), ixData.positiveSlippageBps(), ixData.routePlan()
        );
        expectRoundTrip(ixData, bytes -> JupiterProgram.RouteV2IxData.read(bytes, 0),
            JupiterProgram.RouteV2IxData::routePlan
        );
      }
      case 1 -> {
        final var ixData = JupiterProgram.SharedAccountsRouteV2IxData.read(ix, 0);
        expectProjection(route, ixData.inAmount(), ixData.quotedOutAmount(), ixData.slippageBps(),
            ixData.platformFeeBps(), ixData.positiveSlippageBps(), ixData.routePlan()
        );
        expectRoundTrip(ixData, bytes -> JupiterProgram.SharedAccountsRouteV2IxData.read(bytes, 0),
            JupiterProgram.SharedAccountsRouteV2IxData::routePlan
        );
      }
      case 0x80 -> {
        final var ixData = JupiterProgram.RouteWithAttestationIxData.read(ix, 0);
        expectProjection(route, ixData.inAmount(), ixData.quotedOutAmount(), ixData.slippageBps(),
            ixData.platformFeeBps(), ixData.positiveSlippageBps(), ixData.routePlan()
        );
        expectRoundTrip(ixData, bytes -> JupiterProgram.RouteWithAttestationIxData.read(bytes, 0),
            JupiterProgram.RouteWithAttestationIxData::routePlan
        );
      }
      case 0x81 -> {
        final var ixData = JupiterProgram.SharedAccountsRouteWithAttestationIxData.read(ix, 0);
        expectProjection(route, ixData.inAmount(), ixData.quotedOutAmount(), ixData.slippageBps(),
            ixData.platformFeeBps(), ixData.positiveSlippageBps(), ixData.routePlan()
        );
        expectRoundTrip(ixData, bytes -> JupiterProgram.SharedAccountsRouteWithAttestationIxData.read(bytes, 0),
            JupiterProgram.SharedAccountsRouteWithAttestationIxData::routePlan
        );
      }
      default -> throw new AssertionError("Invalid route selector");
    }
  }

  private static void expectProjection(final RouteV2Data route,
                                       final long inAmount,
                                       final long quotedOutAmount,
                                       final int slippageBps,
                                       final int platformFeeBps,
                                       final int positiveSlippageBps,
                                       final RoutePlanStepV2[] routePlan) {
    if (route.inAmount() != inAmount
        || route.quotedOutAmount() != quotedOutAmount
        || route.slippageBps() != slippageBps
        || route.platformFeeBps() != platformFeeBps
        || route.positiveSlippageBps() != positiveSlippageBps) {
      throw new IllegalStateException("RouteV2Data disagrees with the generated ix record for: " + route);
    }
    expectSameRoutePlan(routePlan, route.routePlan());
  }

  private static <T extends SerDe> void expectRoundTrip(final T original,
                                                        final Function<byte[], T> read,
                                                        final Function<T, RoutePlanStepV2[]> routePlan) {
    final byte[] canonical = writeChecked(original);
    final var reRead = read.apply(canonical);
    expectSameRoutePlan(routePlan.apply(original), routePlan.apply(reRead));
    expectFixedPoint(canonical, writeChecked(reRead));
  }

  private static byte[] writeChecked(final SerDe ixData) {
    final int length = ixData.l();
    final byte[] out = new byte[length];
    final int wrote = ixData.write(out, 0);
    if (wrote != length) {
      throw new IllegalStateException("write returned " + wrote + " but l() is " + length);
    }
    return out;
  }

  private static final ClassValue<RecordComponent[]> RECORD_COMPONENTS = new ClassValue<>() {
    @Override
    protected RecordComponent[] computeValue(final Class<?> type) {
      return type.isRecord() ? type.getRecordComponents() : new RecordComponent[0];
    }
  };

  /// SerDeUtil deliberately maps unknown enum ordinals to null for forward
  /// compatibility. A fixed-size generated record can carry that sentinel through
  /// read() and l(), but it still cannot be serialized. Walk the acyclic generated
  /// record graph and classify only null Rust-enum components as unsupported; optional
  /// null records remain valid. Reflection failures are harness failures, not malformed
  /// input, and therefore escape as AssertionError.
  private static boolean hasUnknownNestedVariant(final Object value) {
    if (value == null) {
      return false;
    }
    if (value instanceof Object[] array) {
      for (final var element : array) {
        if (hasUnknownNestedVariant(element)) {
          return true;
        }
      }
      return false;
    }
    for (final var component : RECORD_COMPONENTS.get(value.getClass())) {
      final Object componentValue;
      try {
        componentValue = component.getAccessor().invoke(value);
      } catch (final ReflectiveOperationException reflectionFailure) {
        throw new AssertionError("Could not inspect " + component, reflectionFailure);
      }
      if (componentValue == null && RustEnum.class.isAssignableFrom(component.getType())) {
        return true;
      }
      if (componentValue != null && hasUnknownNestedVariant(componentValue)) {
        return true;
      }
    }
    return false;
  }

  /// Catches value corruption that stays size-aligned — e.g. a variant whose write
  /// drops the ordinal deserializes as variant 0 without shifting any offsets.
  private static void expectSameRoutePlan(final RoutePlanStepV2[] original, final RoutePlanStepV2[] reRead) {
    if (original.length != reRead.length) {
      throw new IllegalStateException("route plan length did not round trip: "
          + original.length + " -> " + reRead.length);
    }
    for (int i = 0; i < original.length; ++i) {
      final var o = original[i].swap();
      final var r = reRead[i].swap();
      if (o.ordinal() != r.ordinal() || o.l() != r.l()) {
        throw new IllegalStateException(String.format(
            "route plan step %d did not round trip: %s -> %s", i, o, r
        ));
      }
    }
  }

  private static void expectFixedPoint(final byte[] first, final byte[] second) {
    if (!Arrays.equals(first, second)) {
      throw new IllegalStateException("write/read did not reach a byte-identical fixed point");
    }
  }

  private RouteV2DataFuzz() {
  }
}
