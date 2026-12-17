# tools/

Standalone scripts, all but one of them verification. Nothing wired into Gradle,
nothing run by CI. The verification scripts exist because the checks they automate
were otherwise re-derived by hand each time, and each re-derivation reintroduced the
same false positives. The one that is not a check, `stake-pool-idl`, writes the IDL
the Stake Pool client is generated from.

**Everything here needs something outside the repository.** That is the rule for what
belongs in `tools/` rather than in a test: `GroundTruth.java` needs a checkout of the
program's Rust, `stake-vectors.mjs`, `token2022-vectors.mjs` and
`token2022-account-vectors.mjs` each need the matching `solana-program/*` checkout to
resolve against, and `stake-pool-idl` needs the `spl-stake-pool` crate from crates.io.
A check that needs nothing
outside the repo is a test, and lives with
the code it reasons about — `tick_margin_sweep.py` was here until 2026-08-15 and is
now `OrcaTickMarginSweepTests` in `idl-clients-bundle`'s test sources, beside the
`OrcaUtil` whose accepted mutants it clears.

`GroundTruth.java` runs straight from source on the JDK the build already requires —
`java tools/GroundTruth.java`, no build step — and is deliberately **not** a Gradle
module: a module would join the publish and would owe `mutationOwnershipAudit` either
a mutation suite or an argued decline, which is a lot of ceremony for a diff tool.
The `*-vectors.mjs` scripts install nothing here — each borrows its checkout's
`node_modules` rather than adding a package manifest to this repository.

These were Python until 2026-08-14. The port was verified byte-for-byte against the
scripts it replaced, over every invocation recorded below plus three error paths, with
outputs and exit statuses matching exactly — the only intended difference being the
`java …` command in the usage text. Two defects found while doing that are described
under `GroundTruth.java`.

They are **investigative aids, not gates** — with one exception, noted below: the
`*-vectors.mjs` scripts write test fixtures, so what they produce *is* checked by
`check`, even though running them is not.

`idl_probe.py` was removed on 2026-08-14. It simulated declared instructions to
find ones the deployed program no longer dispatches; that failure reports itself,
because an instruction which is gone fails every call immediately for anyone
using it. It also had known defects and no tests. `docs/PROGRAM_VERIFICATION.md`
has the manual procedure and its limits; the reasoning and the coverage
measurements are in the commits that removed it.

`stake-idl.mjs` was removed on 2026-08-25, and it was never a check — it *produced*
the IDL Stake was generated from. It applied `solana-program/stake`'s own `before`
visitors to the intermediate `idl.json` at that repository's root, and committed the
result as `idls/codama/spl/stake.json` for idl-src-gen to read, because that root
`idl.json` was not a usable IDL on its own. Upstream's #501 split the intermediate
out to `interface-idl.json` and now publishes the *visited* tree as `idl.json`,
leaving the derivation nothing to do: the file it wrote and the file upstream
publishes differ only in JSON key order and one empty `accounts: []` that idl-src-gen
defaults anyway, and regenerating across the switch changed no Java. Stake now reads
`idlURL` off `refs/heads/main` like every other codama program in
`main_net_programs.json`, which it had been the sole exception to. What that gives up
is the pin: the derived file was committed, so upstream could not reach generated code
until someone re-ran the script and reviewed the diff. Stake tracks upstream head on
every run now, and what catches a change is the movement report. Not the two Stake
tests: both are about instruction *data* and are structurally blind to an account
list. #520 (merged 2026-08-31) is the measurement — it dropped the clock, rent and
stake-history sysvars and the retired stake config from ten instructions, touched no
argument, and left `StakeOnChainInstructionTests` and `StakeReferenceEncodingTests`
green and unedited. Ten assertions in `SPLClientTests` failed instead, and only
because they are transcribed from the same `idl.json` the builders are generated
from, so they can see a list that *moved* and never one that moved *wrongly*.

