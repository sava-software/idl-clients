# AGENTS.md

Guidance for AI coding agents (and humans) working in this repository. This file holds what
every task needs. The linked documents hold what one task needs; read them when that task comes
up. By default Codex loads 32,768 bytes of project instructions and tells the model nothing
about the rest, so keep this file well below that.

Machine-specific paths (where idl-src-gen and the reference clones live) are in the git-ignored
`AGENTS.local.md`. Consult it, and add paths there rather than here.

## What this repository is

Java clients for on-chain Solana programs: building instructions and reading accounts.

- **Generated source**, under each program's `gen/` package: instruction builders, account and
  type (de)serialization, PDA helpers and error enums. The separate **idl-src-gen** project
  generates it from each program's IDL using `main_net_programs.json` and `dev_net_programs.json`.
- **Hand-written layers** on top, everywhere outside `gen/`: clients, accounts registries, PDA
  helpers and utilities, for what an IDL cannot say (below).

Modules:

- `idl-clients-spl/`: SPL and core programs, and the generated commons every client shares.
- `idl-clients-bundle/`: third-party programs, and REST clients for off-chain services such as
  Jupiter's swap, price and token APIs.

For changes to the public API or behaviour of core Solana functionality, update
`libraries/idl-clients.mdx` in the hosted docs repository (`../docs`, sava.software) and commit
there in the same task. Keep third-party program details off that page (Jim, 2026-12-14).

## Commit messages and releases

Conventional commits, written for **users of this library**: what changed for a caller and why,
not how the work was done. Never append a tool-specific trailer: no `Claude-Session:`, no
`Co-Authored-By:` for an assistant, no generator footer.

release-please cuts releases with `always-bump-patch`, so every automated release is a patch,
whatever the commits say. A break still gets its own section in the changelog, but the version
does not show it, so the commit body has to carry the migration advice in full.

**A generated change that follows the deployed program is not a breaking change of this
library**, whatever it adds, removes or reshapes: following the program is what keeps callers'
code working. That holds when the program or its published IDL changed, and equally when a pin,
a `fieldTypes` correction, the `deployed` channel or an `idlFile` bridge moves a client onto a
document that describes the program. Mark it with neither `!` nor `BREAKING CHANGE:`, and say in
the body what callers must update or recompile. A hand-written API change that breaks a caller,
or a generated change that idl-src-gen itself causes, is still marked.

A minor bump is manual: a `chore: release <x.y.z>` commit with a `Release-As: <x.y.z>` footer.
Decide it when a release has gathered enough breaks of this library's own API that consumers
should read the notes, not counting generated changes that follow the program. The first
component is the Java version the library targets.

**Release checklist.** Merge a release pull request only after idl-src-gen's
`consumer/release-check.sh` passes. No workflow runs it. From the idl-src-gen checkout, use a
`certify-generator` run of a revision that supports both configs. Set `generatorRun` to that
run's absolute path, `runDir` to a new absolute path and `pr` to the release pull request number.

```shell
consumer/release-check.sh prepare --run-dir="$runDir" --consumer="$(cd ../idl-clients && pwd)" \
  --generator-run="$generatorRun" --pr="$pr" \
  --config=main_net_programs.json \
  --config=dev_net_programs.json --rpc=https://api.devnet.solana.com
```

Run `certify` with an explicit fuzz budget, including the checks in `.github/release-check.tasks`,
then `confirm` immediately before merging and `released` once the tag exists. See the script's
header for usage. Keep the run directory after the merge for its receipts. For Maven Central,
see [docs/RELEASING.md](docs/RELEASING.md).

## Never hand-edit generated files

Never patch an IDL or splice versions together, even with a script. When pinning a published
IDL with `idlFile`, keep the entire document byte for byte. Defer unsupported changes until
the program owner publishes a corrected IDL (Jim, 2026-12-14).

One exception to byte for byte: pin a document published in Anchor's old (pre-0.30) format as the
unedited output of `anchor idl convert`, because the generator overwrites an old-format `idlFile`
with its conversion (Jim, 2026-12-23).

- **`gen/`**: a wrong client is fixed in idl-src-gen, then regenerated.
- **`idls/`**: the managed stores are idl-src-gen's to write. `idls/spl_stake_pool.json` is
  derived by `tools/stake-pool-idl` from the published `spl-stake-pool` crate, because Stake
  Pool publishes no IDL; fix the tool or move its crate version, then derive and regenerate
  ([tools/README.md](tools/README.md)).
