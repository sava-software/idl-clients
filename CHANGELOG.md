# Changelog

## [25.21.2](https://github.com/sava-software/idl-clients/compare/25.21.1...25.21.2) (2026-12-31)


### ⚠ BREAKING CHANGES

* **tokensxyz:** Asset.advisories() can be null. Check for null, which means unknown, before reading the list.

### Features

* **kamino:** follow the Kamino Lend 1.30.0 deploy ([08410ce](https://github.com/sava-software/idl-clients/commit/08410ce008e0bde4d41b762b97c5bdac1273b53c))


### Bug Fixes

* **tokensxyz:** tell missing advisories apart from none ([0355183](https://github.com/sava-software/idl-clients/commit/035518309ca424ab3203e9f27eb9e23086dc5ebc))

## [25.21.1](https://github.com/sava-software/idl-clients/compare/25.21.0...25.21.1) (2026-12-30)


### ⚠ BREAKING CHANGES

* **jupiter:** Swap requests can only ask for v1 transactions. Drop `transactionVersion(...)` and `maxSupportedTransactionVersion(...)` from builder calls, and v0 or `maxBytes` from JSON templates; the accessors stay. `JupiterSwapInstructions` no longer assembles transactions: use `buildSwap` or `order`. `JupiterSwapRouteStep` and `JupiterTokenV2` have new components. ([56749a5](https://github.com/sava-software/idl-clients/commit/56749a5a62b190c24c0889bd0320361552ff6bd4), [70d9cf8](https://github.com/sava-software/idl-clients/commit/70d9cf89a1ab1140bb94c29688bbdb311c91de3e))
* **scope:** Kamino's published IDL drops several entry fields, `ChainlinkStatusEntry` and some generated types, and several `ScopeProgram` methods now take `SolanaAccounts`. `ScopeProgramClient` is unchanged. The commit lists every name. ([052e8fa](https://github.com/sava-software/idl-clients/commit/052e8fa93851e9d9a99514766118d703c81c50ce))
* **memo:** `MemoProgram` methods that take `SolanaAccounts` now invoke Memo v4. Pass `solanaAccounts.invokedMemoProgramV2()` where v4 does not work yet, such as LiteSVM and local validators. ([051440c](https://github.com/sava-software/idl-clients/commit/051440cf11f7330cdece4c42c9347f5a00c72eb3))

### Features

* **jupiter-swap:** support the Magpi swap and Manifest candidate variants ([cb0a618](https://github.com/sava-software/idl-clients/commit/cb0a618167ff78651947c575f7af0c791e49004e))
* **jupiter:** control Dynamic Swap and build custom swaps with v1 ([56749a5](https://github.com/sava-software/idl-clients/commit/56749a5a62b190c24c0889bd0320361552ff6bd4))
* **kamino:** follow the Kamino Lend 1.29.0 deploy ([79f055c](https://github.com/sava-software/idl-clients/commit/79f055c89a9b19c7203de4feb0881afe9b9ce2e9))
* **memo:** build memos for the Memo v4 program by default ([051440c](https://github.com/sava-software/idl-clients/commit/051440cf11f7330cdece4c42c9347f5a00c72eb3))
* **metaplex:** sync Metaplex Token Metadata IDL ([1d6e5ae](https://github.com/sava-software/idl-clients/commit/1d6e5aec1d8c5d11d48e8a26ba5c4e24ef07274c))
* **meteora:** follow the Meteora DLMM 0.13.1 deploy ([256b37e](https://github.com/sava-software/idl-clients/commit/256b37e3884877b6f6fc6800c6cddb11a9ee4407))
* **phoenix:** follow Phoenix Eternal's republished IDL ([d87fc00](https://github.com/sava-software/idl-clients/commit/d87fc003b3945fa78668dd20184153e9e30339ce))
* **scope:** follow the IDL Kamino publishes for Scope ([052e8fa](https://github.com/sava-software/idl-clients/commit/052e8fa93851e9d9a99514766118d703c81c50ce))
* **tokensxyz:** add a client for the tokens.xyz API ([cc7b467](https://github.com/sava-software/idl-clients/commit/cc7b46704f79e4abf5a1403e736f1dd4e984e42e))


### Bug Fixes

* **jupiter:** ask Jupiter only for v1 swap transactions ([70d9cf8](https://github.com/sava-software/idl-clients/commit/70d9cf89a1ab1140bb94c29688bbdb311c91de3e))
* **kamino:** map six more Scope feeds ([8afbb7a](https://github.com/sava-software/idl-clients/commit/8afbb7a6bb07f80a2caabc11498a765f60fec673))
* **kamino:** pass a reserve's debt farm when initializing an obligation's debt farm ([3312154](https://github.com/sava-software/idl-clients/commit/3312154bb5eaec34075a9a8c0c411568a7d26f6a))
* **meteora:** correct the documented order of DLMM remaining accounts ([5ac9cf9](https://github.com/sava-software/idl-clients/commit/5ac9cf903fe4fd73d0d83df33e5601acaa693500))
* **spl:** follow the mainnet Token IDL for Associated Token ([bdf45af](https://github.com/sava-software/idl-clients/commit/bdf45afa1f90bb3d0726f424aeec715acf6b8f5d))
* **token-2022:** zero the rest of a fixed-size field when a value is shorter ([62d78e9](https://github.com/sava-software/idl-clients/commit/62d78e90f32bc10559aed9112e2a8d1528af5174))

## [25.21.0](https://github.com/sava-software/idl-clients/compare/25.20.3...25.21.0) (2026-12-11)


### ⚠ BREAKING CHANGES

* **jupiter:** JupiterSwapBuildRequest and JupiterSwapOrderRequest now send transactionVersion=1 and maxSupportedTransactionVersion=1; set 0 to keep v0. JupiterSwapBuild gains transactionVersion and computeUnitPrice and JupiterSwapOrder gains transactionVersion, so calls to their canonical constructors must pass the new components; computeUnitPriceMicroLamports() returns a v1 build's computeUnitPrice and still decodes a v0 build's SetComputeUnitPrice. JupiterTokenV2.graduatePool() is now graduatedPool() and reads the field Jupiter sends, which was always null before, and TokenAudit gains devMints. JupiterPrice and JupiterTokenV2 read a usdPrice that Jupiter leaves out as NaN, not 0, and JupiterPrice does the same for liquidity and priceChange24h. JupiterTokenClient.forCategory throws IllegalArgumentException for a category or interval that is not ASCII letters, digits, hyphens and underscores.
* **scope:** FixedPrice.exp() returns a long, to be read unsigned, and createEntry takes one: recompile code built against an earlier release. FixedPrice.decimal() is null when the exponent is 2^31 or more, so check it before use.
* **scope:** ScopeReader.scaleScopePrice throws ArithmeticException for an exponent of 2^31 or more. The overload that reads account bytes returned zero for a zero value without reading its exponent; it now throws for such an exponent too.

### Features

* **jupiter-swap:** support the new swap and candidate route variants ([0155f3f](https://github.com/sava-software/idl-clients/commit/0155f3f723d85edff2f1a8f138890cc7d35b3d1c))
* **jupiter:** request v1 Swap V2 transactions and read Jupiter's current token fields ([a6f9c92](https://github.com/sava-software/idl-clients/commit/a6f9c927ea560fc6043660bb0863f64c979bb5ff))


### Bug Fixes

* **scope:** keep a Scope fixed price whose exponent is past a decimal's scale ([6743681](https://github.com/sava-software/idl-clients/commit/6743681741ce4ed6d74b59fdd6e57fe1f28f9857))
* **scope:** refuse a Scope price whose exponent is past a decimal's scale ([d09ded4](https://github.com/sava-software/idl-clients/commit/d09ded4bc468cecbbe57379d9adf0b4f56e118a6))


### Miscellaneous Chores

* release 25.21.0 ([ec79a22](https://github.com/sava-software/idl-clients/commit/ec79a224ac05beef38c837e3457d547170e1c479))

## [25.20.3](https://github.com/sava-software/idl-clients/compare/25.20.2...25.20.3) (2026-12-07)


### Bug Fixes

* **kamino:** build obligation orders for KLend 1.28.1 ([e4cb1dc](https://github.com/sava-software/idl-clients/commit/e4cb1dcbcf7aa42c4228e2f34c0330153a59efb0))
* pass absent referrer and host fee accounts read-only ([4bd70d6](https://github.com/sava-software/idl-clients/commit/4bd70d614281fa75c0163d7d5b66bc169ece610a))
* pass an absent optional account as a read-only program id ([43bd999](https://github.com/sava-software/idl-clients/commit/43bd9995221a036421a081d185d6e25f6aa8d9fd))

## [25.20.2](https://github.com/sava-software/idl-clients/compare/25.20.1...25.20.2) (2026-12-07)


### Features

* **jupiter-offerbook:** generate the offer, loan, user and yield market address helpers again ([b736f8d](https://github.com/sava-software/idl-clients/commit/b736f8d5ab696b4ed5ee7e647b430d006249a290))
* **jupiter-swap:** add the ten swap routes Jupiter's republished IDL declares ([1fd4812](https://github.com/sava-software/idl-clients/commit/1fd4812a9c78e538fed7373d452c56e8c6f33579))
* **phoenix:** follow Phoenix Eternal's and Hawkeye's republished IDLs ([c7357f1](https://github.com/sava-software/idl-clients/commit/c7357f1bf0139b015e4c6f6d70a0b27d0ceb48a6))
* support Neutral Trade share token metadata ([08c3402](https://github.com/sava-software/idl-clients/commit/08c3402967ebf9d074a1cad97b348a34060fb9b1))


### Bug Fixes

* **core:** name an element or map value a generated reader does not know ([f1c4c3a](https://github.com/sava-software/idl-clients/commit/f1c4c3af2bf0df5f317f3524b2c1b80d9b279b5f))
* **core:** throw the documented exception for a wide tag or length ([f670635](https://github.com/sava-software/idl-clients/commit/f6706352ddd1639d5820c684a5a5d0caa13c89dc))
* **loopscale:** build loans, deposits and borrows without the event accounts the program stopped taking ([eb8a402](https://github.com/sava-software/idl-clients/commit/eb8a4020af8ab4327ac70242d3f1bffb826ed0a8))

## [25.20.1](https://github.com/sava-software/idl-clients/compare/25.20.0...25.20.1) (2026-11-15)


### ⚠ BREAKING CHANGES

* **spl:** the generated `StakePoolProgram.initialize` and `initializeKeys` now mark a custom deposit authority as a signer, as upstream's builder does, so a transaction built from them needs that authority's signature. The program does not require it. To set an authority that cannot sign the transaction, such as an address another program derives, use the hand-written `StakePoolProgram.initialize`, which still sends the authority unsigned, or pass `null` and set it afterwards with `setFundingAuthority`, once for stake deposits and once for SOL deposits, since `initialize` sets both.
* **phoenix:** `PhoenixAccountsRecord` takes the invoked Hawkeye program after `activeTraderBuffer`, so code that constructs the record itself passes one more argument. An implementation of `PhoenixAccounts` adds `invokedHawkeyeProgram()`, and an implementation of `PhoenixClient` adds the six views, `createOrderQuoteScratchAccount` and the six readers. Code that uses `PhoenixAccounts.MAIN_NET`, `PhoenixAccounts.createAccounts` and `PhoenixClient.createClient` compiles unchanged.

### Features

* **phoenix:** add the Phoenix Hawkeye client ([116bb92](https://github.com/sava-software/idl-clients/commit/116bb929a6286b39a6531edec54a6bb2311b0f53))
* **phoenix:** build and read Hawkeye's views from PhoenixClient ([e0d7e75](https://github.com/sava-software/idl-clients/commit/e0d7e754ce280c55d84b92c113949511d417e9ab))
* **phoenix:** build WithdrawSpotWithFee and derive the trader wallet ([79310fe](https://github.com/sava-software/idl-clients/commit/79310febcee66a51bf21aa4a621982283a9f058a))
* **phoenix:** read UpdateSplinePrice in both forms the program takes ([04bcc51](https://github.com/sava-software/idl-clients/commit/04bcc5178efff37cb486ca76fdd7dd1782207001))


### Bug Fixes

* adopt Phoenix's corrected Ember and perpetuals IDLs ([c306217](https://github.com/sava-software/idl-clients/commit/c30621748f8760a7665730beed240112ed7b16ec))
* **spl:** a stake pool initialized without a deposit authority accepts SOL deposits ([e8c834e](https://github.com/sava-software/idl-clients/commit/e8c834e7da4f8f1530745e24e492e9b178f46709))
* **spl:** clear a stake pool funding authority ([a1c9f6b](https://github.com/sava-software/idl-clients/commit/a1c9f6b2740c67d4795900e48b2754bd043312a9))
* **spl:** deposit and withdraw SOL on a stake pool that has a SOL authority ([2cc597b](https://github.com/sava-software/idl-clients/commit/2cc597ba80b56d7a90396c2aeef218240963e2a3))
* **spl:** generate the Stake Pool client from the program's own instruction builders ([93bcfd4](https://github.com/sava-software/idl-clients/commit/93bcfd44c61280b37b3b1dc7f4dd44847ba45fba))
* **spl:** initialize a stake pool whose reserve holds more than its rent-exempt minimum ([8268920](https://github.com/sava-software/idl-clients/commit/82689205baa5a02b234480e0b7fad6bcaefab60c))

## [25.20.0](https://github.com/sava-software/idl-clients/compare/25.19.14...25.20.0) (2026-11-10)


### ⚠ BREAKING CHANGES

* **jupiter:** JupiterSwapApiClient, JupiterQuoteRequest, JupiterSwapRequest, JupiterUltraOrderRequest, JupiterUltraOrderRequestRecord, PriorityFeeLamports and JitoTip are removed; use JupiterSwapV2Client. quote(...) then swapInstructions(...) becomes buildSwap(...); quote(...) for a price becomes order(...) without a taker; swap(...) becomes order(...) with a taker then execute(...), or buildSwap(...) to assemble the transaction yourself; ultraOrder(...) becomes order(...), executeOrder(...) becomes execute(...), and dexLabelToProgramIdMap() becomes programIdToLabel(), keyed by program id. JupiterQuoteRequest and JupiterSwapRequest become JupiterSwapBuildRequest, which sends slippageBps(0) as a 0 bps tolerance where JupiterQuoteRequest sent nothing and left Jupiter's default of 50 in force: call defaultSlippage() to keep that default. A quote moved to JupiterSwapOrderRequest has no default of 50 at all: unset, Jupiter estimates the slippage itself, so call slippageBps(50) to keep 50. JupiterUltraOrderRequest becomes JupiterSwapOrderRequest: build() is buildRequest(), amount(BigInteger) is amount(long), referralFeeBps(n) is referralFee(n), excludeRouter/excludeDex are excludeRouters/excludeDexes, and closeAuthority has no equivalent. A priority fee or Jito tip moves to priorityFeeLamports(...) or jitoTipLamports(...) on JupiterSwapOrderRequest together with broadcastFeeType(...): Jupiter ignores a fee or tip sent without one, so the request refuses it. jitoTipLamports(...) takes no payer, so a JitoTip payer has no equivalent there. buildSwap(...) takes no Jito tip at all: its tipAmount(...) is Jupiter's /submit tip, paid to Jupiter's own tip receivers, so add your own transfer to a Jito tip account from whichever account should pay it. The deprecation notes in 25.19.14 map every other parameter. Two cases have no replacement. One is an ExactOut swap whose instructions go into a transaction of your own: buildSwap(...) is ExactIn only, and order(...) with swapMode(SwapMode.ExactOut), which Jupiter answers although its spec documents only ExactIn, returns a transaction Jupiter has assembled, to which you cannot add instructions; the 25.19.10 notes said to keep quote(...) and swapInstructions(...) for this case, and they are removed too. The other is a self-hosted Metis Swap API binary: createLocalClient(), which called its unprefixed /quote, /swap and /swap-instructions paths, is removed with the client, and JupiterSwapV2Client calls only /swap/v2 paths.

### Features

* add Kamino Scope's CanaryBreakers entry and follow Jupiter Swap's republished IDL ([184f716](https://github.com/sava-software/idl-clients/commit/184f71631e9d519376270596a3626c345a6282b2))
* **jupiter:** remove the deprecated Metis v1 and Ultra client ([276fc1c](https://github.com/sava-software/idl-clients/commit/276fc1ce0212015804ba9b022859b84f52c65f3b))
* **neutral-trade:** support tokenized bundle switches ([4c4995e](https://github.com/sava-software/idl-clients/commit/4c4995e54b4ce36a3cbdd06689a7696e0364f888))
* **offerbook:** follow the republished IDL, so extend_loan passes its collateral accounts ([9a8835a](https://github.com/sava-software/idl-clients/commit/9a8835a825211b2cfdbb6f89eacfd465f6cf80cf))


### Bug Fixes

* **build:** upgrade to Gradle 9.9 and scope plugin repositories ([cd12c7f](https://github.com/sava-software/idl-clients/commit/cd12c7fef4d851e36a27bfdb3a9904a4c0ba7e0b))


### Miscellaneous Chores

* release 25.20.0 ([9c935f4](https://github.com/sava-software/idl-clients/commit/9c935f4497b5f641811f2ed228fda27394f59113))

## [25.19.14](https://github.com/sava-software/idl-clients/compare/25.19.13...25.19.14) (2026-11-05)


### ⚠ BREAKING CHANGES

* **metaplex:** those eleven variants implement `RustEnum.OptionalSerdeEnum` instead of `RustEnum.SerDeEnum`: code that refers to them as a `SerDeEnum` must use `OptionalSerdeEnum`, and code compiled against an earlier release must be recompiled. Their names, components and constructors are unchanged.
* generated builders and records send an empty array, byte string or string, a blank string argument included, as present and empty, where they sent it as absent: pass null for an absent value. This affects Squads v4's memos, Marginfi V2, Metaplex Token Metadata, Jupiter Offerbook, Loopscale, and the fixed-size optional arrays of Switchboard On-Demand and Phoenix Perpetuals.
* `denylistAccountPDA`, `tokenPairPDA`, `oraclePDA` and `queuePDA` take a `PublicKey` where they took its bytes: pass the key itself instead of `key.toByteArray()`.
* `remoteTokenMessenger1PDA`, `tokenPair1PDA`, `whirlpool1PDA` and `feed1PDA` take a `byte[]` where they took a `PublicKey`: pass `SerDeUtil.asciiSeed(domain)`, `SerDeUtil.int16LESeed(feeTierIndex)` or the 32 pair bytes, and a caller that wrapped the pair bytes in a `PublicKey` passes `key.toByteArray()`.

### Features

* **jupiter-perpetuals:** append the pool's pricing accounts with JupiterPerpetualsRemainingAccounts ([7e812ac](https://github.com/sava-software/idl-clients/commit/7e812acfb540babb256d09aa72f168e6ab90851b))
* **marginfi:** decode MarginfiAccountExecuteOrderEvent ([0ea99fb](https://github.com/sava-software/idl-clients/commit/0ea99fb7fd877dbd9c42f252a3f250d4f62e14a2))
* **nt:** generate Neutral Trade from the deployed v2.3.0 interface ([7296ae1](https://github.com/sava-software/idl-clients/commit/7296ae1b2730d8a7f08e865726f0bc6c217655ca))
* **offerbook:** derive offers, loans and protocol fee accounts with JupiterOfferbookPDAs ([2ba0930](https://github.com/sava-software/idl-clients/commit/2ba09306d667f42e6084f99f480d53ed9e29abf4))
* **offerbook:** follow the republished IDL, so seven rejected builders encode their Option arguments ([002be54](https://github.com/sava-software/idl-clients/commit/002be542b4a513d202e3558db147364b60d945bb))


### Bug Fixes

* fetch Meteora positions, Jupiter vote escrows and Marinade tickets of every length ([d68f4a6](https://github.com/sava-software/idl-clients/commit/d68f4a65f0c8ab6e4bc77ebb14c76401f1b3c1e5))
* four generated PDA helpers take a non-key seed as bytes instead of a PublicKey ([c662239](https://github.com/sava-software/idl-clients/commit/c6622397501c506546192f7ba9269bcc219477b6))
* generated code sends an empty array, byte string or string as present, and only null as absent ([ac5c340](https://github.com/sava-software/idl-clients/commit/ac5c340e46bc4a713d24f1b5bc7cc5ccd28452e7))
* generated writers encode nested u16 and u32 arrays at their element width ([9fc85c0](https://github.com/sava-software/idl-clients/commit/9fc85c04b2e9de9cbcf2b86914ce783715314006))
* **jupiter-perpetuals:** refuse a custody record filed under another custody's key ([3b31907](https://github.com/sava-software/idl-clients/commit/3b3190742fb9d3ac5ae1166cda12ebd30fa62765))
* **kamino:** the farm and referrer scans skip legacy accounts shorter than the layout ([6ca46c8](https://github.com/sava-software/idl-clients/commit/6ca46c825f33b69ae4484990ae2e10b1ff7164ff))
* **metaplex:** lock, unlock, use and delegate arguments carry their Option tag ([79d6852](https://github.com/sava-software/idl-clients/commit/79d685245c71fca1e7bde3d17e58c1704150b6d6))
* name each generated PDA helper's derivation program after the program the IDL fixes ([0ddf68d](https://github.com/sava-software/idl-clients/commit/0ddf68d0cc4059ffe0e7016be5ef6188e3d9b2ee))
* PDA helpers whose seed reads a key field of an instruction argument take a PublicKey ([08c65e0](https://github.com/sava-software/idl-clients/commit/08c65e09cc403173b05719c5b11f95aa671a17c4))
* withhold SIZE_FILTER on 45 account records whose programs allocate another length ([adbd53d](https://github.com/sava-software/idl-clients/commit/adbd53d091a9b53f27565519da95605d9f95fc78))

## [25.19.13](https://github.com/sava-software/idl-clients/compare/25.19.12...25.19.13) (2026-10-29)


### ⚠ BREAKING CHANGES

* **kamino-lend:** KaminoLendingProgram's LiquidateObligationAndRedeemReserveCollateralIxData and LiquidateObligationAndRedeemReserveCollateralV2IxData records rename their minAcceptableReceivedLiquidityAmount component to minReceivedLiquidityAmount and their MIN_ACCEPTABLE_RECEIVED_LIQUIDITY_AMOUNT_OFFSET constant to MIN_RECEIVED_LIQUIDITY_AMOUNT_OFFSET, so code calling the old accessor or reading the old constant must switch to the new names. The value's type and offset (16) and the instruction data are unchanged, and the liquidateObligationAndRedeemReserveCollateral and liquidateObligationAndRedeemReserveCollateralV2 builders keep their parameter order and types, so calls to them compile as before.

### Features

* **jupiter-swap:** decode the BisonFiMarketBackedV2 swap variant ([7fda5f0](https://github.com/sava-software/idl-clients/commit/7fda5f014b89e5b09fd0d4725d61bc4eecae7f28))
* **jupiter:** support the latest swap variants ([db935d0](https://github.com/sava-software/idl-clients/commit/db935d0e088e649b5f7c2c9f5da35cc80915b026))
* **kamino-lend:** sync IDL metadata and update deploy slot ([d4e932d](https://github.com/sava-software/idl-clients/commit/d4e932db6f1ee8a9be9f1737837abbaf5a1e0bee))
* **kamino-lend:** sync IDL to version 1.26.0 ([efef1b1](https://github.com/sava-software/idl-clients/commit/efef1b109e8f380bb127e64d541b3e97e96e00f2))
* **kamino-lend:** sync Kamino Lend to its 1.26.0 IDL ([d7fbc24](https://github.com/sava-software/idl-clients/commit/d7fbc2441b5a15a83607500d185067a4ea892452))
* **phoenix-perpetuals:** add UpdateSplinePriceWithMetadata instruction support ([d5c7832](https://github.com/sava-software/idl-clients/commit/d5c7832280efb4f83115e33306c4e5433c742fb7))

## [25.19.12](https://github.com/sava-software/idl-clients/compare/25.19.11...25.19.12) (2026-10-15)


### ⚠ BREAKING CHANGES

* **phoenix:** migrateTraderState, setMultiArenaAdditionalNodesWatermark and setMultiArenaNumNodesPerArena are removed with their discriminator constants, as are SetMultiArenaAdditionalNodesWatermarkIxData and the types SetMultiArenaAdditionalNodesWatermarkParams and UpdateSplinePriceParams; the deployed image dispatches none of the three, so every call already failed. forceCancelRiskIncreasing and registerSpline no longer take a params argument, and ForceCancelRiskIncreasingIxData and RegisterSplineIxData are gone: ForceCancelRiskIncreasingParams and RegisterSplineParams are empty structs, which Borsh encodes as nothing, so the instruction data is the same eight-byte discriminator as before and only the Java signature changes. placeMarketOrderDelegated's fifth account parameter is positionAuthorityPermissionKey instead of permissionAccountKey, at the same position with the same rights. ChangeSpotAssetParamsInstruction replaces assetIndex (u32) with mintAddress (a public key) and gains hardStaleMultiplier; ConfigureNativeSolParams loses disablePositionAuthoritySwap; UpdateOraclePricesWithOrderingInstruction's shouldResetTimestamp (bool) is now flags (OraclePriceUpdateFlags, one byte). StopLoss's six padding bytes become additionalFees (AdditionalFees, two bytes) and four bytes of padding, at the same 80 bytes. GlobalConfiguration gains ten components and its padding1 and padding2 arrays shrink from 73 and 22 to 40 and 21 u64s. AdminParameterUpdateKind gains DisplayName (tag 20) and Feature gains SpotCollaterals (tag 3). Code that constructs or decodes those records, or builds those instructions, must be updated.
* **nt:** NtbundleProgram loses applyFeesToTokenizedDepositor, initializeTokenizedBundleDepositor, instantMintBundleTokens, requestTokenWithdrawal, setIssuanceFee and setMintCapPerCycle, with their keys methods, discriminators and IxData records, none of which the deployed program dispatches. Also removed: the TokenizedBundleDepositor account; NtbundlePDAs.mintPDA, tokenAuthorityPDA and tokenizedBundleDepositorPDA; the events ChargedFeesToTokenizedDepositor, InstantBundleTokensMinted, IssuanceFeeSet, MintCapPerCycleSet, TokenWithdrawalRequested and TokenizedBundleDepositorInitialized; and NtbundleError codes 6094 to 6105. Bundle's issuanceFeeBps, lastManagementFeeChangeTimestamp, managementFeeVersion and performanceFeeVersion and UserBundleAccount's performanceFeeVersion, performanceFeeResetPending and managementFeeVersion return to padding, along with UserBundleAccount's offsets and filter helpers for them.
* **offerbook:** `Offer.createPrincipalFilter(Asset)` and `Loan.createPrincipalFilter(Asset)` are removed. A memcmp filter is limited to 128 bytes and an asset slot is 265, so the method threw for every asset but `Asset.None`; to match a principal, compare its tag and the start of its payload, for example `Filter.createMemCompFilter(Offer.PRINCIPAL_OFFSET, data)` where `data` is the tag byte `1` followed by the token mint's 32 bytes.
* **scope:** createMintMap(Configuration, seedPk, seedId, bump, scopeChains) loses its bump parameter, which is now derived, and closeMintMap(Configuration) becomes closeMintMap(Configuration, mappingsKey), since the map cannot be derived from the configuration alone; KaminoAccounts.mintsToScopeChain gives its address.
* **marginfi:** the generated Marginfi V2 types follow 0.1.12. Bank grows to 3912 bytes, with BYTES and SIZE_FILTER following, so a size-filtered query returns only resized banks; the program cannot load the others until someone resizes them. Bank exposes collectedPremiumOutstanding, premiumTag and premiumActivatedAt where it had padding. Balance.emissionsOutstanding becomes premiumOutstanding and Balance.pad0 becomes premiumRateSnapshot. MarginfiAccount gains rebalanceExecutionSeq and liquidationTaggedAt, MarginfiGroup premiumSettings, premiumEntries and governanceAdmin, and FeeState premiumWallet, each carved out of padding at an unchanged account size. MinimalReserve, MinimalObligation, MinimalSpotMarket and SolendMinimalReserve change components. OracleSetup gains ScopeKamino and ScopeJuplend. MarginfiError renames Vacated3 to AccountAlreadyTagged and IntegrationPositionLimitExceeded to CostlyPositionLimitExceeded and adds 33 codes; MarginfiEvent adds 14 events, and LendingPoolBankHandleBankruptcyEvent gains premiumWrittenOff; exhaustive switches over either sealed type need the new cases. marginfiAccountClose and adminCloseAccount take the rebalance fee pool key. 36 builders, lendingPoolHandleBankruptcy among them, take a SolanaAccounts to append the instructions sysvar. 18 admin builders take governanceAdminKey where they took adminKey, signerKey or emodeAdminKey. Nine of them keep their parameter types, so a positional caller still compiles while passing the key that signed under 0.1.11 where the program now requires the governance admin: initStakedSettings, lendingPoolAddBank, lendingPoolAddBankDrift, lendingPoolAddBankJuplend, lendingPoolAddBankKamino, lendingPoolAddBankSolend, lendingPoolAddBankWithSeed, lendingPoolCloneBank and lendingPoolInitSameAssetEmodeRegistry; the other nine are among the 36 and no longer compile. lendingPoolConfigureBank takes a BankConfigFast and marginfiGroupConfigure six admin keys, and the settings they lost move to two new builders signed by the governance admin: marginfiGroupConfigureGov takes the e-mode and risk admins and the e-mode leverage caps, and lendingPoolConfigureBankGov takes a BankConfigGov with the asset and liability weights, riskTier, assetTag, oracleMaxConfidence, oracleMaxAge, tokenlessRepaymentsAllowed and freezeSettings, and only it can set operationalState back to Operational. A group created before 0.1.12 has no governance admin until its admin sets one, once, with marginfiGroupSetGovernanceAdmin. 20 instructions are new, including the rebalance-order, fee-pool, liquidation-tagging, bank-resize and governance instructions, along with the RebalanceOrder and RebalanceRecord accounts and their PDA helpers. Program behaviour callers will notice: a partial repay that would leave dust liability shares fails, opening a fifth Kamino, Drift, Solend, JupLend or staked balance fails with CostlyPositionLimitExceeded, transfers to a new account refuse disabled accounts, and end_liquidation applies its premium cap below the $5 closeout threshold too, lets health fall by at most the value seized beyond the debt repaid where 0.1.11 allowed no fall, and never leaves a solvent account insolvent.
* **exponent:** ExponentCoreError drops VaultInEmergencyMode. FarmAlreadyExists, ClaimLimitExceeded, NetBalanceChangeExceedsLimit, MinSyOutNotMet, MinPtOutNotMet and MinLpOutNotMet move from 6023-6028 to 6022-6027, and MissingVaultForPyIndex (6028) and MarketTwoNegativeYieldUnsupported (6029) are added. StripEvent's allTimeHighSyExchangeRate and ALL_TIME_HIGH_SY_EXCHANGE_RATE_OFFSET become pyIndex and PY_INDEX_OFFSET, at the same offset with the same value. Principles' components take the roles the program checks: marginfiStandard becomes hotAdmin, collectTreasury coldAdmin and kaminoLendStandard pauseAdmin, while exponentCore, changeStatusFlags and jitoRestaking become reserved1, reserved2 and reserved3; MARGINFI_STANDARD_OFFSET becomes HOT_ADMIN_OFFSET. Vault keeps its layout, but allTimeHighSyExchangeRate stops moving at expiry and finalSyExchangeRate is set to that watermark while the vault is active, not to the live rate. Below the watermark buy_yt and sell_yt still refuse, now with MarketTwoNegativeYieldUnsupported before borrowing instead of VaultInEmergencyMode, while strip, merge, deposit_yt and stage_yt_yield no longer refuse. Since the previous deploy (slot 419311653, exponent-core f78b6818), not this one, market-two liquidity deposits and withdrawals have rounded the net balance change up to whole basis points, so NetBalanceChangeExceedsLimit fires up to one basis point sooner than the code the old pin described.

### Features

* **phoenix:** generate the client from the republished metadata IDL ([19e9c77](https://github.com/sava-software/idl-clients/commit/19e9c77821c8280d909f92418deb6bbc24c4c75b))


### Bug Fixes

* **exponent:** decode Exponent errors and events as the redeployed program numbers them ([02204f1](https://github.com/sava-software/idl-clients/commit/02204f1a78d45de96fdb34d8b11103e6511d1e02))
* **jupiter-borrow:** restore the DEX liquidation builders and add the DEX operate builders ([93a5805](https://github.com/sava-software/idl-clients/commit/93a58057b17d711bd8eb4a020cc170f32e71779b))
* **kamino:** scan farm states under the Farms program and seed user states with their delegatee ([627ae94](https://github.com/sava-software/idl-clients/commit/627ae94bebd3809d33e1f3b4e270468e36a44047))
* **marginfi:** generate Marginfi V2 from the deployed 0.1.12 program ([fc26b97](https://github.com/sava-software/idl-clients/commit/fc26b975d8e7c3a9a1cc2e21f7a6c8150826c81c))
* **marginfi:** generate Marginfi V2 from the on-chain metadata IDL again ([a7e9bda](https://github.com/sava-software/idl-clients/commit/a7e9bda06abb16a48133692335abb4d42264df7c))
* **nt:** generate Neutral Trade from the deployed v2.2.2 interface ([37262b7](https://github.com/sava-software/idl-clients/commit/37262b7301e87213aa8cf5fc77ccdfb8b92472c3))
* **offerbook:** decode offers and loans holding an Asset.None ([dc2e960](https://github.com/sava-software/idl-clients/commit/dc2e960a9ab315f7d0565debbe01d5791b790704))
* **scope:** create and close Scope mint maps at the address the program requires ([1e83d93](https://github.com/sava-software/idl-clients/commit/1e83d93378605a59cde5509f133808f8351330e8))
* **spl:** withdraw from an uninitialized stake account with the account's own signature ([adb8d11](https://github.com/sava-software/idl-clients/commit/adb8d114545cdfd9937615149c2ab9281ef0595e))
* **spl:** withdraw stake without a custodian that never has to sign ([11cb436](https://github.com/sava-software/idl-clients/commit/11cb43663ae678f8584592b4faba2298a8a9d867))

## [25.19.11](https://github.com/sava-software/idl-clients/compare/25.19.10...25.19.11) (2026-10-11)


### ⚠ BREAKING CHANGES

* **scope:** Scope removes the KToken, PythPull, PythPullEMA and SwitchboardOnDemand entry records and the generated TokenTypes enum. Handle retired entries as Deprecated. Replace OracleType.KToken, KTokenToTokenA, KTokenToTokenB, SwitchboardOnDemand, PythPull and PythPullEMA references with DeprecatedPlaceholder8, 9, 10, 11, 12 and 13 respectively when identifying historical mappings. These kinds no longer support price refreshes; use a supported oracle kind for active feeds.

### Features

* **idl:** Sync Jupiter Lend and Borrow IDLs to align with on-chain changes ([a6e0180](https://github.com/sava-software/idl-clients/commit/a6e0180c736f69f4ac80c21ca932692cfac544a2))
* **idl:** Sync Jupiter Swap IDL to include new ZeroFiSwapV3 and associated account programs ([2e3589f](https://github.com/sava-software/idl-clients/commit/2e3589fe7cce4a075dde04ff6bb74b6d4846d689))
  * Correction (2026-12-02): `JupiterProgram.createIdempotentAssociatedTokenAccount` and `createIdempotentAssociatedTokenAccountKeys` take `associatedTokenProgramKey` as the fifth account, between `mintKey` and `systemProgramKey`, following Jupiter's republished IDL, so a call to the expanded builder stops compiling until that key is added. Code that builds its own `List<AccountMeta>` gets no compile error and must insert the associated token program at index 4: the seven-account list fails with NotEnoughAccountKeys against the program as deployed since 2026-10-08.
* **idl:** Sync NT Bundle IDL to include new events and types ([74ab019](https://github.com/sava-software/idl-clients/commit/74ab0191bea5b6b9bfd7aa96189702550ecfc551))
  * Correction (2026-12-02): this release generated Neutral Trade from SDK changes the program had not deployed. `NtbundleProgram.applyFeesToTokenizedDepositor`, `initializeTokenizedBundleDepositor`, `instantMintBundleTokens`, `requestTokenWithdrawal`, `setIssuanceFee` and `setMintCapPerCycle` failed every call with 101 InstructionFallbackNotFound, and the fields this release carved out of padding, `Bundle`'s `issuanceFeeBps`, `lastManagementFeeChangeTimestamp`, `managementFeeVersion` and `performanceFeeVersion` and `UserBundleAccount`'s `performanceFeeVersion`, `performanceFeeResetPending` and `managementFeeVersion`, read zero; both records' constructors gained those components. 25.19.12 withdrew all of it. The program has dispatched the six instructions since its upgrade at slot 462411030 (2026-10-28), and 25.19.14 brought them back exactly as this release had them.
* **idl:** Sync Phoenix Perpetuals and Jupiter Lend IDLs to deployed binaries ([92635dd](https://github.com/sava-software/idl-clients/commit/92635dd33ed01be5e575068947170debec7a477c))


### Bug Fixes

* **scope:** handle retired Kamino oracle types ([b0c9703](https://github.com/sava-software/idl-clients/commit/b0c970329a3ca53b523fba414f32b9fa47a533d1))

## [25.19.10](https://github.com/sava-software/idl-clients/compare/25.19.9...25.19.10) (2026-10-06)


### ⚠ BREAKING CHANGES

* **kamino:** The updated IDL introduces a `permissioning_authority` field, necessitating client updates for certain instructions that now require this authority to be signed.

### Features

* **jupiter:** add JupiterSwapV2Client for Swap API V2 ([3e205be](https://github.com/sava-software/idl-clients/commit/3e205be4c805c66d66b7a0b0d71c1b534835cff6))
* **jupiter:** deprecate the Metis v1 and Ultra client in favour of JupiterSwapV2Client ([0f7d568](https://github.com/sava-software/idl-clients/commit/0f7d568f6af801be0172a7471640e875c7c29fa7))


### Bug Fixes

* **jupiter:** build and call every Jupiter REST client without an API key ([ff029fa](https://github.com/sava-software/idl-clients/commit/ff029fa4a440ab3d162ff3ac0a76ad56c6f2e4b1))
* **jupiter:** read /execute results with large, null or empty amounts ([d47f058](https://github.com/sava-software/idl-clients/commit/d47f058fd444b781c537bbfb7b8f83304f732b02))
* **jupiter:** send the Ultra order referral fee as referralFee ([9e33e4d](https://github.com/sava-software/idl-clients/commit/9e33e4d8753f5ad9b779fed4c2703d4cfefbb607))
* **kamino:** check an obligation's referrer list against its borrows ([082ae21](https://github.com/sava-software/idl-clients/commit/082ae21131b31895066d67612c9ada49bc1bbd89))
* **kamino:** update IDL to reflect deployed binary at slot 453889209 ([e813053](https://github.com/sava-software/idl-clients/commit/e813053540d80a322f56741f223df7b310c95c3d))
* **meteora:** derive LbPair addresses with the program's unsigned mint order ([a5882d0](https://github.com/sava-software/idl-clients/commit/a5882d0bc463b70c191ba6483182d0ba3f8c6d17))
* **orca:** reject a null current sqrt price in every liquidity quote ([8cb64af](https://github.com/sava-software/idl-clients/commit/8cb64af2a1da2e678afdab9b831ac3f097a6154b))
* **orca:** reject a tick spacing whose array span overflows an int ([5ac70da](https://github.com/sava-software/idl-clients/commit/5ac70da1112d103b8807257d3d6c9963a6e5f3c5))
* **scope:** hand out an unmodifiable EMA type set ([95f0438](https://github.com/sava-software/idl-clients/commit/95f04381b7107e6f543e013d2bf0dd226460249d))
* **scope:** keep the sources a band cycle cut, and compare composites by content in bounded time ([96182af](https://github.com/sava-software/idl-clients/commit/96182af56a74c2423f28b547a95855e5131d5546))
* **spl:** reject a negative mulDivU64 denominator like a zero one ([7a47a07](https://github.com/sava-software/idl-clients/commit/7a47a07e64b846d8dd577ab28cb504869a8b1825))
* **spl:** sync Stake IDL to version 5.1.1 ([4b35b05](https://github.com/sava-software/idl-clients/commit/4b35b05f90f807c914f8fa70220fd58800f6bf6f))

## [25.19.9](https://github.com/sava-software/idl-clients/compare/25.19.8...25.19.9) (2026-10-01)


### ⚠ BREAKING CHANGES

* **scope:** the generated V8V10 type is removed. Use V8 for a ChainlinkRWA mapping and ChainlinkXMappingData for a ChainlinkX one: V8 has the shape V8V10 had, while ChainlinkXMappingData adds the u16 dailyAutoApprovalBps and is three bytes long. The hand-written ChainlinkX record gains a trailing component: ChainlinkX(index, oracle, marketStatusBehavior, emaTypes) is now ChainlinkX(index, oracle, marketStatusBehavior, emaTypes, dailyAutoApprovalBps). Code that reads entries through their accessors is unaffected; code that constructs one, or deconstructs it with a record pattern, adds the new component, 0 where the mapping predates it. OracleEntry permits a new ExponentTranching record, so an exhaustive switch over OracleEntry needs an ExponentTranching arm, and a switch over OracleType an ExponentTranching case; the sealed ScopeError permits ExponentTranchingCPIError, so an exhaustive switch over it needs that arm too. ChainlinkXPriceData decodes as before, but code that read activationDateTime on an entry that is not suspended as the activation a report announced now reads the period start, and approvedMultiplierBits is present on every entry that has published.
* **kamino-vaults:** the factories' return type changed, so code compiled against an earlier release that calls KaminoVaultsClient.createClient must be recompiled. Its source does not need to change.
* **kamino-vaults:** VaultState's canonical constructor takes permissioningAuthority between rewardInfo and padding3, PADDING_3_LEN is 230 and PADDING_3_OFFSET moved from 58840 to 58872, where PERMISSIONING_AUTHORITY_OFFSET now is 58840. Code that constructs a VaultState must pass the new component.
* **jupiter:** the instructions `withdraw_token_account_excess_lamports` and `create_idempotent_associated_token_account` were removed from the deployed IDL. Ensure to update any processes relying on these instructions.
  * Correction (2026-12-02): nothing was removed. This release added the `withdrawTokenAccountExcessLamports` (operator-only) and `createIdempotentAssociatedTokenAccount` builders to `JupiterProgram`, following Jupiter's IDL, which went from 17 to 19 instructions, and changed no existing builder. `Swap` gained `Memefun` and `HumidiFiRouterV3` and `CandidateSwap` gained `HumidiFiRouterV3`, so an exhaustive switch over either needs the new cases. The seven-account `createIdempotentAssociatedTokenAccount` shipped here and in 25.19.10 fails with NotEnoughAccountKeys against the program as deployed since 2026-10-08; 25.19.11 and later pass the eight accounts it requires.

### Features

* **jupiter:** implement withdraw excess lamports and idempotent token account creation helpers ([d775ac3](https://github.com/sava-software/idl-clients/commit/d775ac3e2d6834cd6589db2c6b7e947adb0a0533))
* **scope:** sync Kamino Scope to the 0.43.0 deploy, add the ExponentTranching entry and ChainlinkX's auto approval threshold ([df2c999](https://github.com/sava-software/idl-clients/commit/df2c999891cbb1fcc8f8347987f672b68741a32a))
* **token-acl:** add generated IDL and program instructions for Token ACL ([6706e9f](https://github.com/sava-software/idl-clients/commit/6706e9fa4f8399970c9285a0f594670ee1a954ec))


### Bug Fixes

* **kamino-vaults:** generate Kamino Vaults from the IDL that matches the deployed 2.3.0 program ([781ab7d](https://github.com/sava-software/idl-clients/commit/781ab7dbe6ef141adfcd83427855ab268039d84f))
* **kamino-vaults:** KaminoVaultsClient.createClient returns KaminoVaultsClient ([42dde98](https://github.com/sava-software/idl-clients/commit/42dde98e9d45d6c6c89487600d5d783d441d58d3))
* **phoenix-perpetuals:** update deploy slot and program data in sources.json ([55e4ac2](https://github.com/sava-software/idl-clients/commit/55e4ac2a098a74bbd41b588bc228f71b4214e934))

## [25.19.8](https://github.com/sava-software/idl-clients/compare/25.19.7...25.19.8) (2026-09-28)


### ⚠ BREAKING CHANGES

* **spl:** every builder and `*Keys` helper listed above takes a `boolean <account>IsSigner` directly after the owner or authority key, so existing calls stop compiling. Pass `true` for a single-key owner or authority, which is what those builders emitted before. For a Token or Token-2022 multisig owner pass `false` and append the member signers to the key helper's list, instead of building the whole list by hand. For the generated StakePoolProgram.depositStake and depositStakeWithSlippage pass `true` only when the pool's stored deposit authority differs from StakePoolProgram.findStakePoolDepositAuthority(pool, program), and `false` for a pool that keeps the derived default. The hand-written StakePoolProgram, StakePoolProgramClient and SPLAccountClient keep their signatures.
* **phoenix:** `WithdrawParams` takes an `OptionalLong`. Pass `new WithdrawParams(OptionalLong.of(amount))` for a specific amount, or `new WithdrawParams(OptionalLong.empty())` to withdraw everything. `WithdrawParams.BYTES` and `EmberProgram.WithdrawIxData.BYTES` are removed because the size now depends on the amount: use `l()`. `WithdrawParams.AMOUNT_OFFSET` is now 1.
* **orca:** the expanded WhirlpoolProgram.<instruction>(…) builders and the <instruction>Keys(…) methods lose the `whirlpoolProgramKey` parameter, which was the last account (…Key) parameter, immediately before the instruction data arguments where there are any. In initializeConfig and initializeAdaptiveFeeTier those data arguments are themselves PublicKeys, so remove the account parameter, not the last PublicKey. Callers that pass their own List<AccountMeta> to the <instruction>(invokedProgram, keys, …) overloads get no compile error and must drop the trailing whirlpool program account themselves. Callers going through OrcaWhirlpoolsClient need no change.
* **kamino,phoenix:** the packages software.sava.idl.clients.kamino.staging.lend.gen, .gen.types and .gen.events, and software.sava.idl.clients.phoenix.dev.perpetuals.gen, .gen.types and .gen.events are gone. Import kamino.lend in place of kamino.staging.lend, and phoenix.perpetuals in place of phoenix.dev.perpetuals. Every instruction of the dev client exists there with the same discriminator, and 77 of its 81 builders and readers are identical; closeMatchedPositions takes a further maybePermissionAccount, and forceCancelRiskIncreasing and forceCancelAfterHours a further authority, as the mainnet IDL declares them. Of its types, UpdateSplineParametersParams is now UpdateSplineParametersParamsWithOrdering and PerpAssetMetadataShortMapV2 is PerpAssetMetadataStableIndexedShortMap, and GlobalConfiguration, RegisterTraderParams, MarketEvent, OrderFlags, PerpAssetMap, PerpAssetMapEntry, AdminParameterUpdateKind, TraderRegisteredEvent and 48 event records carry the mainnet IDL's newer layout (GlobalConfiguration gains acknowledgedRestartSlot; maxPositions in RegisterTraderParams is a u32 followed by traderPreferenceBits). The staging and dev programs stay reachable through the same clients: pass SLendK7ySfcEzyaFqy93gDnD3RtrpXJcnRwb6zFHJSh to KaminoAccounts.createAccounts and phDEVv4w6BcfkLrLNeXr8HhhgQxnxziVGXpGPcaadMf to PhoenixAccounts.createAccounts, which is where the program key was always taken from. The dev program's own IDL was not republished after its 2026-09-15 redeploy, so which of those layouts the dev binary reads is not something this library can vouch for either way.

### Features

* **spl:** a caller-chosen signer is a boolean beside its key, and the generated stake deposit no longer forces the pool's deposit PDA to sign ([aa5169d](https://github.com/sava-software/idl-clients/commit/aa5169d2ed159cd29c655c9a89c813b96f96300f))


### Bug Fixes

* **gradle:** bump solanaBOMVersion to 25.30.26 ([c56c118](https://github.com/sava-software/idl-clients/commit/c56c1185a296c72b2f8fad5b8c8bc695204098fe))
* **gradle:** update Gradle wrapper to v9.8.0 and improve script error handling ([73c957b](https://github.com/sava-software/idl-clients/commit/73c957b196970e3bb95307d6d7a9b0ccc7080cbb))
* **idl:** sync Jupiter Swap IDL. ([6b0d565](https://github.com/sava-software/idl-clients/commit/6b0d565963ecc2ef3dd4140b6cd3dcc45de8a422))
* **idl:** sync Phoenix Perpetuals IDL types ([22677d7](https://github.com/sava-software/idl-clients/commit/22677d7b8c6acf2c0b408110592d3f436678543f))
* **idl:** sync Stake and Phoenix Perpetuals dev IDLs for redeployments ([7ea656f](https://github.com/sava-software/idl-clients/commit/7ea656f3993f286289aa0367cfc6388ed3449e1d))
* **kamino,phoenix:** stop publishing the Lend staging and Perpetuals dev clients ([49bb39c](https://github.com/sava-software/idl-clients/commit/49bb39c15b382ce8f8a7ff7b84c6e70863f32166))
* **metaplex:** export the package holding TokenMetadataRemainingAccounts ([48afa8c](https://github.com/sava-software/idl-clients/commit/48afa8c9a8d60df709310109528771e5ef071434))
* **orca:** append supplemental tick arrays writable in WhirlpoolRemainingAccounts ([f11e9db](https://github.com/sava-software/idl-clients/commit/f11e9db17e689e5f80702dd988fafe3bf0d96452))
* **orca:** generate Whirlpools from the Program Metadata IDL and drop the phantom trailing whirlpool_program account ([d67a82b](https://github.com/sava-software/idl-clients/commit/d67a82b61f87566723a63d8f7698934cf223ab89))
* **phoenix:** encode Ember withdraw's amount as Option&lt;u64&gt;, as the deployed program reads it ([e7d3f79](https://github.com/sava-software/idl-clients/commit/e7d3f79bc65879c392c604134da03a451d107e6c))
* **publish:** document only the hand-written layer in the javadoc jar, and drop IDL JSON from the sources jar ([37a14ef](https://github.com/sava-software/idl-clients/commit/37a14ef22db972b85af3a4b63539dabc025f42b7))
* **spl:** pin the Solana Attestation Service row to its last Anchor-format document ([019bad1](https://github.com/sava-software/idl-clients/commit/019bad1543308f5a5f1c12df620663d26791974b))

## [25.19.7](https://github.com/sava-software/idl-clients/compare/25.19.6...25.19.7) (2026-09-13)


### Features

* **jupiter-swap:** add new swap types and tranche kind support ([afb1f9a](https://github.com/sava-software/idl-clients/commit/afb1f9a99860d85c4930268f12d3a6834387414a))
* **token-2022:** generate the Mint, Token and Extension types from the IDL ([87fb935](https://github.com/sava-software/idl-clients/commit/87fb935f8688fa276cc82c6142b2b912f9c06875))


### Bug Fixes

* **spl:** refuse truncated accounts and read u16 length prefixes unsigned ([496bb28](https://github.com/sava-software/idl-clients/commit/496bb282fef10136f37bcc7ef966b3f1fea4740f))
* **token2022:** key every extension instruction by both of its discriminator bytes ([84dfe03](https://github.com/sava-software/idl-clients/commit/84dfe037ce7dbb999652c1b92c67ed4b206ac617))

## [25.19.6](https://github.com/sava-software/idl-clients/compare/25.19.5...25.19.6) (2026-09-05)


### ⚠ BREAKING CHANGES

* **idl:** Methods and event types tied to `LendingPoolBankSetFixedOraclePriceEvent` are now tied to `LendingPoolBankSetOraclePriceEvent`. Update all references to support the new event and setup logic. Test and migration adjustments may be required.
* **kamino:** ReserveConfig has one more component, interestRateBasis, after emergencyMode, and its reserved1 array is 3 bytes; rewardsAmountPerSlot() is rewardsAmountPerAccrualUnit(), and REWARDS_AMOUNT_PER_SLOT_OFFSET is REWARDS_AMOUNT_PER_ACCRUAL_UNIT_OFFSET. LastUpdate replaces placeholder() with alignmentPadding() and timestamp(). UpdateConfigMode.UpdateRewardsAmountPerSlot is UpdateRewardsAmountPerAccrualUnit. FarmsProgram.rewardUserOnce and RewardUserOnceIxData take expectedRewardsIssuedCumulative and userStateId in place of expectedRewardIssuedUnclaimed. The unexported kamino.lend.next package is removed. Every site that needs changing fails to compile rather than silently accepting the old shape.

### Features

* **idl:** update Marginfi V2 to 0.1.11, sync with latest IDL changes ([ab40da0](https://github.com/sava-software/idl-clients/commit/ab40da074e27983a072dc86208f787fcb9ca22fc))
* **kamino:** sync Lend to 1.25.0 and Farms to 1.7.0, add the Lend staging client ([a79f698](https://github.com/sava-software/idl-clients/commit/a79f6987da4189edfa2e825a1b334770fa789235))
* **marginfi:** sync Marginfi V2 with redeployment at slot 444313123 ([6fd90cb](https://github.com/sava-software/idl-clients/commit/6fd90cb0135fa94d262afb282116d55612437358))

## [25.19.5](https://github.com/sava-software/idl-clients/compare/25.19.4...25.19.5) (2026-08-31)


### ⚠ BREAKING CHANGES

* **idl:** ten StakeProgram builders and their ten *Keys counterparts drop their SolanaAccounts parameter, and delegateStake drops unusedKey as well: initialize, initializeChecked, authorize, authorizeChecked, authorizeWithSeed, authorizeCheckedWithSeed, deactivate, withdraw, merge and delegateStake. Drop those arguments at the call site. No old signature survives with the same arity and different argument types, so javac names every site that needs changing rather than silently accepting one. SPLClient is unchanged. Code that assembles these account lists by hand needs no change at all, since the program still accepts the sysvars when they are sent.

### Features

* **idl:** regenerate Stake without sysvars, Kamino Scope at 0.41.0 ([6a32597](https://github.com/sava-software/idl-clients/commit/6a3259737683b1a5e08c6ddc104bf3375cab4e2f))
* **scope:** add Token2022Multiplier and KlendCTokenExchangeRate entries ([304005c](https://github.com/sava-software/idl-clients/commit/304005c076a61348beaeb9aee0c7c923008d9bd8))

## [25.19.4](https://github.com/sava-software/idl-clients/compare/25.19.3...25.19.4) (2026-08-27)


### Features

* **cctp:** add the CCTP Token Messenger Minter V2 client ([e96bf75](https://github.com/sava-software/idl-clients/commit/e96bf751243ed8a2a37480addd3b54c7ae8d2c5e))
* **gen:** add new swaps to Jupiter candidate types and event handling ([363683f](https://github.com/sava-software/idl-clients/commit/363683fc3f3939161e0e15b433f89729a18e06eb))
* **marginfi:** generate from the deployed 0.1.10 via the Program Metadata channel ([591de13](https://github.com/sava-software/idl-clients/commit/591de130e704c23c6f78f6dcbc69b4e590b0e8c0))

## [25.19.3](https://github.com/sava-software/idl-clients/compare/25.19.2...25.19.3) (2026-08-19)


### Bug Fixes

* **gen:** revert marginfi IDL reference to match the onchain program. ([001ce2e](https://github.com/sava-software/idl-clients/commit/001ce2ea1a122a0179d532bb5c539cd304b522b5))

## [25.19.2](https://github.com/sava-software/idl-clients/compare/25.19.1...25.19.2) (2026-08-18)


### Bug Fixes

* **gen:** update marginfi vcs IDL and generat=e. ([fe6f1a2](https://github.com/sava-software/idl-clients/commit/fe6f1a26aed5dad40948d147b024e5edbbe126ab))

## [25.19.1](https://github.com/sava-software/idl-clients/compare/25.19.0...25.19.1) (2026-08-18)


### Bug Fixes

* **gen:** sync latest kamino scope program ([dca7f6c](https://github.com/sava-software/idl-clients/commit/dca7f6c8e22ab26b3530318ecb4c83b189c5874e))

## [25.19.0](https://github.com/sava-software/idl-clients/compare/25.18.5...25.19.0) (2026-08-17)


### ⚠ BREAKING CHANGES

* **phoenix:** Phoenix Perpetuals event decoders moved to `…gen.events`, and the names they vacated in `…gen.types` now hold a different class. **Read this before upgrading if you decode Phoenix events.** In both `phoenix.perpetuals` and `phoenix.dev.perpetuals`: `EternalEvent` and the 67 tag-carrying event records now live in `gen.events`. 65 of those names still exist in `gen.types`, but as the enum's plain payload — the same fields *without* the leading Borsh tag, so e.g. `SlotContextEvent` went from `(Discriminator, long, long)`/`BYTES = 17` to `(long, long)`/`BYTES = 16`. Constructing one, calling `.discriminator()`, or holding it as an `EternalEvent` now fails to compile — but an existing `gen.types.SlotContextEvent.read(data, 0)` still compiles and silently decodes one byte off. Point event decoding at `gen.events`; `gen.types` is for `MarketEvent`'s variant payloads. This also fixes `MarketEvent` itself, which counted the tag twice and ran one byte long per event, compounding across a batch.
* `read(AccountInfo)` and `FACTORY` now throw IllegalArgumentException where they previously returned a record built from the wrong bytes. `FACTORY` is the sharper edge — sava-rpc applies it inside the JSON parse loop with no per-element guard, so one unexpected account fails the whole response rather than yielding one bad record the caller could skip. A size-only scan is where this bites: a `getProgramAccounts` filtered on `SIZE_FILTER` alone picks up any same-sized account of that program. To keep the previous lenient behaviour substitute `X::read` for `X.FACTORY`; to make the scan precise add `X.DISCRIMINATOR_FILTER`, emitted by exactly the 196 account types this change affects — an account with no discriminator has neither the filter nor the new behaviour.
* **jupiter:** decode the five swap routes that were throwing
* **stake:** derive the IDL from upstream's codama pipeline
* **metaplex:** let callers choose an optional signer's privilege
* **metaplex:** keep optional signers in position
* **metaplex:** omit absent optional accounts where the program counts them
* **metaplex,spl:** dispatch on the one-byte ordinal these programs read
* **jupiter:** declare BaseAssetV1's discriminator as its leading field
* **exponent:** add the Exponent client, and fix narrow discriminators

### Features

* **exponent:** add the Exponent client, and fix narrow discriminators ([f668745](https://github.com/sava-software/idl-clients/commit/f668745960762c675b7c6f8706fcef11cdc9d66b))
* **idl:** pick up Neutral Trade's referral tier IDL ([7d9f6a1](https://github.com/sava-software/idl-clients/commit/7d9f6a18f5eeec886ab5780285b77bda36386cab))
* **jupiter:** decode the five swap routes that were throwing ([ed1dab2](https://github.com/sava-software/idl-clients/commit/ed1dab2f481f9b63579fb4f55cca9da7a11db52e))
* **kamino:** add lending 1.24 preview client ([a68cc5e](https://github.com/sava-software/idl-clients/commit/a68cc5e8b188da8bebb463174e44619ed8a7b736))
* **stake:** derive the IDL from upstream's codama pipeline ([04be718](https://github.com/sava-software/idl-clients/commit/04be718a7360495650b8ece6a4f09951ddd81922))
* **token2022:** generate updateTokenMetadataField instead of excluding it ([b482553](https://github.com/sava-software/idl-clients/commit/b482553a62e36528b0dd25fb10bcd51e27ae995e))


### Bug Fixes

* **exponent:** pin the IDL to the commit it was generated from ([e6eb2a8](https://github.com/sava-software/idl-clients/commit/e6eb2a86ee0bb9148fc627835b3439bc30f531b4))
* **idl:** decode an instruction from its own bytes, not the whole transaction ([bd8c280](https://github.com/sava-software/idl-clients/commit/bd8c280b2caa99c6b477190a97eebaf55e877c42))
* **idl:** decode the accounts and arguments the programs actually write ([4a33223](https://github.com/sava-software/idl-clients/commit/4a332237755fdd7458b1704be5809cbac2c0d10c))
* **idl:** match the presence tag when filtering and writing a COption field ([87d7601](https://github.com/sava-software/idl-clients/commit/87d7601ff0ddbde576cc42912cada2f8c3f98854))
* **idl:** read an unknown enum ordinal as null instead of throwing ([9346a8c](https://github.com/sava-software/idl-clients/commit/9346a8c3908c2bc9a3fd873b71f58f6cccf36dc2))
* **idl:** reject malformed UTF-8 instead of silently substituting it ([5376b75](https://github.com/sava-software/idl-clients/commit/5376b75e8da726b71f386892a9486dd7958fd2d9))
* **jupiter:** declare BaseAssetV1's discriminator as its leading field ([c6b761c](https://github.com/sava-software/idl-clients/commit/c6b761c9fb17ad462f383bb24375e2634dd1bc96))
* **jupiter:** escape the request fields that could add their own query parameters ([6442ad9](https://github.com/sava-software/idl-clients/commit/6442ad97b2a5b8937aef078862cd25e92d3cabf5))
* **jupiter:** Sync offerbook program. ([97b67d2](https://github.com/sava-software/idl-clients/commit/97b67d275f2cba2a55f22ff60f956616d4bc26ec))
* **metaplex,spl:** dispatch on the one-byte ordinal these programs read ([40e1533](https://github.com/sava-software/idl-clients/commit/40e1533bbf426a257a1a21b52fb8eee9dfbdae12))
* **metaplex:** keep optional signers in position ([79e2f1c](https://github.com/sava-software/idl-clients/commit/79e2f1c8e39422fb9a0a1e5616eb99e3b7a805b7))
* **metaplex:** let callers choose an optional signer's privilege ([4d90fb4](https://github.com/sava-software/idl-clients/commit/4d90fb4b2d8b65dac0f949e39f67a02d3e5171da))
* **metaplex:** omit absent optional accounts where the program counts them ([5e58c4e](https://github.com/sava-software/idl-clients/commit/5e58c4e662661be23465f668ef97dc5937e0caa1))
* **orca:** stop accepting a tick-index mutant that resolves the wrong tick ([7d576e0](https://github.com/sava-software/idl-clients/commit/7d576e0660bd380ef81b9ff46875fbb74de360be))
* **phoenix:** decode AdminParameterUpdatedEvent instead of overflowing the stack ([256e640](https://github.com/sava-software/idl-clients/commit/256e640970dfd048a20d93a849806b82b429310f))
* **token2022:** bound an UpdateField decode by the instruction, not the buffer ([5631d74](https://github.com/sava-software/idl-clients/commit/5631d74d299a07b8f0e25615cb48f4cdedef3392))
* **tools:** a probe that cannot ask must not report success ([951a25c](https://github.com/sava-software/idl-clients/commit/951a25caf89ddd8deccffb03970efc3a2accbf75))
* **tools:** decide dispatch by the error, not the logs ([5eff156](https://github.com/sava-software/idl-clients/commit/5eff1567a44b179a74ba0d53f6bbd610855f0be1))
* **tools:** the account-order check no longer passes a swapped sysvar ([ece71c6](https://github.com/sava-software/idl-clients/commit/ece71c68e434bff76922e0ed03f9fc04ecce869b))
* verify the discriminator on the paths that fetch then decode ([5081838](https://github.com/sava-software/idl-clients/commit/5081838b04384db1ce73669433d3d38a669f6b3c))


### Miscellaneous Chores

* release 25.19.0 ([5405667](https://github.com/sava-software/idl-clients/commit/540566782cb832a9c37fcf8090432e89cd1579e2))


### Build System

* **tools:** drop Python, and give the accepted Orca mutants a real checker ([d13882e](https://github.com/sava-software/idl-clients/commit/d13882ea4d7355da304585fc65239b630933dcfe))

## [25.18.5](https://github.com/sava-software/idl-clients/compare/25.18.4...25.18.5) (2026-08-07)


### ⚠ BREAKING CHANGES

* **idl:** generate Squads, Neutral Trade and Jupiter Order Engine from the hosted IDL
* **marginfi:** let callers pass the token program on the lending overloads
* **kamino:** pass the lending markets with a vault's reserves

### Features

* **idl:** generate Squads, Neutral Trade and Jupiter Order Engine from the hosted IDL ([9d74174](https://github.com/sava-software/idl-clients/commit/9d741749a78a6de7cd7613839173f3cd97da41b7))
* **metaplex:** generate from the upstream IDL, dropping the vendored copy ([333f400](https://github.com/sava-software/idl-clients/commit/333f400a94b72adc945c5b0306822cea901e0278))
* **scope:** expose the per-slot mapping configuration the entries were dropping ([49860d6](https://github.com/sava-software/idl-clients/commit/49860d6045cbf193bb9408a45ea05374f1d4c343))
* **src-gen:** track hosted IDL's and pre-converted anchor idls. ([253e7b0](https://github.com/sava-software/idl-clients/commit/253e7b00a26ded1ffbb43163889db08ac6f42e9a))


### Bug Fixes

* **kamino:** map every mainnet scope feed, not just the two the SDK names ([1fb4090](https://github.com/sava-software/idl-clients/commit/1fb4090b5fd32719d320c8bcd36dc40a359d301d))
* **kamino:** pass the lending markets with a vault's reserves ([83c0a77](https://github.com/sava-software/idl-clients/commit/83c0a77484882db88754eed962fe7fe9da7a050f))
* **kamino:** read an existing reserve's vaults instead of deriving them ([3f38037](https://github.com/sava-software/idl-clients/commit/3f38037a2974982561ed24f201a8b6bafe2aee74))
* **kamino:** use the right token program per account and let the permission account sign ([c27f349](https://github.com/sava-software/idl-clients/commit/c27f349c8f9d36035cafdc8996f6e73a7b4c4fc7))
* **marginfi:** let callers pass the token program on the lending overloads ([542a337](https://github.com/sava-software/idl-clients/commit/542a33714858620be4ff6f7398f310134facce3d))
* **marinade:** bound the list index scans by the list's count ([a3f9acb](https://github.com/sava-software/idl-clients/commit/a3f9acb0339a830e9aa98f99103db88699ee93ce))
* **marinade:** read the validator list at the on-chain record stride ([625adb3](https://github.com/sava-software/idl-clients/commit/625adb3a48aff940fa7c41b2fd41307adda90a3e))
* **phoenix:** derive Ember's state and vault from the Phoenix program ([5c5b990](https://github.com/sava-software/idl-clients/commit/5c5b9909192f9c4f148a77ba0985aa45428c2437))
* **scope:** decode mappings the program can actually write ([4ab75e4](https://github.com/sava-software/idl-clients/commit/4ab75e4cfa36eb1e08709b183e12c523ee6f4ac5))
* **spl:** correct StakeAccount.state for bootstrap and genesis delegations ([8e54900](https://github.com/sava-software/idl-clients/commit/8e5490068b381e90432f29c8a9325d74d6c6c790))
* **spl:** deposit a stake account against the pool's own deposit authority ([1557459](https://github.com/sava-software/idl-clients/commit/155745904b7f524fa5a10a579487f35d0ded55f2))
* **src-gen:** reference source of truth pyth IDL's ([35f29e9](https://github.com/sava-software/idl-clients/commit/35f29e9519db65c8f81a6795e9a28a7d39656d83))
* **src-gen:** Sync Jupiter Swap. ([6378fac](https://github.com/sava-software/idl-clients/commit/6378face5a497932062293d0a2325cf2198c6171))

## [25.18.4](https://github.com/sava-software/idl-clients/compare/25.18.3...25.18.4) (2026-07-31)


### Features

* **idl:** add audited timeout-detected mutant tracking for clients ([1609812](https://github.com/sava-software/idl-clients/commit/16098127a853ab6cabd0cbb618a1f1e76c514158))
* **idl:** synchronize updated IDL and regenerate code for Pyth Pro receiver ([26c5f95](https://github.com/sava-software/idl-clients/commit/26c5f95f682ff82343a7228b68f269ca1a5b1df2))
* **idl:** track timeout-detected mutant for sqrtPriceFromPositiveTick ([73ea2c4](https://github.com/sava-software/idl-clients/commit/73ea2c4e367f08aaa82679266659199d0d6454df))
* **idl:** update Scope program with resume authority and PythLazer enhancements ([2b506ee](https://github.com/sava-software/idl-clients/commit/2b506eeac580a3fbb9a0783ab805844d4c3ac092))

## [25.18.3](https://github.com/sava-software/idl-clients/compare/25.18.2...25.18.3) (2026-07-25)


### ⚠ BREAKING CHANGES

* **idl:** Generated uppercase constants with numbers now properly reflect the variable name they are referring to.

### Features

* **math:** add and integrate additional u64/u128 arithmetic utilities ([f3f4a01](https://github.com/sava-software/idl-clients/commit/f3f4a01cf628b6767583ca86c01423263107c092))
* **math:** enhance and integrate u64/u128 arithmetic utilities ([3d0a663](https://github.com/sava-software/idl-clients/commit/3d0a663b0268ad82b0ef617aa5769fab393aff51))


### Code Refactoring

* **idl:** Regenerate with fixed snake case number handling. ([d2afd97](https://github.com/sava-software/idl-clients/commit/d2afd97df7b7a16f01df6190d1d5506e5f93460c))

## [25.18.2](https://github.com/sava-software/idl-clients/compare/25.18.1...25.18.2) (2026-07-24)


### ⚠ BREAKING CHANGES

* **tools:** Mutant validation workflow adjusted to depend on detailed row-label triage and domain sweeps, requiring re-validation for specific future factor table changes.

### Features

* **tools:** add tick margin sweep script for log-margin mutants validation ([5abaed3](https://github.com/sava-software/idl-clients/commit/5abaed36f417ad2d9e049eba2814d2080f8c5b33))


### Bug Fixes

* **spl:** correct uiAmountToAmount encoding and Delegation.reserved type ([22cf4e9](https://github.com/sava-software/idl-clients/commit/22cf4e9cdae3d7f2bb7de3265ccc308e0b162a15))

## [25.18.1](https://github.com/sava-software/idl-clients/compare/25.18.0...25.18.1) (2026-07-21)


### Bug Fixes

* Range check Pyth exponents. ([b9a9802](https://github.com/sava-software/idl-clients/commit/b9a9802118149c3747ff58eb09e102e59d439c8a))
* Use scaleByPowerOfTen instead movePointLeft to avoid literally having to remove many zeroes on stripTrailingZeros when an exponent is very negative. ([1e83086](https://github.com/sava-software/idl-clients/commit/1e83086a1f63e50f71683de06ca49c7d0efcc215))

## [25.18.0](https://github.com/sava-software/idl-clients/compare/25.17.0...25.18.0) (2026-07-20)


### ⚠ BREAKING CHANGES

* **idl-clients-spl:** NonceAccount.setNonce returns Transaction instead of void. Transaction.prependIx does not mutate in place, so the returned transaction is the one to sign; callers that ignored the result were building durable-nonce transactions with no AdvanceNonceAccount.

### Features

* **jupiter:** Add extra account builders for MarginFi. ([8c20645](https://github.com/sava-software/idl-clients/commit/8c206458777ee6cc0e7a576983afd3c45e2aa02a))
* **token-metadata:** Helper for Token Metadata extra accounts. ([59cee2e](https://github.com/sava-software/idl-clients/commit/59cee2e58c842f2172d107532b469e67daea05af))


### Bug Fixes

* **deps:** upgrade Solana BOM to 25.28.0 and build plugins to 21.5.6 ([d8bea34](https://github.com/sava-software/idl-clients/commit/d8bea345f53721abfb91a45cf4fc4d1ebc266829))
  * Correction (2026-12-02): this release also dropped Jupiter Borrow's `VaultsProgram.liquidateDex` and `liquidatePerfectDex` (package `software.sava.idl.clients.jupiter.borrow.gen`), with their keys methods, discriminators and IxData records, although the program and its IDL kept both: the generator skipped every instruction over 64 account slots, and vaults 0.1.5 grew these two from 63 to 67. They are missing from 25.18.0 through 25.19.11 and back in 25.19.12, where each takes four account parameters 25.17.0's did not: `supplyDexDexRecipientToken0AccountKey`, `supplyDexDexRecipientToken1AccountKey`, `borrowDexDexRecipientToken0AccountKey` and `borrowDexDexRecipientToken1AccountKey`. Code that builds its own `List<AccountMeta>` gets no compile error, since the overloads taking one returned with 25.17.0's signatures: a 63-account list needs those four accounts inserted at zero-based indexes 43, 44, 63 and 64 of the 67-account list.
* Expand scope and orca tests. ([9835772](https://github.com/sava-software/idl-clients/commit/9835772922f71b72152a2cdb5c96f77dd2c1b583))
* **gen-src:** Regenerate with fixed string length reporting. ([7229564](https://github.com/sava-software/idl-clients/commit/7229564b196bd40ff9e7c2cdb8164f1c08007cca))
* **idl-clients-spl:** LockUp epoch and durable-nonce serialization ([8e6a742](https://github.com/sava-software/idl-clients/commit/8e6a7424fdb76633736907441ccc4388175b3006))
* **jupiter:** Interpriting the jupiter swap fee payer. ([0bf8cc4](https://github.com/sava-software/idl-clients/commit/0bf8cc47b3bafe9fe65f6d3a564cce3901948b6a))
* **marginfi, marinade:** update marginfi and marinade idl's ([0d8c2bd](https://github.com/sava-software/idl-clients/commit/0d8c2bd88d12c0c7a6ef7e3ce5c06f4a9cf8450f))
* **phoenix:** IDL is incorrect, address syncParentToChild accounts. ([91bd554](https://github.com/sava-software/idl-clients/commit/91bd554b9c7ac76966de16e8c22a0f0e56f36447))


### Miscellaneous Chores

* release 25.18.0 ([643bb67](https://github.com/sava-software/idl-clients/commit/643bb671cd74fcf8421d7c951c47c9bf3a28d91b))

## [25.17.0](https://github.com/sava-software/idl-clients/compare/25.16.0...25.17.0) (2026-07-17)


### Features

* **idl-clients-bundle:** add unit tests for Dlmm, JupiterSwap, and Kamino utilities ([a7edd03](https://github.com/sava-software/idl-clients/commit/a7edd03c56a1a2881a2abc3d12adc383cbfb027c))
* **idl-clients-bundle:** handle unknown oracle types gracefully in ScopeReader ([9cdd151](https://github.com/sava-software/idl-clients/commit/9cdd151535ed17b834ab683a9afed2abcc73ea9d))
* **idl-clients-bundle:** include Orca PDA unit tests and sync IDL updates ([6ea8877](https://github.com/sava-software/idl-clients/commit/6ea8877a2bc26850ae044e2e7bcc8ef887f95aff))
* **idl-clients-spl:** enforce strict bounds on prefix serialization in SerDeUtil ([856f1f5](https://github.com/sava-software/idl-clients/commit/856f1f5136d5ecbe2fc918560d8acbaa30e78547))
* **idl-clients-spl:** migrate Borsh implementations to SerDe equivalents ([f36ef67](https://github.com/sava-software/idl-clients/commit/f36ef67b04b6f2ba628dcd1135a9446ec5f06e2e))
* **marinade:** add support for reading validator lists with precise counts ([09bff10](https://github.com/sava-software/idl-clients/commit/09bff1013a87482727d55561c465e364d15726fd))


### Bug Fixes

* **idl-clients-bundle:** correct scale logic for negative i64 prices ([1e54c17](https://github.com/sava-software/idl-clients/commit/1e54c17a5b1f0bba920d844a8738f32a565ad5d0))
* **idl-clients-bundle:** update length calculations to use `ordinalBytes` ([0f37956](https://github.com/sava-software/idl-clients/commit/0f379560b9de1b3c7422a53a54cf264da8fc5ea8))
* **idl-clients-spl:** validate length prefixes in vector deserialization ([93b4d00](https://github.com/sava-software/idl-clients/commit/93b4d00605196e26ab656350c983b5dab96d24e8))
* **stakepool:** update account handling and align with Rust instruction logic ([8e60056](https://github.com/sava-software/idl-clients/commit/8e60056a03ca85ab6892d208ff70ef5b164407bc))
* update solanaBOMVersion and remove unused methods from JupiterSwapInstructions ([8ee3de6](https://github.com/sava-software/idl-clients/commit/8ee3de66ddbd5e7eae5d5826734fbdd59b9862bf))


### Miscellaneous Chores

* release 25.17.0 ([b9d434b](https://github.com/sava-software/idl-clients/commit/b9d434b57f3fd11b48a76b65777b1c89410636d8))

## [25.16.0](https://github.com/sava-software/idl-clients/compare/25.15.1...25.16.0) (2026-07-15)


### ⚠ BREAKING CHANGES

* memoProgramKey parameters removed from OrcaWhirlpoolsClient methods and the generated instruction builders; callers must pass SolanaAccounts instead.

### Bug Fixes

* auto-wire memoProgramV2 via SolanaAccounts in generated programs ([e363a1c](https://github.com/sava-software/idl-clients/commit/e363a1c18c15034aafc5efad11d23eccc815341a))


### Miscellaneous Chores

* release 25.16.0 ([40fd212](https://github.com/sava-software/idl-clients/commit/40fd212ea9551c071d6e066fc9848d4db909ad68))

## [25.15.1](https://github.com/sava-software/idl-clients/compare/25.15.0...25.15.1) (2026-07-11)


### Bug Fixes

* re-generate with fixed anchor event discriminators ([cc062a7](https://github.com/sava-software/idl-clients/commit/cc062a7151c07f744802cb437e24ff1d8905a23a))

## [25.15.0](https://github.com/sava-software/idl-clients/compare/25.14.3...25.15.0) (2026-07-10)


### Features

* **idl-clients-bundle:** sync PythLazerEMA and IDL schema updates ([f037e5d](https://github.com/sava-software/idl-clients/commit/f037e5d124180d293393d765ed1cd9c1f606f3bd))


### Miscellaneous Chores

* release 25.15.0 ([9bc9c5f](https://github.com/sava-software/idl-clients/commit/9bc9c5fda2b5daf8b10e49b21928c196de4ca356))

## [25.14.3](https://github.com/sava-software/idl-clients/compare/25.14.2...25.14.3) (2026-07-09)


### Features

* **idl-clients-bundle:** sync Jupiter Borrow IDL types ([1118f57](https://github.com/sava-software/idl-clients/commit/1118f571b46e179f29ebe7decdadb7d94e7a0e4d))
* **idl-clients-bundle:** sync Jupiter Doves IDL types ([4642e2c](https://github.com/sava-software/idl-clients/commit/4642e2c3a8139b39dd66b762038f77fbc53c386a))
* **idl-clients-bundle:** sync Jupiter Perpetuals IDL types ([f3c9aed](https://github.com/sava-software/idl-clients/commit/f3c9aedfa7226bd81904f405e3f44965be1390a2))
* **idl-clients-bundle:** sync LoopscaleProtocol admin and state IDL types ([3ace272](https://github.com/sava-software/idl-clients/commit/3ace27204034fa16b052746d5ca40dc725a73b60))

## [25.14.2](https://github.com/sava-software/idl-clients/compare/25.14.1...25.14.2) (2026-07-01)


### Features

* **idl-clients-bundle:** add support for `TotalMintSupply` with `emaTypes` ([35acb1c](https://github.com/sava-software/idl-clients/commit/35acb1c0a57fda555708e972f14199ad2ca95776))
* **idl-clients-bundle:** sync Jupiter Offerbook IDL types ([eb4fedc](https://github.com/sava-software/idl-clients/commit/eb4fedc2183066fa535d9851713fdcc2b9d8dcff))

## [25.14.1](https://github.com/sava-software/idl-clients/compare/25.14.0...25.14.1) (2026-06-30)


### Features

* **idl-clients-bundle:** add new `Swap` types and sync Jupiter Swap IDL ([4956ad9](https://github.com/sava-software/idl-clients/commit/4956ad93f3e4fdb00cf22f977e843dddd79d4297))
* **idl-clients-bundle:** add optional annotations to IDL-generated param docs ([430a6bb](https://github.com/sava-software/idl-clients/commit/430a6bbcc65ea8ec5db065a3c6a6598e5b24f419))

## [25.14.0](https://github.com/sava-software/idl-clients/compare/25.13.3...25.14.0) (2026-06-29)


### ⚠ BREAKING CHANGES

* u32 fields and generated APIs now use Java long to represent the full unsigned 32-bit range. Widening is now consistent for both u16 and u32 types. Only u8 scalar values are widened, u8[] and vec<u8> are not. Neither u64 scalar or collections are widened as there is no larger primitive type in Java.
* **idl-clients-bundle:** Pod wrappers have been removed; generated types now directly use primitive types. Code relying on `Pod` methods must be updated to use utility methods from `ByteUtil` or equivalent.

### Features

* **idl-clients-bundle:** add `investWithMaxAmount` function and `WithdrawQueue` support ([03901c2](https://github.com/sava-software/idl-clients/commit/03901c26f1b3799be28b21a30e7e4b9f8ac7252d))
* **idl-clients-bundle:** update types to use primitives for serialization ([5e16518](https://github.com/sava-software/idl-clients/commit/5e165184a620e6cefd7151ee78e405794eb977fe))
* widen u32 values to Java long ([8a1317d](https://github.com/sava-software/idl-clients/commit/8a1317d725b7d17f20f488e6cbd83b182df8088f))


### Bug Fixes

* **idl-clients-bundle:** use unsigned int conversion for u16 values in generated types ([3ecd4d1](https://github.com/sava-software/idl-clients/commit/3ecd4d11ea86a12b522931a214681cfad7696d27))
* **idl-clients-spl:** correct method for writing `isNative` long values ([62c3fb2](https://github.com/sava-software/idl-clients/commit/62c3fb258f8f075ac7858124eda0c010bdbaa788))


### Miscellaneous Chores

* release 25.14.0 ([0104b3c](https://github.com/sava-software/idl-clients/commit/0104b3ccc75c0d64b7508dc27bf9978dccc9d4e6))

## [25.13.3](https://github.com/sava-software/idl-clients/compare/25.13.2...25.13.3) (2026-06-20)


### Features

* **idl-clients-bundle:** sync Marginfi v2 IDL types ([5264a3a](https://github.com/sava-software/idl-clients/commit/5264a3a9edaf6e71e81f4bb6d2a8d8107b5f6b41))
* **marginfi:** extend MarginfiClient with PDA account operations and conditional orders ([72a59c5](https://github.com/sava-software/idl-clients/commit/72a59c51a7942bba1ed4d541606305a375236f9f))

## [25.13.2](https://github.com/sava-software/idl-clients/compare/25.13.1...25.13.2) (2026-06-20)


### Miscellaneous Chores

* release 25.13.2 ([6d87717](https://github.com/sava-software/idl-clients/commit/6d8771797687648400d8b496b9614cecd09ff40a))

## [25.13.1](https://github.com/sava-software/idl-clients/compare/25.13.0...25.13.1) (2026-06-20)


### Features

* **phoenix:** add support for usdcMint in PhoenixAccounts ([85d3b80](https://github.com/sava-software/idl-clients/commit/85d3b80725e1f02d724ec3f6154e8f9554a76693))


### Bug Fixes

* **phoenix:** fix duplicate discriminator serde ([fc615ef](https://github.com/sava-software/idl-clients/commit/fc615ef53177a39af7cf83111f8ce443d930f7e6))

## [25.13.0](https://github.com/sava-software/idl-clients/compare/25.12.14...25.13.0) (2026-06-17)


### ⚠ BREAKING CHANGES

* the per-program Maven artifacts and JPMS modules have been removed. Depend on software.sava.idl.clients.spl for core/SPL types and software.sava.idl.clients.bundle for all other programs. The corresponding `requires` directives in module-info.java must be updated accordingly.
* the per-program Maven artifacts and JPMS modules have been removed. Depend on software.sava.idl.clients.spl for core/SPL types and software.sava.idl.clients.bundle for all other programs. The corresponding `requires` directives in module-info.java must be updated accordingly.

### Miscellaneous Chores

* release 25.13.0 ([c09e6c1](https://github.com/sava-software/idl-clients/commit/c09e6c1d6936222146d48d9c41933cacc9eba499))


### Code Refactoring

* consolidate modules into idl-clients-spl and idl-clients-bundle ([d62c489](https://github.com/sava-software/idl-clients/commit/d62c489fb18a4eebdc429dd913deed28342fcf35))
* consolidate modules into idl-clients-spl and idl-clients-bundle ([48920b4](https://github.com/sava-software/idl-clients/commit/48920b4f3c3821b00414819b4bec3936df58017e))

## [25.12.14](https://github.com/sava-software/idl-clients/compare/25.12.13...25.12.14) (2026-06-15)


### Features

* **idl-clients-orca:** add tick index validation and support BigInteger deltas ([2d919f0](https://github.com/sava-software/idl-clients/commit/2d919f01aa3cef93532bbc801a100c150890d89d))

## [25.12.13](https://github.com/sava-software/idl-clients/compare/25.12.12...25.12.13) (2026-06-14)


### Features

* **idl-clients-jupiter:** add BisonFiPredict, ByrealDynamicV3, and Flux swap types ([1eda314](https://github.com/sava-software/idl-clients/commit/1eda314c3bd7c066f959b7914d0c4164023b2e15))
* **idl-clients-loopscale:** add LoopscalePDAs utility and refactor PDA logic ([5dff911](https://github.com/sava-software/idl-clients/commit/5dff91164a8c4e370ae2c94b940eb73bb26ab299))

## [25.12.12](https://github.com/sava-software/idl-clients/compare/25.12.11...25.12.12) (2026-06-08)


### Features

* **build:** refine settings.gradle and dependabot schedule ([673cd1b](https://github.com/sava-software/idl-clients/commit/673cd1b7b5991a4b622118b531003aebfd6ecf5c))
* **build:** update dependencies and workflows for enhanced Gradle handling ([0c69af6](https://github.com/sava-software/idl-clients/commit/0c69af694c411170aac83a2ccd8aace9a1191b8a))
* **idl-clients-oracles:** sync Wormhole Post Message and Verify VAA IDLs ([d0d7bf1](https://github.com/sava-software/idl-clients/commit/d0d7bf1c6e9619d57be54ab0999bf03ddd300300))
* **spl:** Add KaminoVaultPDAs ([d128886](https://github.com/sava-software/idl-clients/commit/d128886e946d3e3dae44d80891cfd4b83f8b2c1b))
* **spl:** sync token-2022 ([e8a748e](https://github.com/sava-software/idl-clients/commit/e8a748e3e8737d7799bc8ba830321baa0cb6f708))

## [25.12.11](https://github.com/sava-software/idl-clients/compare/25.12.10...25.12.11) (2026-05-30)


### Features

* **kamino:** add `permissionedOps` to ReserveConfig ([111eb15](https://github.com/sava-software/idl-clients/commit/111eb1585821c47fddc7d39d9e1d1f7a48d068da))
* **spl:** add createAccountAllowPrefund support to SystemProgram ([9975eab](https://github.com/sava-software/idl-clients/commit/9975eab08b749fc3bcaa58a6fe2757b338794995))
* **spl:** add stake, memo, and signature validation support ([6cfa155](https://github.com/sava-software/idl-clients/commit/6cfa155872f3b90f1a8970249fbccc92454e8f33))

## [25.12.10](https://github.com/sava-software/idl-clients/compare/25.12.9...25.12.10) (2026-05-27)


### Features

* **spl:** add address lookup table IDL support ([40e1e6c](https://github.com/sava-software/idl-clients/commit/40e1e6c5a2f2bd7d9b358a07f34790cfc955778b))
* **spl:** add Compute Budget program support ([21047bc](https://github.com/sava-software/idl-clients/commit/21047bc6c4efa0cf7153f26c801b3f64face2d7f))
* **spl:** add stake-related IDL types ([bbcb91d](https://github.com/sava-software/idl-clients/commit/bbcb91de48dca457234b04d61d2fcf1cc0eb4e7a))

## [25.12.9](https://github.com/sava-software/idl-clients/compare/25.12.8...25.12.9) (2026-05-26)


### Features

* add generated comment to all generated source files. ([469851f](https://github.com/sava-software/idl-clients/commit/469851f66d385a645a6914c43fd204a64d17f3e0))
* **kamino:** add Conditional and TotalMintSupply entries ([0fc722d](https://github.com/sava-software/idl-clients/commit/0fc722d675e7380d1efdc187741f72adb8e3314e))

## [25.12.8](https://github.com/sava-software/idl-clients/compare/25.12.7...25.12.8) (2026-05-22)


### Features

* **jupiter:** add jupiter borrow client ([bfbb866](https://github.com/sava-software/idl-clients/commit/bfbb86672a2893148b167011528fce4f9487fc2a))
* **jupiter:** implement price client for Jupiter API ([db38388](https://github.com/sava-software/idl-clients/commit/db3838891bdb2ca3d1edd515e7a0b45eb2271883))
* **kamino:** extend FarmsProgram support in lend client ([8d9693b](https://github.com/sava-software/idl-clients/commit/8d9693bffcf200422fcb13a42d0a35a16a700cad))
* **kamino:** extend vaults client with deposit, withdraw & redeem methods ([de6e1ce](https://github.com/sava-software/idl-clients/commit/de6e1ce6af3dfcc0ba2a02385ad4d51ce929fb4f))
* **kamino:** implement Lending client and add helper for remaining accounts ([0ff8c43](https://github.com/sava-software/idl-clients/commit/0ff8c4375402e973cd9f4105a76565eac88119f9))
* **marinade:** extend stake pool client with deposit, withdrawal & liquidity ops ([d24233b](https://github.com/sava-software/idl-clients/commit/d24233b161b62b6bbb6f054b48f74ab8b080659d))
* **meteora:** add DlmmRemainingAccounts helpers and extend Dlmm client ([b2e9ea1](https://github.com/sava-software/idl-clients/commit/b2e9ea1b0aa5db3718fd4e6db33b924837a5bd9c))
* **orca:** add Whirlpool quote helpers and tests ([0057a75](https://github.com/sava-software/idl-clients/commit/0057a7574bc79b83ac36200f1eb01da24c861f18))
* **orca:** sync Whirlpool program IDL ([81fbce0](https://github.com/sava-software/idl-clients/commit/81fbce0e0ecfd8ab9b8b1da7ba1be3f380944238))
* **phoenix:** complete Phoenix client implementation ([9c13af0](https://github.com/sava-software/idl-clients/commit/9c13af0baef7a6b75d20a01ee684224b9aff7922))

## [25.12.7](https://github.com/sava-software/idl-clients/compare/25.12.6...25.12.7) (2026-05-19)


### Features

* **ci:** add release-please automation and PR checks workflows ([97a616c](https://github.com/sava-software/idl-clients/commit/97a616c0403941533ace1e2ad483b00380969920))
* **phoenix:** sync perpetuals program IDL ([62118f4](https://github.com/sava-software/idl-clients/commit/62118f445718471070d125f030e3613a3285c2c0))
* **phoenix:** sync with dev perpetuals program IDL ([402d52f](https://github.com/sava-software/idl-clients/commit/402d52f36a5349d2facff838c15bf068070bd13b))