| Script | Answers | Cost |
|---|---|---|
| `GroundTruth.java` | Does our account order match the program's Rust? | instant, local |
| `stake-vectors.mjs` | Does our Stake encoder agree with upstream's generated JS client? | seconds, needs their checkout |
| `token2022-vectors.mjs` | Do our Token 2022 encoder **and account lists** agree with upstream's generated JS client? | seconds, needs their checkout |
| `token2022-account-vectors.mjs` | Does our generated Token 2022 **account** decoding agree with upstream's JS client, on real accounts and on malformed buffers? | seconds, needs their checkout |
| `stake-pool-idl/` | What is the Stake Pool IDL, going by the program's own instruction builders? It **writes** `idls/spl_stake_pool.json`. | a cargo build, needs crates.io |
| `programmatic-signer-devnet.mjs` | Which messages did the deployed Programmatic Signer verify, which nonce followed each, and which messages does it refuse? It **writes** the fixtures under `idl-clients-spl/src/test/resources/programmatic_signer/devnet/`. | two minutes of devnet reads |


## `GroundTruth.java`

```shell
java tools/GroundTruth.java anchor <rust-dir>        <Program.java>
java tools/GroundTruth.java shank  <instructions.rs> <Program.java>

# per-program normalisations, see the class doc
--strip-suffix=Context            # CCTP names its structs AcceptOwnershipContext
--drop-trailing=<name>            # a published IDL appends an account its Rust lacks
```

**Read the output critically.** Most differences it reports are artifacts, and
the class doc enumerates the traps that have each cost real time: auto-wired
sysvars, structs matched against the wrong program in a monorepo, per-program
struct naming, and published IDLs that do not match their repo. `compared 0` is
a failure to compare, not a pass — hence the compared count is always printed.

What the six recorded invocations print, **measured 2026-08-14** against the
reference clones as they stood that day:

| Program | Output |
|---|---|
| Squads v4 | `compared 23 match 23` |
| CCTP Message Transmitter V2 (`--strip-suffix=Context`) | `compared 15 match 15` |
| Orca Whirlpools | `compared 61 match 61` — measured with `--drop-trailing=whirlpoolProgram` against the anchor-account client; re-measured 2026-09-26 with no flag against the metadata-channel client, same output |
| Pyth Solana Receiver | `compared 7 match 7` |
| Metaplex Token Metadata (shank) | `compared 58 match 58` |
| Solana Attestation Service (shank) | `compared 12 match 12` |

These are a smoke test for *the tool*: change it, re-run, expect the same output
against the same clones. They are not a standing claim about the clients, because
both inputs move — a `git pull` in a reference clone or a regeneration here shifts
the counts without anything being wrong. Date any number you put in this table.

Squads read `compared 18 match 18` when it was last recorded and has gained account
structs upstream since. Metaplex read `compared 58 match 57`, described as a `print`
IDL gap; both halves of that were wrong, and finding out why fixed two defects in
this tool rather than in any client — see below.

Paths to the Rust live in `AGENTS.local.md`.

### What the 2026-08-14 triage found

The tool reported nine differences against Metaplex Token Metadata. **All nine were
its own fault**, and the two causes were costing coverage everywhere, not just there.

*Names bound to the wrong account list.* The Java side was read with one regex,
`List<AccountMeta> (\w+)Keys\(.*?\)\s*\{\s*return List\.of\(` under DOTALL. A builder
with an optional account does not return `List.of(..)` — it fills an `ArrayList` with
`keys.add(..)` behind a null check — so from such a builder's name the `.*?` ran on
past the whole method and paired it with the *next* builder's accounts. Eight of the
nine were that: `mintNewEditionFromMasterEditionViaVaultProxy` was reported with one
account against the Rust's seventeen, while its builder had all seventeen in the right
order and `puffMetadata`'s list had been read in its place. Across this repository the
regex mis-bound 18 of the 1,337 `*Keys` builders and never saw another 44 at all. It
now locates each declaration and reads only that declaration's body, in both shapes.

*Commented-out Rust counted as declarations.* The ninth was `print`, rust=20 java=18.
Metaplex keeps `#[account(18, ..)]` and `#[account(19, ..)]` commented out above
`Print`, with a doc comment saying those accounts arrive through remaining-accounts
instead. The Anchor path had always stripped comments; the Shank path had not. Our
18-account client was correct and the IDL was correct.

Both fixes narrow what the tool reports rather than widen it, which is the direction
that matters: this thing is cited in both modules' `declineExclusionAudit` as part of
what carries the correctness of generated code, so a confident false positive spends
someone's afternoon and a false negative hides a real transposition. Every one of the
six invocations now matches.

## `stake-vectors.mjs`

```shell
cd <solana-program/stake checkout>/clients/js && pnpm install --frozen-lockfile
cd <this repo> && node tools/stake-vectors.mjs <that checkout>
```

