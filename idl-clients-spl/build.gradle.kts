plugins {
  id("software.sava.build.feature.hardening")
}

testModuleInfo {
  // the RPC-fetcher wiring tests stand up an in-JVM JSON-RPC capture server
  requires("jdk.httpserver")
  requires("org.junit.jupiter.api")
  runtimeOnly("org.junit.jupiter.engine")
  requires("systems.comodal.json_iterator")
}

// Git-ignored scratch programs live in src/scratch/java, outside every mutation suite, fuzz
// target and certification; idl-clients-bundle/build.gradle.kts carries the reasoning.
testing {
  suites {
    register<JvmTestSuite>("scratch") {
      // main() programs, not tests: nothing to discover, and an empty run fails
      targets.configureEach { testTask.configure { enabled = false } }
    }
  }
}

// Dependency analysis runs only under -PdependencyAudit (settings.gradle.kts), so the plugin's
// typed block would not compile in an ordinary build.
pluginManager.withPlugin("com.autonomousapps.dependency-analysis") {
  extensions.getByName("dependencyAnalysis").withGroovyBuilder {
    "issues" {
      // the scratch suite is git-ignored local code: analysing it would make the audit compile it
      "ignoreSourceSet"("scratch")
    }
  }
}

// Published contents. Keep in sync with idl-clients-bundle/build.gradle.kts, which carries
// the reasoning and the moduleJarAudit task that checks both modules' jars.
val unpublished = listOf(
  "**/next/gen/**",
  "software/sava/idl/clients/spl/devnet/**",
)
tasks.jar {
  exclude(unpublished)
  includeEmptyDirs = false
}
tasks.named<Jar>("sourcesJar") {
  exclude(unpublished + listOf("**/*.json"))
  includeEmptyDirs = false
}
tasks.javadoc {
  // The core.gen commons (Factory, SerDe, RustEnum, ProgramError) are the API every
  // consumer implements against, so they stay documented; every other gen package goes.
  exclude { element ->
    val path = element.relativePath.pathString
    path.contains("/gen/") && !path.startsWith("software/sava/idl/clients/core/gen/")
  }
  // Already on the javadoc classpath, and so tracked as an input. Relative to the project
  // directory the javadoc tool runs in, so the option does not tie the cache key to a checkout.
  val moduleClasses = tasks.compileJava.get().destinationDirectory.get().asFile
  val docletOptions = options as StandardJavadocDocletOptions
  docletOptions.addStringOption(
    "-patch-module", "software.sava.idl.clients.spl=${moduleClasses.relativeTo(projectDir).invariantSeparatorsPath}"
  )
  docletOptions.bottom = "Generated program packages (&hellip;gen) are documented in the sources jar, " +
      "which carries the IDL's own documentation; only the hand-written layer and core.gen are documented here."
  doLast {
    val docs = (this as Javadoc).destinationDir!!
    val elementList = docs.resolve("element-list")
    var module = ""
    val documented = elementList.readLines().filter { line ->
      if (line.startsWith("module:")) {
        module = line.removePrefix("module:")
        true
      } else {
        docs.resolve(module).resolve(line.replace('.', '/')).listFiles()?.any {
          it.name.endsWith(".html") && it.name != "package-summary.html" && it.name != "package-tree.html"
        } == true
      }
    }
    elementList.writeText(documented.joinToString("\n", postfix = "\n"))
  }
}

