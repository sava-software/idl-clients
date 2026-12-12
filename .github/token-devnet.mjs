import { execFileSync } from 'node:child_process';
import { appendFileSync, mkdtempSync, readFileSync, rmSync, writeFileSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { join, resolve } from 'node:path';

const read = path => JSON.parse(readFileSync(path, 'utf8'));
const { programs, ...config } = read('main_net_programs.json');
const [token, duplicate] = programs.filter(row => row.package === 'spl.token');
if (duplicate || token?.deployed !== 'metadata' || !token.metadataAuthority
    || token.additionalPrograms?.length !== 1 || token.additionalPrograms[0].package !== 'spl.associated_token') {
  throw new Error('Expected one Token publisher with its Associated Token client');
}

function metadata(directory, row) {
  const pkg = [config.basePackage, row.package, config.genPackageName].join('.').replaceAll('.', '/');
  const record = read(join(directory, row.source, 'src/main/java', pkg, 'sources.json'));
  const channel = record.channels.metadata;
  if (record.program !== token.program || record.deployed !== 'metadata' || !channel?.matchesDeployed
      || !channel.origin || !/^[a-f0-9]{64}$/.test(channel.hash)) {
    throw new Error(`Missing deployed Token metadata for ${row.package}`);
  }
  return channel;
}

// Release certification regenerates one config and rejects any untouched client in the checkout.
function generate(row, rpc) {
  const work = mkdtempSync(join(tmpdir(), 'token-preview-'));
  try {
    const path = join(work, 'programs.json');
    writeFileSync(path, JSON.stringify({ ...config, exportPackages: false, programs: [{ ...row, vcs: undefined }] }));
    execFileSync(resolve(process.argv[2] ?? '../idl-src-gen/genSrc.sh'), [
      `--config=${path}`, `--workDirectory=${work}`, '--report=idl-change-report.txt',
      `--rpc=${rpc}`, '--webhook='
    ], { stdio: 'inherit' });
    return metadata(work, row);
  } finally {
    rmSync(work, { recursive: true, force: true });
  }
}

// A failed fleet run can leave yesterday's record, even when only an unrelated program failed.
const mainnet = process.env.MAINNET_GENERATED === 'true'
  ? metadata('.', token)
  : generate(token, 'https://api.mainnet-beta.solana.com');
const devnet = generate({
  ...token,
  package: 'spl.devnet.token',
  additionalPrograms: [{ ...token.additionalPrograms[0], package: 'spl.devnet.associated_token' }]
}, 'https://api.devnet.solana.com');
if (devnet.origin !== mainnet.origin) throw new Error('Token metadata accounts differ between clusters');

// One document covers both programs, even when only Associated Token changes.
const different = devnet.hash !== mainnet.hash;
const message = different
  ? `The shared Token and Associated Token IDL differs between devnet (${devnet.hash.slice(0, 12)}) and mainnet (${mainnet.hash.slice(0, 12)}).`
  : 'The shared Token and Associated Token IDL matches on devnet and mainnet.';
console.log(different ? `::warning::${message}` : message);
if (process.env.GITHUB_STEP_SUMMARY) appendFileSync(process.env.GITHUB_STEP_SUMMARY, message + '\n');
if (different && process.env.GITHUB_OUTPUT) appendFileSync(process.env.GITHUB_OUTPUT, `warning=${message}\n`);
