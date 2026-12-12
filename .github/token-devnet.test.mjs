import assert from 'node:assert/strict';
import { spawnSync } from 'node:child_process';
import { existsSync, mkdirSync, mkdtempSync, readFileSync, rmSync, writeFileSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { join, resolve } from 'node:path';
import test from 'node:test';

const read = path => JSON.parse(readFileSync(path, 'utf8'));
const config = read('main_net_programs.json');
const token = config.programs.find(row => row.package === 'spl.token');
const mainnet = {
  program: token.program,
  deployed: 'metadata',
  channels: { metadata: { origin: 'publisher', matchesDeployed: true, hash: 'b'.repeat(64) } }
};

function run(t, record, status = 0, freshMainnet = true) {
  const dir = mkdtempSync(join(tmpdir(), 'preview-test-'));
  t.after(() => rmSync(dir, { recursive: true, force: true }));
  const generator = join(dir, 'genSrc.sh');
  const output = join(dir, 'output');
  writeFileSync(join(dir, 'main_net_programs.json'), JSON.stringify(config));
  if (freshMainnet) {
    const gen = join(dir, 'idl-clients-spl/src/main/java/software/sava/idl/clients/spl/token/gen');
    mkdirSync(gen, { recursive: true });
    writeFileSync(join(gen, 'sources.json'), JSON.stringify(mainnet));
  }
  writeFileSync(generator, `#!/usr/bin/env bash
set -eu
dir=$(dirname "$0")
root="\${2#--workDirectory=}/idl-clients-spl/src/main/java/software/sava/idl/clients/spl"
if [[ "$4" == --rpc=https://api.mainnet-beta.solana.com ]]; then
  mkdir -p "$root/token/gen"
  cp "$dir/mainnet" "$root/token/gen/sources.json"
  echo "\${2#--workDirectory=}" > "$dir/retry"
  exit 0
fi
printf '%s\\n' "$@" > "$dir/args"
cp "\${1#--config=}" "$dir/config"
dest="$root/devnet/token/gen"
mkdir -p "$dest"
cp "$dir/record" "$dest/sources.json"
exit "$STATUS"
`, { mode: 0o755 });
  writeFileSync(join(dir, 'record'), JSON.stringify(record));
  writeFileSync(join(dir, 'mainnet'), JSON.stringify(mainnet));
  const result = spawnSync(process.execPath, [resolve('.github/token-devnet.mjs'), generator], {
    cwd: dir, encoding: 'utf8',
    env: { ...process.env, STATUS: String(status), MAINNET_GENERATED: String(freshMainnet),
      GITHUB_OUTPUT: output, GITHUB_STEP_SUMMARY: join(dir, 'summary') }
  });
  const retry = join(dir, 'retry');
  assert.equal(existsSync(retry), !freshMainnet, result.stderr);
  if (!freshMainnet) assert.equal(existsSync(readFileSync(retry, 'utf8').trim()), false);
  const args = readFileSync(join(dir, 'args'), 'utf8').trim().split('\n');
  const work = args[1].slice('--workDirectory='.length);
  assert.deepEqual(args, [`--config=${work}/programs.json`, `--workDirectory=${work}`,
    '--report=idl-change-report.txt', '--rpc=https://api.devnet.solana.com', '--webhook=']);
  assert.equal(existsSync(work), false);
  return { ...result, output: existsSync(output) ? readFileSync(output, 'utf8') : '', config: read(join(dir, 'config')) };
}

test('a matching preview follows the same publisher without a second digest', t => {
  const { status, stderr, output, config } = run(t, mainnet);
  assert.equal(status, 0, stderr);
  assert.equal(output, '');
  assert.equal(config.exportPackages, false);
  const { vcs, ...source } = token;
  assert.deepEqual(config.programs, [{
    ...source, package: 'spl.devnet.token',
    additionalPrograms: [{ ...token.additionalPrograms[0], package: 'spl.devnet.associated_token' }]
  }]);
});

test('a changed document at the same account gives an advisory', t => {
  const changed = structuredClone(mainnet);
  changed.channels.metadata.hash = 'a'.repeat(64);
  for (const fresh of [true, false]) {
    const { status, stderr, output } = run(t, changed, 0, fresh);
    assert.equal(status, 0, stderr);
    assert.match(output, /^warning=.*devnet \(aaaaaaaaaaaa\).*mainnet \(bbbbbbbbbbbb\)/);
  }
});

test('a missing child or a different publisher cannot report agreement', t => {
  const other = structuredClone(mainnet);
  other.channels.metadata.origin = 'other';
  for (const result of [run(t, mainnet, 9), run(t, other)]) {
    assert.notEqual(result.status, 0);
    assert.equal(result.output, '');
    assert.doesNotMatch(result.stdout, /matches/);
  }
});