- **`.github/report-evidence.sh` and `.github/hooks/pre-push`**: vendored from idl-src-gen
  ([docs/GENERATION.md](docs/GENERATION.md), "Movement evidence").

Always generate mainnet with `--report=idl-change-report.txt` and devnet with
`--rpc=https://api.devnet.solana.com --report=idl-change-report-devnet.txt`. Commit both reports
each run writes with the records it moved. A change to a generated `sources.json` hash without
a matching change to the movement report means the generation was run without retaining its channel-movement
evidence. Answer a redeploy line that says *review required* with a `"review"`
verdict in the corresponding config. [docs/GENERATION.md](docs/GENERATION.md) has the commands,
how to choose a client's IDL and read a `sources.json`, staged and unpublished clients,
adding a Shank program, and return data, which the generator does not read.

## The program's Rust is the ground truth

An IDL is a lossy artifact, and some teams publish a stale one or none. It often does not say
how to derive an account or which accounts have sentinel or default values, and it cannot say
what `remaining_accounts` a handler reads, what an argument's units and valid range are, or how
instructions combine. The
hand-written layer encodes the answers, so it has to follow the programs and not just their
IDLs.

When writing or updating it, read the program's Rust whenever it is available:

- The instruction handler and its `#[derive(Accounts)]` context (Anchor) or account parsing
  (native, Shank) give account order, writability, signers, optionality, PDA seeds and
  `remaining_accounts`.
- Constants, error enums and discriminators are checked against the source, not the IDL alone.
- With no IDL, or a stale one, the source, or failing that on-chain transactions, is the only
  reliable basis for an instruction.

If a program's repository is not cloned yet, clone it into the reference directory
`AGENTS.local.md` names.

**Read [docs/PROGRAM_VERIFICATION.md](docs/PROGRAM_VERIFICATION.md) when adding a program,
chasing an instruction that fails on chain, or auditing a client.** It covers asking the
deployed program what it dispatches, when to leave the on-chain IDL, diffing account order with
`tools/GroundTruth.java`, and the `remaining_accounts` shapes that have shipped as defects. Two
rules from it hold everywhere:

- The on-chain IDL is the default source of a client. That it agrees with our generated code
  proves nothing about the program: a deploy does not update it, and a team can also write it
  before the deploy it describes.
- In a third-party program, report only a genuine bug worth an upstream pull request: file,
  symbol, wrong and correct behaviour. Mirror what the deployed program enforces, and leave
  harmless divergences alone. Issues in sava-software's own repositories are reported and fixed
  normally.

Accounts the program reads and its IDL does not declare belong in a hand-written
`*RemainingAccounts` helper that cites the Rust handler in its javadoc. A trailing optional
account that the IDL does declare is already in the generated builder.
Before writing or changing one, read section 3 of PROGRAM_VERIFICATION.md: variable-size groups
and an account taken off the front of the list have both shipped as defects.

### PDA helpers require the official program source

Never write or fix a PDA helper from the IDL alone. An Anchor IDL cannot say how a numeric seed
is encoded, and programs differ: Kamino uses `sequence_number.to_le_bytes()`, Orca
`start_tick_index.to_string()`. A wrong guess derives an address that does not exist. A Codama
IDL does carry the encoding, but can model it wrongly, so the rule holds for it too.

1. Read the seed construction in the program's official Rust or TypeScript: `seeds = [...]` in
   the handler or context, or the SDK's derive functions.
2. If it is not clear which repository is the official one, **stop and ask**. Do not infer seeds
   from forks, third-party SDKs or the IDL.
3. Test against real on-chain addresses, since a real account is the program's own PDA output.
   Fetch one during development, take its seed inputs and the PDAs it stores (or its own
   address), and pin them as constants the helper must reproduce; `OrcaPDATests` and
   `LoopscalePDATests` show the pattern. Tests never touch the network. If a derivation has no
   real instance to anchor to, say so instead of asserting a value the helper under test
   computed.

## Build and test

```shell
./gradlew check                                # full build and tests
./gradlew :idl-clients-bundle:compileJava      # compile one module
./gradlew :idl-clients-bundle:test             # test one module
```

Resolving dependencies needs GitHub Packages credentials ([README.md](README.md), "Build").

Every artifact Gradle resolves, a sources jar aside, is verified against
`gradle/verification-metadata.xml`. The rules and the update procedure are sava-build's README,
"Verifying sava artifacts". What this repository adds:

- A dependency change or a policy edit owes two runs, both without the configuration cache,
  because a reused entry resolves nothing and so verifies nothing. Only the second resolves the
  dependency-analysis plugin's chain:

  ```shell
  ./gradlew --no-daemon --no-configuration-cache check resolveVerificationTools
  ./gradlew --no-daemon --no-configuration-cache -PdependencyAudit checkModuleDirectivesScope
  ```

  A new BOM or parent POM, and every trim of the policy, owes both once more from an empty
  `GRADLE_USER_HOME`, because a warm cache hides metadata a cold one fetches (that README's step
  4). A write of the policy takes both too, with `build` in place of `check`.
- A policy edit also runs `./gradlew --no-daemon verificationKeyStatus` from the root.
- The README says how to answer a failure: step 2 for an artifact Gradle refuses, "The guard"
  for `verificationPolicy` and "Key status" for `verificationKeyStatus`.
  `--dependency-verification lenient` is for two runs only: a `-PsavaBuildLocalRepo` build,
  whose artifacts are unsigned, and one that includes a sibling repository this policy refuses,
  which never gets a rule.
- No IDE sync is owed after a policy change or a wrapper bump, and a session never asks for one.
  The end of the README's "Adopting and updating" says which changes a session reports because
  only the IDE's sync exercises them.

`tools/` holds scripts that need something outside the repository, such as a program's checkout.
A check that does not is a test. None is wired into Gradle or CI
([tools/README.md](tools/README.md)).

## Hardening: mutation testing and fuzzing

The hand-written parsers and math are covered by PIT mutation testing (`pitest<Suite>`) and
Jazzer fuzzing (`fuzz<Name>`), through sava-build's hardening plugin. Neither is part of
`check`. Each module's `hardening {}` block declares its suites and fuzz targets. The full
policy is sava-build's `HARDENING.md`, and `./gradlew :<module>:hardeningHelp` is the authority
on what a task does.

The block below is what `./gradlew -q :idl-clients-spl:hardeningAgentTemplate` prints. Nothing
checks this copy, so take it again on each sava-build bump and re-read the notes under it
against what changed.

<!-- hardening-template block:start -->
- Work with the module's `test` task; a push needs `check`. Unless it bumps sava-build
  (next bullet) it owes no `pitest<Suite>`, no `qualityGate` and no record upkeep, and an
  already-red suite does not hold it. No suite is owed per commit, amend or review round.
- No CI workflow runs a mutation suite, even to report. The suites are a gate twice, both
  local. At a release: `hardeningCertify` (or `:hardeningCertifyAll`), which must pass
  first unless this repo's notes say only its owner consumes its releases; the owner may
  then release first, and a failure gets a patch release. And every `pitest<Suite>` once
  with `-PnoMutationHistory` before the push of a sava-build bump, unless the reachability
  rule in sava-build's HARDENING.md (Lifecycle) says the bump owes none; a suite that run
  finds red is fixed before the push, whichever change left it red. A change a gate forced
  goes back through review as a delta and owes the gate again for the suites it can reach.
- `pitest<Suite>Verify` answers one way: it keeps its report while only recompiled Java
  sources changed and every recompiled class is byte-identical, which proves that suite is
  owed nothing; a refusal names its cause and proves nothing by itself.
- A scoped mutation run, `pitest<Suite> -PmutateOnly=<class-globs> -PnoMutationHistory`
  over the classes being worked on, is a tool for writing tests: read it for what that
  suite's tests miss in the code just written or fixed. It is expected after writing or
  rewriting logic whose wrong answer is silent, and after a bug fix to see what they miss
  in the fix; elsewhere it is optional. It never holds a push. Before any record decision,
  re-run unscoped with `-PnoMutationHistory`: scoped and `[history]` reports support none.
- An unkilled mutant has three outcomes: kill it with a test that asserts the
  property it breaks, refactor it out of existence, or accept it with a written
  reason in `config/pitest/README.md` and a family label on the row. Refreshes seed
  rows `# untriaged`; triage replaces that label. Never accept a `NO_COVERAGE`
  mutant as equivalent; it is an untested line. A scoped run lists accepted mutants too.
- A mutant is a question, not a specification. State the intended property and an
  oracle independent of the implementation before writing the killing test. If they
  contradict current behaviour, prove the bug with a failing regression test first,
  then fix production; never lock a bug in with a passing assertion.