Writes `idl-clients-spl/src/test/resources/stake/reference-vectors.txt`: one
instruction-data encoding per line, produced by upstream's own generated
JavaScript client. `StakeReferenceEncodingTests` builds the same arguments through
our generated builders and compares, which is the only Stake check that is not a
round trip through code this repository generated — a builder and the reader
beside it come from one IDL and agree by construction, so on their own they cannot
see a systematic change to the wire format.

Two things it is not. It is not ground truth: since 2026-08-25 our client and
upstream's JavaScript one are generated from the same file — the visited `idl.json`
upstream publishes — so they share an input exactly rather than merely descending
from a common pipeline, and the only evidence that input matches the deployed
program is the mainnet fixture in `StakeOnChainInstructionTests` — which records one
instruction's `data` and nothing else, so it ties the wire format to chain and is
silent on the account lists declared beside it in the same file. And it is not a
check you run — the bytes are committed and `check` compares against them on
every build.

**Do not re-run this on a schedule.** Not because the program cannot move — it can —
but because these vectors track instruction *data*, and upstream's repository moving
is not evidence that data moved. Measured twice: regenerating on 2026-08-25 across
upstream #498, #500 and #501 and a client bump from 0.8.0 to 0.9.0
(`@solana/kit` 7 to 8) reproduced all 38 vectors byte for byte, changing only the
three provenance lines in the header; re-deriving on 2026-08-31 against head
`32c334e` — #520, which removed four accounts from each of ten instructions —
reproduced all 38 again, because #520 changed no argument.

**What is not the reason is immutability, which this section used to claim.**
`6WU8Nxarf9fudRK5atWwjLY4vFaw5UrrWhL88qz7iCMJ` does carry `authority: null` (checked
against mainnet on 2026-08-25 at slot 441627724), but `Option::None` forecloses only
*transaction*-driven upgrades. The runtime replaces the ELF at feature activation,
and that is how this program reached `program@v5.0.0`: the Agave gate
`upgrade_bpf_stake_program_to_v5` (`STk5Xj8hdAx3sTzmtJ3QysKkq6X2A3yj73JtxttiRyk`)
activated at slot 427248000, which is byte-identical to
`ProgramData.last_deploy_slot` — the install left a deploy-slot move and no
transaction to read it from. `upgrade_bpf_stake_program_to_v5_1`
(`s51VGwCAgebo2745DSUris72RavoLkXGUmVJosESCXr`) followed at slot 443232000 on
2026-08-31 and installed `program@v5.1.0` the same way, moving no discriminant width,
argument layout or account list (reviewed 2026-10-13). Seventeen instructions and
this wire format are what is deployed today, not what is guaranteed; the next gate
activating on mainnet is the trigger to look, and a calendar still is not. `docs/PROGRAM_VERIFICATION.md` has the full
method.

Two things would justify running it. If the comparison ever fails, the committed
bytes say *that* the generated encoder diverged and re-deriving says *who is right*.
And if upstream's IDL grows an instruction, `everyInstructionHasAVector` fails until
one has a vector — hand-authoring those bytes would void the whole point, which is
that they come from an implementation neither this repository nor its generator
produced. A new instruction is itself worth a look before it is worth a vector: this
instruction set grows by feature gate, not by deploy, so an addition upstream is a
question about which gate carries it and whether that gate is live on mainnet before
it is a question about bytes. Either way the diff is the review.

## `token2022-vectors.mjs`

```shell
cd <solana-program/token-2022 checkout>/clients/js && pnpm install --frozen-lockfile
cd <this repo> && node tools/token2022-vectors.mjs <that checkout>
```

Writes `idl-clients-spl/src/test/resources/token_2022/reference-vectors.txt`: **155
vectors covering all 99 instructions `Token2022Program` declares**, each carrying both
the instruction data upstream's client encoded and the account list its builder
produced. `Token2022ReferenceEncodingTests` builds the same input through our generated
builders and compares.

