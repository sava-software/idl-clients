# Generating clients and reading their records

Read this before regenerating, before editing `main_net_programs.json`, and when a
`sources.json` or a change report has to be interpreted. What each config key does is
`idl-src-gen/docs/config-layer.md` in the idl-src-gen repository. Whether an IDL describes the
deployed program is [PROGRAM_VERIFICATION.md](PROGRAM_VERIFICATION.md).

## Run a generation

From an idl-src-gen checkout:

```shell
./genSrc.sh --config=<idl-clients>/main_net_programs.json \
  --workDirectory=<idl-clients> --report=idl-change-report.txt
```

One run writes two reports, and both are committed with what it generated:

- `idl-change-report.txt` is the movement this run saw. An entry appears once, on the run that
  first sees a change, because that run also rewrites the records the next one compares with.
- `idl-change-report-gap.txt` is the standing state: every channel that disagrees with the
  `idl.json` its client was generated from, every client configured to deviate from that document,
  and every recorded review. It is rendered whether or not anything moved, so it is no evidence of
  movement.

`genSrc.sh` refuses to start (exit 6) while the movement report on disk has entries that HEAD
does not hold, since a second run would overwrite the only copy. The refusal says how to keep
the report and when it can be discarded. Exit 9 means a configured program had no IDL at all; its
last generated client stays as it was.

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

A redeploy line that says *review required* is answered in `main_net_programs.json`, not in a
commit message: `"review": {"deploySlot": N, "verdict": "…"}` on the program. The gap report then
carries the verdict. After a later deploy it says that the review predates that deploy, until the
program is reviewed again.

## Which IDL generates a client

A program can be described in three places, called channels: `anchor` (the account the Anchor CLI
wrote before 1.0), `metadata` (the program-metadata PDA, the only one Anchor 1.0 writes) and `vcs`
(the copy the team keeps with its source). The one that generates the client is the **deployed**
channel. A client generated from a local `idlFile`, as Stake Pool's is, has none, and a program
described by another program's document (`additionalPrograms`) has no record of its own.

- A program that declares nothing is generated from the on-chain account that holds an IDL. When
  both do, the higher declared program version wins, and a tie goes to `metadata`.
- `"deployed"` names the channel and outranks that rule. Declare it when the two on-chain channels
  disagree on *accounts*, after reading both against the Rust: no automatic rule compares account
  lists. Orca's anchor account declares a trailing `whirlpool_program` that its Rust never had, at
  the same version as its metadata PDA, and the client generated from it passed that account as the
  first remaining account for four months.
- **A team can write its on-chain IDL before the deploy it describes.** When an on-chain channel
  moved and `lastDeploySlot` did not, check that the program already has what the document adds
  before shipping it. Kamino Vaults and Jupiter Swap have both published ahead.
- Moving off the on-chain IDL needs evidence about the deployed program
  ([PROGRAM_VERIFICATION.md](PROGRAM_VERIFICATION.md), "Choosing an `idlURL` override"). The
  overrides in force and their evidence are in
  [the bundle's record](../idl-clients-bundle/config/pitest/README.md).

## The channel record (`sources.json`)

Beside each generated client, in its `gen/`:

| File | What it holds |
| --- | --- |
| `idl.json` | the document the client was generated from, as published |
| `sources.json` | which channel that was, what every channel answered with, and any configured deviation |
| `anchor.json`, `metadata.json`, `vcs.json`, `vcsHead.json` | a channel whose document **disagrees** with `idl.json` |
| `*.original.json` | the bytes a channel published, where no other file holds them |

A channel that agrees with `idl.json` writes no file, and neither does one that answered with
something other than an IDL. Read its entry in `sources.json`, not the directory listing.

- **`matchesDeployed: true` says only that we copied what upstream published.** It cannot tell that
  from upstream having stopped publishing.
- **`lastDeploySlot` is the field to check against chain:** the slot the program's executable was
  last written at, by a deploy transaction or by the runtime at a feature activation. An unchanged
  slot is evidence that a client is still current, where an IDL-to-IDL diff is not. A program
  without an upgrade authority is not exempt, because the runtime can still replace it
  (PROGRAM_VERIFICATION.md, the Stake example). `programDataState` reads the loader and never the
  authority.
- **`hash` says that a channel moved, never in which direction.** It is taken over the normalized
  document, so a re-publication moves it and a re-formatting does not.
- **A `vcs.json` means the repository copy differs, not that it is ahead.** Several are behind
  chain. Read the two documents to learn which.
- **`vcsHead` appears for a `vcs` source pinned to a `commit` with `"head": true`.** The pin
  generates and can never move by itself; the branch behind it is read as a channel of its own so
  that upstream movement is still reported. It compares with `idl.json` like every other channel,
  so where the pin generated the client a `vcsHead.json` means the pin is due a review. Where the
  client comes from chain instead, compare the `vcs` and `vcsHead` hashes in `sources.json`. It is
  never the deployed channel.
- **A client can deviate from its `idl.json` by configuration:** `fieldTypes` replaces a struct
  field's type (it cannot add or remove a field), `noSizeFilter` withholds a size filter and
  `ignorePdas` a PDA helper. `idl.json` stays as published, and `sources.json` and the gap report
  both say so.

## The staged (`next`) client

`"generateNext": true` generates a second client from a program's `vcs.json`, in a sibling
`….next.gen` package, so that a repository genuinely ahead of its deploy is reachable from Java.
It is never exported and never published, and it is removed when the repository copy stops
diverging.

It is opted into per program, because divergence alone does not mean ahead. Before turning it on:

- Pin the `vcs` source to the package version or commit that was reviewed. A mutable `@latest` can
  change with no diff here.
- Divergence is measured with documentation included. A repository copy that carries none, as
  Kamino's SDK does, keeps a staged client alive for good, ahead or behind.
- A staged client detects nothing. What leads a Kamino Lend release is the staging program's own
  record (`kamino.staging.lend`) and the unpinned `vcs` channel.

## Generated is not the same as published

A client that duplicates a mainnet client, such as `kamino.staging.lend` or
`phoenix.dev.perpetuals`, is generated for its channel record and left out of the library. That
takes two entries: `"exportPackages": false` on the program, so that `module-info` does not export
it, and its package under `unpublished` in the bundle's `build.gradle.kts`, so that the jars leave
it out. An unexported package is still reachable on the class path, and an exported package missing
from the jar fails every module-path consumer. `ModuleJarAuditTests`, inside `check`, holds the two
equal.

## Adding a Shank program

A program whose IDL declares `"origin": "shank"` dispatches on a one-byte ordinal, not on Anchor's
eight-byte hash, and the generator invents no discriminator for its accounts. So compare the
accounts with live bytes before trusting the layout.

When the bytes start with a tag the IDL does not model, declare it in `accountDiscriminators` on the
program, as Solana Attestation Service does, and pin the result against live account bytes, as
`AttestationAccountTests` does. Without that entry the fields are read from offset 0, which is
silently wrong by the width of the tag. An account with no tag, or whose IDL models it as a field,
needs no entry.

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
