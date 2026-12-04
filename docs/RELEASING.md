# Maven Central releases

GitHub Packages receives every release tag through `publish-gh.yml`. Maven
Central receives selected versions through the manual **Upload Maven Central
Release** workflow, `publish-central.yml`. Both use the same release version;
there is no separate version sequence for Central.

Choose `fix` when a correction needs to reach consumers of the library now.
Otherwise, batch useful changes into at most one `monthly` feature release per
calendar month, skipping months with nothing worth publishing. These are
maintainer decisions: the reason labels the workflow run, and CI does not infer
urgency from commit messages or enforce a monthly quota. All automated version
bumps here are patch bumps, including features and breaking changes.

The 44-release monthly exemption is shared across Sava packages. Check the
remaining organization-wide allowance before releasing; this repository does
not track it. One workflow uploads both `idl-clients-spl` and
`idl-clients-bundle` together because bundle depends on the same SPL version.
One upload should not be assumed to count as one release against that allowance.

## What an upload contains

Central also limits the files and bytes an organization publishes each month,
counting signatures and checksums as files, so an upload carries only what a
consumer needs. Each module sends its jar, sources jar, javadoc jar, POM and
Gradle module metadata, each with an `.asc` signature and the two checksums
Central requires, `.md5` and `.sha1`: `publish-central.yml` passes
`-PmavenCentralExcludeChecksums=sha256,sha512`, and sava-build drops the
signature checksums itself. sava-build's default is the policy; the flag pins it
here across plugin bumps. GitHub Packages, which every tag reaches, gets each of
those files with its `.asc`, `.sha1` and `.sha256`, uploaded by the plugin itself
since sava-build 21.6.0, and nothing else; the registry regenerates
`maven-metadata.xml` and serves any other checksum on request.

Inside the jars, the module build scripts leave out the IDL JSON committed beside
`gen/` (from the sources jar; the binary jar never carried it), any staged `next`
client, the clients of non-mainnet deployments (`kamino.staging.lend`,
`phoenix.dev.perpetuals`; see "Generated is not the same as published" in
`AGENTS.md`), and the javadoc of generated packages. Local `Integ` drivers live in
the git-ignored `src/scratch/java` tree of a separate `scratch` JvmTestSuite, with
its test task disabled and the dependency audit (`-PdependencyAudit`, the only build
that analyses dependencies) ignoring that source set. They are
outside the published `main` sources and the PIT and Jazzer classpaths, so they
need no class, jar, sources-jar or javadoc exclusions.
Generated sources carry the IDL's own documentation as `///` comments,
some 22,700 lines in the bundle against 1,100 hand-written, and that documentation
ships in the sources jar, where IDEs read it; rendered as HTML it made the bundle's
javadoc jar 35 MB. The javadoc jar documents the hand-written layer and the
`core.gen` commons every consumer implements against, and says so on every page.
`ModuleJarAuditTests`, run by the bundle's `moduleJarAudit` task inside `check`,
holds `module-info` exports equal to what each jar carries, so a jar exclusion and
an export cannot drift apart. The exclusions belong to the tagged source, so they
apply only to tags cut after them, while the checksum flag belongs to the workflow
on `main` and applies to any tag.

Measure a packaging change before relying on it:

```shell
./gradlew -Pversion=25.99.0 -PmavenCentralExcludeChecksums=sha256,sha512 :aggregation:zipCentralPortalDeployment
```

The Usage Center defines release size as the total size of the published files, so
sum the entries of `gradle/aggregation/build/central-portal/deployment.zip` rather
than reading the zip's size, and add one `.asc` per artifact to its file count: the
local bundle is unsigned. Measured 2026-09-22 on a clean checkout, a release went
from 52.0 MB and 50 files to 13.6 MB and 40 files: 36.0 MB of the difference is
javadoc and 1.7 MB the two non-mainnet clients.

Trims considered and declined, with what each would have saved of the 13.6 MB
(compressed bytes, measured the same day), so the next packaging decision can be
ranked against these rather than re-derived:

| declined | saves | why |
|---|---|---|
| an enum per program error instead of one record per error code | ~2.1 MB | a generator change and a second breaking API |
| stripping debug attributes (`-g:source,lines`) | ~0.8 MB | stack traces and debuggers lose parameter and local names; no API cost, and ranked below the removals above on purpose |
| `-noindex`, `-notree`, `-nohelp` | ~340 KB | search and the index go |
| classpath-mode javadoc (no module pages) | ~250 KB | every page URL changes and the module summary goes |
| ZIP directory entries | ~120 KB | classpath scanners rely on them |
| deflate level 9 | ~48 KB | a re-zip step for 0.3% |
| javadoc `legal/` notices | ~22 KB | they cover the jQuery and JDK scripts that do ship |
| Gradle module metadata (`.module`) | ~10 KB, 8 files | variant-aware resolution for Gradle consumers |
| merging spl into bundle | ~90 KB, 20 files | spl-only consumers would take the whole bundle |

Release count is the one metric this repository does not move. Central's 90th
percentile is 7 releases a month per organization, and the roughly 13 sava
deployments of July 2026 (repo1.maven.org listings: sava-core 25.5.0 through
25.8.2, and six json-iterator releases) came from tags in those repositories,
which publish on every tag through sava-build's `publish.yml`; idl-clients reaches
Central only by dispatch.

## Run a release

1. Select an existing, published GitHub release tag and review its changes since
   the last Central release. Its release pull request waited for the release
   checklist in `AGENTS.md`; if that was missed, complete its steps in a
   detached worktree of the tag before the upload, and if the regeneration
   leaves that worktree unclean (its step 2), stop:
   the tag's sources are then not shown to be the certified generator's output,
   whether the generator or the chain moved since, so the upload waits for a
   later release cut after that regeneration is committed. Confirm that
   the dependencies in its published
   POMs are also available on Central. A build resolving dependencies from
   GitHub Packages does not establish that Central consumers can resolve them.
   No CI job runs the module-directive scope check since sava-build 21.8.8
   stopped shipping the dependency-analysis plugin. Run it by hand before a
   release PR is merged, and here, on a checkout of the tag, if that was missed:

   ```shell
   ./gradlew -PdependencyAudit checkModuleDirectivesScope
   ```

   It fails on a `requires` that should be `requires transitive` or on a library
   a module requires and never uses; an unused JDK module is outside its reach.
   The property puts the plugin on the settings classpath for that invocation
   alone, so the release build itself never loads it. GitHub
   Packages already has the tag by this step, so a failure found here is fixed
   in a later release.
2. In **Actions → Upload Maven Central Release → Run workflow**, use `main`
   for the workflow branch, enter the release tag, and select `fix` or `monthly`.
   The workflow checks out the tag, verifies its release manifest, runs `check`,
   and signs and uploads the two modules to Central. It does not upload to
   GitHub Packages again.
3. Review the validated deployment in the
   [Central Portal](https://central.sonatype.com/publishing/deployments) and
   publish it. The Gradle task uses `USER_MANAGED`: a successful workflow means
   an uploaded, validated deployment, not a publicly available release.

To upload GitHub's latest published release, run the helper with the required
release reason:

```shell
./publish-central.sh fix
# Or, for the monthly feature release:
./publish-central.sh monthly
```

It requires an authenticated GitHub CLI (`gh auth login`), looks up the latest
release remotely, prints the selected tag, and dispatches the workflow on `main`.
It always targets `sava-software/idl-clients`, regardless of the current directory.

To select a specific release instead:

```shell
gh workflow run publish-central.yml --ref main -f tag=25.19.6 -f reason=monthly
```

The workflow must first exist on the default branch to be manually dispatched.
The tag input selects the source and artifact version independently of the
workflow branch. Only numeric release tags with a matching release manifest
are accepted; drafts and prereleases are rejected.

Do not rerun an upload after success just to publish the staged deployment:
use the portal. After a failed or interrupted upload, check the portal before
retrying because it may have accepted the deployment. A version already
published to Central cannot be overwritten.

## CI configuration

Reuse the publishing secrets already used by Sava:

- `READ_SAVA_PACKAGES` for build dependencies.
- `GPG_PUBLISH_SECRET` and `GPG_PUBLISH_PHRASE` for artifact signatures.
- `MAVEN_CENTRAL_TOKEN` and `MAVEN_CENTRAL_SECRET` for the Central Portal.

The JDK setup uses the existing `JDK_SRC` and `GRADLE_JAVA_VERSION` repository
variables. The release tag's first component selects the library's Java version,
as it does in the GitHub Packages workflow. The Central workflow has a separate
concurrency group and never cancels an upload already running.