The argument for it is the Stake one, one program over: a builder and the `IxData`
beside it come from one IDL through one generator, so they agree by construction and
cannot see a systematic wire-format change. What is new here is the **account list**.
The Stake vectors are instruction data only and are structurally blind to an account
order — the gap #520 walked straight through, described above. These vectors close it
for Token 2022 by calling the *key-argument* builder overload rather than the
`List<AccountMeta>` one, so address, writability and signer flag are compared for every
case. Measured: transposing two same-typed `PublicKey` parameters in one builder call
leaves the data comparison green and fails the account comparison, which is exactly the
defect class `GroundTruth.java` exists for and which Token 2022 cannot be
ground-truthed against, since it has no Anchor or Shank account structs to read.

Where the two clients could legitimately disagree, the test keeps a named
`EXPECTED_ACCOUNT_DIFFERENCES` table with a reason per entry and fails on any
difference not in it. **As of 2026-09-06 that table is empty** — all 155 account lists
agree exactly. Three shapes were checked and do not diverge: `syncNative`'s rent sysvar
is optional in the IDL but *defaulted* by upstream rather than omitted, so both sides
emit it; the eight instructions with genuinely optional accounts are the only ones
upstream renders with the `omitted` strategy, and the generated builders drop a null
account the same way; and every account either side declares a signer is marked one on
both. What is deliberately outside the comparison is anything appended past the
declared account list — upstream's `multiSigners`, and the `signers` / `sources` arrays
— which no IDL expresses and no generated builder emits, so the vectors pass them empty.

Four instructions upstream's client exposes have no vector, and the script's header
says so rather than inventing bytes: `batch` is a client-side packing helper that
idl-src-gen skips, which is why the IDL declares 100 instructions and
`Token2022Program` has 99; `createAssociatedToken`, `createAssociatedTokenIdempotent`
and `recoverNestedAssociatedToken` belong to the Associated Token Account program,
carried in this IDL's `additionalPrograms` and generated into the `associated_token`
package at a different address.

**Do not re-run this on a schedule**, for the reason given under `stake-vectors.mjs`:
these vectors track instruction data and account lists, and upstream's repository
moving is not evidence that either moved. Run it to adjudicate a comparison that has
failed, or to cover an instruction the IDL has grown — `everyInstructionHasAVector`
fails until a new one has a vector, and hand-authoring those bytes would void the whole
point of them. Either way the diff is the review.

Like the Stake script it transpiles the checkout's TypeScript with that checkout's own
`tsc` into a temporary directory, because the `AccountState`, `AuthorityType` and
`ExtensionType` encoders need those `enum`s at runtime and Node's type stripping cannot
erase them. It compiles `src/generated` rather than `src`: the hand-written helpers
beside it are not the encoder under comparison. Nothing is written inside the checkout,
and a dirty tree under `clients/js/src/generated` or the lockfile is refused rather
than recorded.

## `token2022-account-vectors.mjs`

```shell
cd <solana-program/token-2022 checkout>/clients/js && pnpm install --frozen-lockfile
cd <this repo> && node tools/token2022-account-vectors.mjs <that checkout>
```

Writes `idl-clients-spl/src/test/resources/token_2022/accounts/reference-decodes.json`: what
upstream's `getMintDecoder()` and `getTokenDecoder()` make of **43 buffers** — the 25
mainnet accounts pinned beside it, and 18 built in the script to probe the edges the
corpus cannot: an account that stops at its base state, one that carries the type byte
and nothing after it, zero tails of one to six bytes, an entry after a zero word, an
unknown extension id, a wrong type byte, a pre-initialization mint, length words too
short and too long, a truncation inside the mint padding, and the multisig. Each row
records the decoded value or the error. `Token2022ReferenceDecodeTests` runs the
generated `Mint.read` and `Token.read` over the same bytes and compares outcome and
fields, keeping a named table of the divergences it expects — the generated reader
decodes what the IDL declares past a zero word where the program, sava-core and
upstream stop — and failing on any other.

The argument is the sibling script's, on the account side: every other account test
here reads a buffer with the generated reader and asserts what it produced, so there is
one reader, and a systematic misreading is invisible to it. Upstream's is a second
implementation, with one caveat the script's header spells out: `mint.ts` and `token.ts`
are rendered from the IDL, but the TLV walk they delegate to is `src/hooked/extensions.ts`,
hand-written by the program's maintainers to stop at a zero word the way the program
does, so over the extension region this compares against a person's reading of the
program rather than a second rendering of the document. That is why the script compiles
`src` rather than `src/generated`, and why the validator's own `jsonParsed` decode of each
mainnet account — the genuinely independent oracle, which `Token2022AccountConformanceTests`
reads — sits beside the bytes and is not consulted here.