hardening {
  mutation.register("spl") {
    // catch-all by exclusion, so a new hand-written class is mutated by default
    // instead of silently skipped — the whole module is account encode/decode
    // and instruction building, which is exactly the money-critical shape.
    // NAKED_RECEIVER makes dropped fluent calls (receiver-returning
    // expressions) expressible; BIG_INTEGER reaches the full-width and u128
    // arithmetic in core.math.SafeMath, which is BigInteger method calls that
    // MathMutator (primitive bytecode ops) cannot see — trial numbers in
    // config/pitest/README.md.
    mutators = "STRONGER,EXPERIMENTAL_BIG_INTEGER,EXPERIMENTAL_NAKED_RECEIVER"
    declineMutator(
      "EXPERIMENTAL_BIG_DECIMAL",
      "trialed 2026-07-25: generated 0 against 4 call sites. It rewrites only the " +
          "BigDecimal calls that take one BigDecimal or nothing and return one (add, subtract, " +
          "multiply, divide, remainder, max, min; negate, plus, abs), and every BigDecimal " +
          "operation here is a " +
          "divide(BigDecimal, MathContext) / divide(BigDecimal, int, RoundingMode) " +
          "overload in StakePoolState.calculateSolPrice and Fee.toRatio, which it does " +
          "not rewrite. Those four sites are covered instead by NAKED_RECEIVER, whose " +
          "dropped-divide and dropped-stripTrailingZeros mutants there are killed, and by " +
          "StakePoolStateTests' exact-value assertions.",
    )
    targetClasses = listOf("software.sava.idl.clients.spl.*", "software.sava.idl.clients.core.*")
    excludedClasses = listOf(
      // generated per-program code: correctness belongs to idl-src-gen, and
      // mutating the boilerplate would bury the hand-written signal
      "software.sava.idl.clients.*.gen.*",
      // test and fuzz sources share the recompiled root
      "software.sava.idl.clients.spl.*Test*",
      "software.sava.idl.clients.spl.*Fuzz*",
      "software.sava.idl.clients.core.*Test*"
    )
    // The 59 this glob swallows are generated bindings across 15 gen packages plus
    // the shared generated commons in core.gen. The other globs swallow nothing:
    // the test/fuzz roots are subtracted as test sources.
    declineExclusionAudit(
      "software.sava.idl.clients.*.gen.*",
      "idl-src-gen output: per-program instruction builders, account and type " +
          "(de)serialization, PDA helpers and error enums generated from each program's IDL, " +
          "with the idl.json they were generated from committed beside them in gen/. Every one " +
          "carries '@generated by sava-software idl-src-gen — DO NOT EDIT' and is never " +
          "hand-edited here (AGENTS.md: fixes belong in the generator, then regenerate), so a " +
          "ratchet on them would pin code this repo cannot change. This suite's 59 also include " +
          "the shared generated commons in software.sava.idl.clients.core.gen — SerDe, " +
          "SerDeUtil, RustEnum, Factory, ProgramError — which every program's generated code " +
          "compiles against: same generator, same ownership. Correctness is carried instead by " +
          "the generator's own tests; by tools/GroundTruth.java, which reads Anchor and Shank " +
          "account declarations and so covers no codama program here — Stake reports " +
          "'compared 0' in both modes, and its account order is pinned only by SPLClientTests, " +
          "transcribed from the same idl.json (docs/PROGRAM_VERIFICATION.md); and by execution " +
          "rather than mutation — seven test " +
          "sources (SPLClientTests, StakeProgramTests, StakeReferenceEncodingTests, " +
          "TokenProgramTests, AddressLookupTableTests, SystemProgramTest, Token2022ProgramTests) " +
          "build and decode through the generated instruction builders and account types. " +
          "StakeReferenceEncodingTests carries the most weight of the seven: it compares every " +
          "Stake instruction's data against solana-program/stake's own generated JS client, so " +
          "that program's generated encoder is pinned to an implementation neither this " +
          "repository nor its generator produced. The hand-written " +
          "layer stays mutated: core.math.SafeMath and the stake, stake-pool, nonce and " +
          "precompile parsers are this suite's targets (every accepted row today is in " +
          "SafeMath), and four of the six fuzz harnesses target them. The " +
          "other two point straight at gen: Token2022IxDataFuzz drives all 99 generated " +
          "Token-2022 instruction-data readers over arbitrary bytes and asserts the write/read " +
          "round trip, and Token2022AccountFuzz drives the generated Mint and Token account " +
          "readers the same way and checks every decode against sava-core's hand-written " +
          "reader, so the readers a wallet or indexer runs against attacker-written bytes are " +
          "checked by execution over hostile inputs rather than left to the exclusion alone.",
    )
    targetTests = "software.sava.idl.clients.*Test*"
  }
  fuzz.register("validatorList") {
    targetClass = "software.sava.idl.clients.spl.stakepool.ValidatorListFuzz"
    // header (9) plus a few dozen 73-byte validator entries reaches every parse
    // path; larger inputs only slow executions down. Seeded with the head of a
    // real mainnet list — every prefix is valid, so the corpus is here to hold
    // findings, not to bootstrap coverage
    maxLen = 4096
    seedCorpus = layout.projectDirectory.dir("src/test/resources/fuzz/validatorList")
  }
  fuzz.register("stakePoolState") {
    targetClass = "software.sava.idl.clients.spl.stakepool.StakePoolStateFuzz"
    // the packed account is ~600 bytes; a little headroom lets the mutator probe the
    // option-byte branches past a seed. Seeded with a real mainnet account
    maxLen = 1024
    seedCorpus = layout.projectDirectory.dir("src/test/resources/fuzz/stakePoolState")
  }
  fuzz.register("precompileOffsets") {
    targetClass = "software.sava.idl.clients.spl.precompiles.PrecompileOffsetsFuzz"
    // a u8 count (max 255) with 11/14-byte records: 2 + 255*14 ~= 3.5KB covers every
    // record; the whole space is reachable from scratch, so the corpus is a place
    // for findings to land rather than a bootstrap
    maxLen = 4096
    seedCorpus = layout.projectDirectory.dir("src/test/resources/fuzz/precompileOffsets")
  }
  fuzz.register("token2022IxData") {
    targetClass = "software.sava.idl.clients.spl.token_2022.Token2022IxDataFuzz"
    // one selector byte plus an instruction payload. The largest fixed record is
    // ConfidentialTransferWithFee at 171 bytes — a decryptable balance and two 64-byte
    // auditor ciphertexts — so 512 leaves room for it, for the variable-length token
    // metadata strings, and for over-long inputs the readers must not read past.
    // Seeded with real devnet payloads: each of the 99 readers is behind its own
    // selector byte, and a valid one is worth more than a mutated one
    maxLen = 512
    seedCorpus = layout.projectDirectory.dir("src/test/resources/fuzz/token2022IxData")
  }
  fuzz.register("token2022Account") {
    targetClass = "software.sava.idl.clients.spl.token_2022.Token2022AccountFuzz"
    // one selector byte plus whole account data. The largest account in the mainnet corpus
    // is PYUSD at 866 bytes — eight extensions, including an embedded token metadata with a
    // URI — so 1024 covers its 867-byte seed and leaves the mutator room to append TLV
    // records past the longest real account and to overrun the ones it finds there.
    maxLen = 1024
    seedCorpus = layout.projectDirectory.dir("src/test/resources/fuzz/token2022Account")
  }
  fuzz.register("executionMessage") {
    targetClass = "software.sava.idl.clients.spl.programmatic_signer.ExecutionMessageFuzz"
    // the messages devnet executed run from 177 to 523 bytes, all of them seeds: a mutator does
    // not reach a message that names the program in its first instruction by itself
    maxLen = 1024
    seedCorpus = layout.projectDirectory.dir("src/test/resources/fuzz/executionMessage")
  }
  fuzz.register("stakeAccount") {
    targetClass = "software.sava.idl.clients.spl.stake.StakeAccountFuzz"
    // the account is a fixed 200-byte layout; headroom lets the mutator probe
    // over-long inputs. Seeded with a real mainnet stake account so the Stake
    // state's populated tail is reachable
    maxLen = 256
    seedCorpus = layout.projectDirectory.dir("src/test/resources/fuzz/stakeAccount")
  }
}
