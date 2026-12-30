package software.sava.idl.clients.tokensxyz.rest.response;

import software.sava.core.accounts.PublicKey;
import software.sava.rpc.json.PublicKeyEncoding;
import systems.comodal.jsoniter.FieldIndexPredicate;
import systems.comodal.jsoniter.FieldMatcher;
import systems.comodal.jsoniter.JsonIterator;

import java.util.function.Supplier;

/// A row of the Solana Foundation's asset registry. Credit Allium for `alliumClass` and `alliumValueUsd`, and RWA.xyz for
/// `rwaClass` and `rwaValueUsd`, where you display them.
///
/// @param hasTokenPage whether the mint is registered with tokens.xyz, which is when `assetId` is set
/// @param group        the first of three levels, followed by `category` and `assetClass`
/// @param marketCapUsd from CoinGecko
/// @param rank         the registry's own order, from 0, which is not by market cap
public record RegistryToken(PublicKey mint,
                            String symbol,
                            String name,
                            String logoURI,
                            boolean hasTokenPage,
                            String assetId,
                            String group,
                            String category,
                            String assetClass,
                            String alliumClass,
                            double alliumValueUsd,
                            String rwaClass,
                            double rwaValueUsd,
                            double marketCapUsd,
                            int rank) {

  public static RegistryToken parse(final JsonIterator ji) {
    return ji.parseObject(Parser.FIELDS, new Parser());
  }

  static final class Parser implements FieldIndexPredicate, Supplier<RegistryToken> {

    static final FieldMatcher FIELDS = FieldMatcher.of(
        "mint",
        "symbol",
        "name",
        "logoURI",
        "hasTokenPage",
        "assetId",
        "group",
        "category",
        "assetClass",
        "alliumClass",
        "alliumValueUsd",
        "rwaClass",
        "rwaValueUsd",
        "marketCapUsd",
        "rank"
    );

    private PublicKey mint;
    private String symbol;
    private String name;
    private String logoURI;
    private boolean hasTokenPage;
    private String assetId;
    private String group;
    private String category;
    private String assetClass;
    private String alliumClass;
    private double alliumValueUsd = Double.NaN;
    private String rwaClass;
    private double rwaValueUsd = Double.NaN;
    private double marketCapUsd = Double.NaN;
    private int rank;

    @Override
    public RegistryToken get() {
      return new RegistryToken(
          mint,
          symbol,
          name,
          logoURI,
          hasTokenPage,
          assetId,
          group,
          category,
          assetClass,
          alliumClass,
          alliumValueUsd,
          rwaClass,
          rwaValueUsd,
          marketCapUsd,
          rank
      );
    }

    @Override
    public boolean test(final int fieldIndex, final JsonIterator ji) {
      switch (fieldIndex) {
        case 0 -> mint = PublicKeyEncoding.parseBase58Encoded(ji);
        case 1 -> symbol = ji.readString();
        case 2 -> name = ji.readString();
        case 3 -> logoURI = ji.readString();
        case 4 -> hasTokenPage = ji.readBooleanOr(false);
        case 5 -> assetId = ji.readString();
        case 6 -> group = ji.readString();
        case 7 -> category = ji.readString();
        case 8 -> assetClass = ji.readString();
        case 9 -> alliumClass = ji.readString();
        case 10 -> alliumValueUsd = ji.readDoubleOr(Double.NaN);
        case 11 -> rwaClass = ji.readString();
        case 12 -> rwaValueUsd = ji.readDoubleOr(Double.NaN);
        case 13 -> marketCapUsd = ji.readDoubleOr(Double.NaN);
        case 14 -> rank = ji.readInt();
        default -> ji.skip();
      }
      return true;
    }
  }
}
