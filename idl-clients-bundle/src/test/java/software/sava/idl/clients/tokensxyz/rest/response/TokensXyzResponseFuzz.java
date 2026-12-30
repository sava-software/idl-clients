package software.sava.idl.clients.tokensxyz.rest.response;

import systems.comodal.jsoniter.JsonIterator;

import java.util.List;
import java.util.function.Function;

/// Jazzer entry point for the tokens.xyz response parsers. Each input goes to all of them.
///
/// Any body either parses or is refused with a `RuntimeException`, and one that parses does so again to an equal value.
/// A variant that parses has a mint or none, or an address that is refused the same way.
public final class TokensXyzResponseFuzz {

  private static final List<Function<JsonIterator, ?>> PARSERS = List.of(
      ji -> ji.skipUntil("chains").readList(TokenChain::parse),
      AssetPage::parse,
      Asset::parse,
      AssetVariantPage::parse,
      VariantLookup::parse,
      VariantBatch::parse,
      TokenSearch::parse,
      TokenResolution::parse,
      TokenListPage::parse,
      TokenListDetail::parse,
      TokenListUnion::parse,
      SlugAvailability::parse,
      RegistryPage::parse,
      RegistryEntry::parse
  );

  public static void fuzzerTestOneInput(final byte[] json) {
    if (json.length == 0) {
      return;
    }
    for (final var parser : PARSERS) {
      final Object parsed;
      try {
        parsed = parser.apply(JsonIterator.parse(json));
      } catch (final RuntimeException refused) {
        continue;
      }
      if (!parsed.equals(parser.apply(JsonIterator.parse(json)))) {
        throw new IllegalStateException("the same body parsed to two values");
      }
      if (parsed instanceof VariantLookup(final var variant, _) && variant != null && variant.address() != null) {
        try {
          variant.solanaMint();
        } catch (final RuntimeException invalidAddress) {
          // the API's address is kept as sent, so only this reads it
        }
      }
    }
  }

  private TokensXyzResponseFuzz() {
  }
}