- Write records only through the installed writer tasks: `BaselineUnion` adds reviewed
  rows, `BaselineRetag` refreshes `# line` metadata, `BaselinePrune` deletes only after
  two matching fresh history-free previews, `BaselineUpdate` is for a first seed or a
  reviewed complete rewrite, and `pitest<Suite>BaselineRebase` follows a PIT,
  PIT-plugin/tool-artifact, ArcMutate-base, or certificate change. Never hand-edit
  baseline rows or provenance stamps.
- Baseline keys are line-less (`class,method,mutator,STATUS`); `# line` tags are review
  metadata that belong to their row: a hand edit is a hand-edited row. Identical rows are
  sibling mutants and the comparison is a multiset: never hand-dedupe.
- `config/pitest/README.md` holds the arguments in force, each updated in place and
  never appended to as a pass report: a family's members, reason, oracle and the
  condition that invalidates it; an audited timeout's cause. The totals the build prints
  are not restated there; the measurements it cannot reconstruct are kept.
- A new `TIMED_OUT` mutant is a reviewer stop, never detection. Record it in
  `config/pitest/<suite>-timeouts.csv` with a cause and argue it in the README; only
  `cause:liveness` certifies. A member whose coordinate has left the population is
  removed by hand after one fresh history-free run with valid committed provenance
  omits it; while provenance is invalid, repair or rebase it first.
- Tests are deterministic: fixed seeds, no sleeps, a clock with a non-zero origin,
  stubs that return distinguishable non-default values, and the subject built inside
  the test body. Exclusions must cover the test source set, not a naming convention.
- Git-ignored scratch sources (`Integ.java` drivers) never sit in a hardened project's
  `main` or `test` source set; keep them in a git-ignored `scratch` source set instead.
- Verify by the absence of failures: trust the exit code and the `.running` sentinel,
  not a summary. `MINION_DIED` and `RUN_ERROR` are not results: re-run once, unless the
  plugin says it did. A suite that got faster without getting narrower is a bug report.
- Fuzz findings become a committed seed input and a named regression test. Run
  `fuzzAll` locally with an explicit `-PmaxFuzzTime` and `-PmaxParallelFuzzTargets`
  before a release. Where one thing has two representations, fuzz the differential.
- `./gradlew :module:hardeningHelp` lists the installed tasks and options and locates
  sava-build's HARDENING.md, which argues every rule above and lists what a release owes.
<!-- hardening-template block:end -->

This repository's own facts:

- **Suites:** `pitestSpl` in idl-clients-spl, and `pitestOrca`, `pitestScope` and
  `pitestClients` in idl-clients-bundle. `pitestSpl` and `pitestClients` are catch-alls by
  exclusion, so a new hand-written class is mutated by default. Generated `gen` packages are
  excluded everywhere.
- **Records:** each module's `config/pitest/README.md` holds what its suites exclude, the
  mutator choices and the argument behind every accepted row. `HISTORY.md` beside it is an
  unmaintained journal.
- **The ArcMutate licence** (`arcmutate-licence.txt`) is tracked on purpose, so that anyone who
  clones can run the suites. It is an open-source licence for `software.sava.*` and no
  credential. It expires on 2027-08-15, and its hash is bound into each suite's toolchain
  record, so renewing it owes a `pitest<Suite>BaselineRebase` for every suite.
- **Local drivers** named `Integ.*` are git-ignored and live in `src/scratch/java`, in the
  package they exercise. `compileScratchJava` compiles them, and `check` never runs them.
- **PIT runs on the class path**, while the `test` task runs on the module path. Before
  declaring a service or a test-only provider, read "The class path is PIT's world" in
  sava-build's `HARDENING.md`.

Adding a fuzz target:

- The harness is a `*Fuzz.java` in the test sources with `public static void
  fuzzerTestOneInput(byte[])` and no Jazzer imports, so it compiles with the regular tests.
  Register it with `fuzz.register(...)`.
- Garbage in means a `RuntimeException` out; any other throwable is a finding. On a successful
  parse, assert what must hold across methods: round trip, determinism, length against header.
- Give it a `seedCorpus` under `src/test/resources/fuzz/<name>/`, with real account dumps where
  a structured layout is out of a mutator's reach. Replay tests are generated.

## Conventions

- The root `.gitignore` is a **recursive whitelist**: every path is ignored unless a rule
  re-includes it. A new kind of tracked file, such as a new resource extension or config
  directory, needs a rule there or it is silently untracked.
- Hand-written code follows the generated style: two-space indent, `final` parameters, records.