Not ground truth, for the reason the other two vector scripts give: both sides descend
from one IDL. Do not regenerate on a schedule; run it when a comparison has failed or
the corpus grows, and review the diff.

## `stake-pool-idl/`

```shell
# derive the IDL, then regenerate the client from it with idl-src-gen as usual
cargo run --locked --manifest-path tools/stake-pool-idl/Cargo.toml -- idls/spl_stake_pool.json
# derive it and fail if the committed file differs
cargo run --locked --manifest-path tools/stake-pool-idl/Cargo.toml -- --check idls/spl_stake_pool.json
```

Not a check: this is where `idls/spl_stake_pool.json` comes from, and **that file is
never edited by hand**. It is the one program here generated from a local IDL, because
there is nothing to point `idlURL` at. `solana-program/stake-pool` publishes no IDL in
its repository or on chain, its one pull request adding one (#270) was closed unmerged
in 2025, the program carries no Shank or Codama annotations, and its `generate:clients`
script is `exit 0`. The IDLs third parties host are stale (0.7.0 to 2.0.1 on
2026-11-15) and each carries the kind of error this tool exists to prevent.

What upstream does publish is the crate, at the release that is deployed, with a
builder function for every instruction. The tool links it and takes each part of the
IDL from the strongest source the crate offers:

| Part | Source | What breaks if upstream changes it |
|---|---|---|
| account order, writable, signer, optional | the `AccountMeta`s upstream's builders return, called with sentinel keys | the derived file changes |
| account names | the builders' parameter names, read from each signature in the crate's source and matched to the keys in the order they are passed; three addresses a builder derives by itself, and the well-known programs and sysvars, are named in the tool | the derived file changes; a builder that gains or loses a key parameter stops the tool |
| argument names | the enum's field names, used to construct the real variant; a tuple variant's field takes the name of the one builder parameter of its type | the tool stops compiling, or panics |
| argument types and order | the same construction, then bytes: the values encoded by the tool in the order it lists them must be the enum serialized directly, which must be every builder's data | the tool panics |
| defined types | the crate's Borsh schema | the derived file changes |
| errors | enumerated from the crate, code by code | the derived file changes |
| docs, error messages | upstream's doc comments, read as text from the crate's source, with a variant's `#[deprecated]` note in front | the derived file changes |

**No flag comes from a doc comment.** The enum's `[w]`/`[s]` markers disagree with the
builders in places, and the markers are dropped from the text that is carried. Where the
two disagree the builder is never the weaker, so what it sends is what the program
accepts: on every writable flag measured below the program needs what the builder sends.
Signing is the one place a builder asks for more than the program checks, described
below. There is also no override table: a flag this tool cannot derive correctly is a
reason to change how it derives, not to list exceptions, which would be hand-editing
with an extra step.

The crate is pinned by exact version in `Cargo.toml` and by registry checksum in the
tracked `Cargo.lock`, and both are stamped into the file's program docs. **To follow a
deploy**: move the version to the deployed release, `cargo update -p spl-stake-pool`,
derive, regenerate, and review the diff like any regeneration. Cargo writes its build
output to `tools/stake-pool-idl/target/` unless `CARGO_TARGET_DIR` says otherwise; that
directory is ignored.

**The lock file moves only on purpose.** Both commands pass `--locked`, so a lock that
no longer satisfies `Cargo.toml` stops the build instead of being rewritten by it. A
refresh is a commit of its own, and what it may take depends on the crate:

- The `solana-*` and `spl-*` crates are the graph `spl-stake-pool` was released with, so
  they move with the pin. Between deploys they take patch releases on the line they are
  on, and not a patch that brings a new minor or major of another of them with it.
- Every other crate moves to its newest compatible release.

Either kind of release is taken only after it has been public for a waiting period,
which gives a problem with it time to surface before it is built here. A release still
inside its wait is passed over for the newest one that is not, transitive picks
included.

A refresh is accepted when the graph holds no release known to be compromised, the tool
builds with `--locked`, and `--check` still passes. A refresh leaves the
`spl-stake-pool` entry alone, and that entry is the only part of the lock written into
the file, so a refresh that changes the derived file is a finding, not something to
regenerate through.

Measured **2026-11-15**, when this replaced the hand-maintained file, with crate 2.2.0
(source identical to the `program@v2.2.0` tag, `diff -r`):

- Against the hand-maintained file as it stood until that morning (`7e6791ba`), the
  derived account lists were equal in order, writable, signer and optional for all 27
  instructions but for three flags that were wrong in it and one deliberate
  difference. The three: `initialize`'s pool mint and manager fee account read-only,
  and `cleanupRemovedValidatorEntries`'s stake pool read-only, each a `[]` copied from
  the doc comment where the builder sends `AccountMeta::new`. The first two had been
  corrected by hand earlier that day, in the fix that let a pool initialize with a
  reserve surplus; the third is corrected by the derivation.
- The deliberate difference is `initialize`'s custom deposit authority. Upstream's
  builder asks it to sign; `process_initialize` only stores the key. The generated
  client now asks for the signature, and the hand-written `StakePoolProgram.initialize`
  still does not, so that an authority that cannot sign a transaction can be set at
  initialization. `StakePoolProgramEquivalenceTests.initialize` pins both.
- Arguments, discriminators and defined types were identical. So were all 45 error
  codes and names, and every message but 26, whose doc comment 2.2.0 rewrote.
- 34 account names changed to upstream's parameter names, and the generated parameter
  names with them. Upstream is not consistent across builders (`stake_pool_withdraw`,
  `withdraw_authority`), and some of its names say less than the ones they replace:
  `validator` is the validator's vote account, `stake` and `stakeAccount` are the
  validator stake account, and `newSolDepositAuthority` is `setFundingAuthority`'s new
  authority whichever of the three it sets.
- The Metaplex metadata program became a default value on the two metadata
  instructions, since upstream's builders fill it in. idl-src-gen still takes it as a
  parameter.

One thing an IDL cannot say, and this one does not: `UpdateValidatorListBalance` is
followed by a pair of accounts per validator in its range. The tool asks both of its
builders for an empty range and describes the seven fixed accounts; upstream's line
about the pairs is carried into the instruction's docs.

**The prose is upstream's, errors included.** It becomes the generated javadoc, and the
tool cannot tell a true sentence from a false one. Read against the 2.2.0 handlers on
2026-11-15, these carried statements are not what the program does, and the
hand-written `StakePoolProgram` is where the checked version of each belongs:

- `initialize`: the reserve need not "have zero balance" (it must hold at least its
  rent-exempt minimum, and the rest is minted to the manager's fee account); the pool
  mint is not "owned by" the withdraw authority (that is its mint authority); and the
  deposit authority "defaults to the program address generated using
  `find_deposit_authority_program_address`" only when the account is left out, not
  when that address is passed.
- `removeValidatorFromPool` has no minimum-balance precondition.
- `withdrawSol` and `withdrawSolWithSlippage` do not require the lamports to go to a
  system account.
- Error 20 says the list size "does match" where it means does not, and error 25
  describes the withdraw check in the words of the deposit one.

## `programmatic-signer-devnet.mjs`

```shell
# capture what the program has executed, and the fuzz seeds
node tools/programmatic-signer-devnet.mjs --seeds idl-clients-spl/src/test/resources/fuzz/executionMessage
# list and fetch again, and fail unless every committed record is reproduced
node tools/programmatic-signer-devnet.mjs --check
```

Needs devnet and Node 20 or later, and installs and sends nothing. The script's header says what
a record is evidence of and why it refuses any build but the one it names. After a redeploy, read
the new build against its source before moving the deploy slot and payload hash in the script,
and capture into a fresh directory: a capture never mixes two builds. The tests pin how many
records of each kind they read, so a capture that grows moves those numbers with it.

## Adding to these

First ask whether it belongs here at all: if the check needs nothing outside this
repository, it is a test, and it should live next to the code it reasons about where
`check` will run it. Otherwise keep it runnable from the repo root, and keep what it
needs out of the repo — `GroundTruth.java` uses nothing but the JDK and stays out of
`settings.gradle.kts`, and the `*-vectors.mjs` scripts borrow a checkout's
`node_modules` rather than adding a package manifest here. A new language is a decision, not a
convenience: it needs a `.gitignore` whitelist rule, and whoever runs the tool next
has to already have it. If a script starts needing per-program special cases beyond
a flag, that is a sign the case belongs in `docs/PROGRAM_VERIFICATION.md` as prose
rather than in code — the analysis is the durable part, the parsing is not.
