# Generating clients and reading their records

Read this before regenerating, before editing either cluster's config, and when a
`sources.json` or a change report has to be interpreted. It holds what this repository decides. How
the generator behaves is idl-src-gen's `idl-src-gen/docs/config-layer.md`, called config-layer.md
below. Whether an IDL describes the deployed program is
[PROGRAM_VERIFICATION.md](PROGRAM_VERIFICATION.md).

## Run a generation

From an idl-src-gen checkout, run the command for the cluster you are updating. For a full
regeneration run mainnet first, since it owns the shared Java classes. Always pass the devnet
endpoint explicitly. Token has the same program and metadata addresses on both clusters.

```shell
./genSrc.sh --config=../idl-clients/main_net_programs.json --report=idl-change-report.txt
./genSrc.sh --config=../idl-clients/dev_net_programs.json --rpc=https://api.devnet.solana.com \
  --report=idl-change-report-devnet.txt
```

Commit each run's movement and gap reports with what it generated. Keep report paths separate
so the second run cannot overwrite the first run's evidence. When adding a devnet package outside
the existing pattern, update [the report mapping](../.github/report-evidence.reports).

- The movement report named by `--report` records a change only on the first run that sees it.
  That run also rewrites the records the next one compares with.
- The corresponding `-gap.txt` file is the standing state, recorded reviews included. It is rendered
  whether or not anything moved, so it is no evidence of movement.

`genSrc.sh` refuses to start (exit 6) while the movement report on disk has entries that HEAD
does not hold, since a second run would overwrite the only copy. The refusal says how to keep
the report and when it can be discarded. Exit 9 means that none of the sources a program's row reads
held an IDL; its last generated client stays as it was.

## Movement evidence

A commit that moves a record in a `sources.json` carries that generation's movement report.
`.github/report-evidence.sh` is the gate, and its header is the specification. The
`Report Evidence` workflow runs it over every push to `main`, and the pre-push hook runs it before
any push, while a commit can still be amended:

```shell
git config core.hooksPath .github/hooks   # redirects every hook lookup to that directory
```

A record moved with no generation behind it, such as a hand-fixed hash or a package repointed at
another address, says so in commit trailers: one `Report-Evidence:` with the reason, and one
`Report-Evidence-Path:` per moved record. The gate prints the set it expects.

The script and `.github/hooks/pre-push` are byte-identical copies of `consumer/` in idl-src-gen,
because the keys they look for are a contract with the serializer there. **Never edit the copies
here**: fix them in idl-src-gen, then run its `consumer/sync.sh`. The workflow and the scheduled
monitor fail when the copies differ.

## Answering a redeploy

Answer a redeploy line that says *review required* in the reporting cluster's config with
`"review": {"deploySlot": N, "verdict": "…"}` on the program. The gap report then
carries the verdict. After a later deploy it says that the review predates that deploy, until the
program is reviewed again.

## Choosing the IDL a client is generated from

The generator picks among a program's on-chain IDL accounts unless its config row
says otherwise (`deployed`, `idlURL`, `idlFile`). See config-layer.md for the selection rules.
What it cannot decide:

- **Which of two on-chain IDLs has the right accounts.** When they disagree on an account list, read
  both against the Rust and declare `"deployed"`. Orca's anchor account declares a trailing
  `whirlpool_program` that its Rust never had, at the same version as its metadata PDA, and the
  client generated from it passed that account as the first remaining account for four months.
- **Whether the program already runs what the IDL describes.** A team can write its on-chain IDL
  ahead of the program, so when the IDL a client is generated from moves, check that the program has
  what it adds before shipping it. A move with no deploy is the obvious case (Jupiter Swap). A deploy
  in the same window does not clear it: Kamino Vaults deployed one build and published another's IDL
  ten minutes later.
- **Whether to leave the on-chain IDL.** That needs evidence about the deployed program
  ([PROGRAM_VERIFICATION.md](PROGRAM_VERIFICATION.md), "Choosing an `idlURL` override"). What was
  recorded for the overrides in force is in the program's `review` verdict or in
  [the bundle's record](../idl-clients-bundle/config/pitest/README.md).

## Reading a `sources.json`

Each generated client's `gen/` holds the `idl.json` it was generated from and, for a program with a
row of its own, a `sources.json` that records the published IDLs the generator could read. One that is
missing from it may have failed to answer. config-layer.md says what each field and file is. What they
prove:

- **`matchesDeployed: true` says only that we copied what upstream published.** It cannot tell that
  from upstream having stopped publishing.
- **`lastDeploySlot` is the field to check against chain:** the slot the program's executable was
  last written at, by a deploy transaction or by the runtime at a feature activation. When the slot on
  chain is still the recorded one, the program has not changed since, which an IDL-to-IDL diff cannot
  show. The recorded slot alone shows nothing: a run that could not read a new image keeps the old one.
  A program without an upgrade authority is not exempt, because the runtime can still replace it
  (PROGRAM_VERIFICATION.md, the Stake example).
- **A moved `hash` says that a document's content changed, never in which direction.** A `vcs.json`
  likewise means the repository copy differs, not that it is ahead; several are behind chain. Read
  the two documents.
- **Where a pinned repository copy generates the client, a `vcsHead.json` means the branch now serves a
  different document,** so the pin is due a review.
- **A client can differ from its `idl.json` by configuration.** Only some of those settings are
  recorded, so read the program's row in the corresponding config too.

## The staged (`next`) client

`"generateNext": true` generates a second, unexported and unpublished client from a program's
repository copy, for a repository that is genuinely ahead of its deploy. No program uses it today.
Before turning it on:

- Read the two documents. Divergence alone does not mean ahead.
- Pin the source to the package version or commit that was reviewed. A mutable `@latest` can change
  with no diff here.
- Divergence is measured with documentation included. A repository copy that carries none, as
  Kamino's SDK does, keeps a staged client alive for good, ahead or behind.

## Generated is not the same as published

A client that duplicates a mainnet client, such as `kamino.staging.lend` or
`phoenix.dev.perpetuals`, is generated for its channel record and left out of the library.
Set `"exportPackages": false` on the program or its config and include the package under
`unpublished` in the module's `build.gradle.kts`. An unexported package is still reachable
on the class path, and an exported package missing
from the jar fails every module-path consumer. `ModuleJarAuditTests`, inside `check`, holds the two
equal.

## Adding a Shank program

For a Shank IDL (`"origin": "shank"` in a document that is not a Codama one) the generator invents no
account discriminator. Compare the accounts with live bytes before trusting the layout. When the
bytes start with a tag the IDL does not model, declare it in `accountDiscriminators` on the program, as
Solana Attestation Service does: without it the fields are read from offset 0, which is silently wrong
by the width of the tag. Pin the result against live account bytes, as `AttestationAccountTests` does.

## Known gap: instruction `returns`

An Anchor instruction may declare `"returns"`, the type the program hands back through
`set_return_data`. The generator does not read it, so no decoder is generated, and a caller decodes
`simulateTransaction`'s `value.returnData` or `getTransaction`'s `meta.returnData` by hand.
Instruction encoding and account order do not depend on it. An event reader is no substitute, since
return data carries no event discriminator. To list the instructions it concerns:

```shell
find idl-clients-*/src/main/java -path '*/gen/idl.json' -print0 |
  xargs -0 jq -r '.instructions[]? | select(.returns) | "\(input_filename) \(.name)"'
```
