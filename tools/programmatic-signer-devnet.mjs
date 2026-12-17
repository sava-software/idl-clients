// Captures what the Ed25519 Programmatic Signer executed on devnet, as test fixtures.
//
// The program publishes no vectors for the bytes an authority signs, and nothing a client computes
// can vouch for itself; the chain can. The deployed program verified each authority signature of
// an `Execute` that landed over a message it rebuilt from the instruction's data and accounts.
// This script rebuilds that message the same way and requires every authority signature to verify
// over it, with Node's Ed25519 and no code of this repository. Each recorded next nonce is checked
// against the chain. Only top-level instructions of transactions that succeeded are read.
//
//   node tools/programmatic-signer-devnet.mjs [--out <directory>] [--seeds <directory>] [--rpc <url>] [--check]
//
// Every request is a read. `--check` fetches the program's transactions up to the capture's last
// slot again, fails unless they and the committed nonce accounts reproduce every committed
// transaction record byte for byte, and writes nothing.
// `--seeds` also writes each `Execute`'s message, named by transaction and instruction, as the
// reader's fuzz seed corpus.
//
// It refuses any build but the one named below, so that two builds never share a capture. When the
// program is redeployed, read the new build against its source first, then move DEPLOY_SLOT and
// PAYLOAD_SHA256 and capture into a fresh directory.
//
// Layouts are solana-program/programmatic-signer's at aabffedc: `Instruction::Execute` in
// core/src/instruction.rs, the nonce derivation in core/src/state.rs, and solana-message 5.1.0's
// v1 `Message::serialize`.

import { createHash, createPublicKey, verify } from 'node:crypto';
import { mkdirSync, readFileSync, writeFileSync } from 'node:fs';
import { join } from 'node:path';

const PROGRAM = 'Ed255nx6SsXdu34c2k3tJV8qcitpg2CHbW1bmPNLpsDm';
const DEPLOY_SLOT = 531637368n;
const PAYLOAD_SHA256 = 'e563f1f77592cb2ca4db4ceb7e96ac9a677d65efc6f7c3204c73ae2cf3da0ebb';
const DEVNET_GENESIS = 'EtWTRABZaYq6iMfeYKouRu166VU2xqa1wcaWoxPkrZBG';
const NONCE_EXECUTE_TAG = Buffer.from('spl-programmatic-signer::nonce::execute::v1');
const KINDS = ['initializeNonce', 'withdrawNonce', 'closeNonce', 'execute', 'consumeNonce'];

const args = process.argv.slice(2);
const option = (name, fallback) => {
  const at = args.indexOf(name);
  return at < 0 ? fallback : args[at + 1];
};
const rpcUrl = option('--rpc', 'https://api.devnet.solana.com');
const outDirectory = option('--out', 'idl-clients-spl/src/test/resources/programmatic_signer/devnet');
const seedsDirectory = option('--seeds', undefined);
const check = args.includes('--check');

const fail = (message) => {
  console.error(message);
  process.exit(1);
};

const ALPHABET = '123456789ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz';

function base58Decode(text) {
  let value = 0n;
  for (const char of text) {
    const digit = ALPHABET.indexOf(char);
    if (digit < 0) fail(`not base58: ${text}`);
    value = value * 58n + BigInt(digit);
  }
  const bytes = [];
  for (; value > 0n; value >>= 8n) bytes.unshift(Number(value & 0xffn));
  for (const char of text) {
    if (char !== '1') break;
    bytes.unshift(0);
  }
  return Buffer.from(bytes);
}

function base58Encode(bytes) {
  let value = 0n;
  for (const byte of bytes) value = (value << 8n) | BigInt(byte);
  let text = '';
  for (; value > 0n; value /= 58n) text = ALPHABET[Number(value % 58n)] + text;
  for (const byte of bytes) {
    if (byte !== 0) break;
    text = '1' + text;
  }
  return text;
}

const sha256 = (...parts) => {
  const hash = createHash('sha256');
  for (const part of parts) hash.update(part);
  return hash.digest();
};

const sleep = (millis) => new Promise((resolve) => setTimeout(resolve, millis));

// One request at a time: the public endpoints answer a burst or a batch with 429.
async function rpc(method, params) {
  for (let attempt = 1; ; ++attempt) {
    await sleep(250);
    const response = await fetch(rpcUrl, {
      method: 'POST',
      headers: { 'content-type': 'application/json' },
      body: JSON.stringify({ jsonrpc: '2.0', id: 1, method, params }),
    });
    if (response.status === 429 && attempt < 8) {
      await sleep(1000 * attempt);
      continue;
    }
    if (!response.ok) fail(`${method}: HTTP ${response.status}`);
    const body = await response.json();
    if (body.error) fail(`${method}: ${JSON.stringify(body.error)}`);
    return body.result;
  }
}

async function requireTheNamedBuild() {
  const genesis = await rpc('getGenesisHash', []);
  if (genesis !== DEVNET_GENESIS) fail(`not devnet: genesis hash ${genesis}`);
  const program = await rpc('getAccountInfo', [PROGRAM, { encoding: 'base64', commitment: 'finalized' }]);
  if (!program.value?.executable) fail(`${PROGRAM} is not an executable account on this cluster`);
  const programData = base58Encode(Buffer.from(program.value.data[0], 'base64').subarray(4, 36));
  const image = await rpc('getAccountInfo', [programData, { encoding: 'base64', commitment: 'finalized' }]);
  const data = Buffer.from(image.value.data[0], 'base64');
  const deploySlot = data.readBigUInt64LE(4);
  const payloadSha256 = sha256(data.subarray(45)).toString('hex');
  if (deploySlot !== DEPLOY_SLOT || payloadSha256 !== PAYLOAD_SHA256) {
    fail(`the program was deployed at slot ${deploySlot} with payload ${payloadSha256}; this script captures the `
      + `build of slot ${DEPLOY_SLOT} (${PAYLOAD_SHA256}) only`);
  }
  return { programData, slot: image.context.slot };
}

function reader(bytes) {
  let at = 0;
  const take = (length) => {
    if (at + length > bytes.length) fail('instruction data ends early');
    at += length;
    return bytes.subarray(at - length, at);
  };
  const u8 = () => take(1)[0];
  const shortU16 = () => {
    let value = 0;
    for (let shift = 0; ; shift += 7) {
      const byte = u8();
      value |= (byte & 0x7f) << shift;
      if ((byte & 0x80) === 0) return value;
      if (shift === 14) fail('a ShortU16 of more than three bytes');
    }
  };
  return { take, u8, shortU16, done: () => at === bytes.length };
}

function decodeExecute(data) {
  const read = reader(data);
  if (read.u8() !== 3) fail('not an Execute');
  const signatures = Array.from({ length: read.u8() }, () => ({ index: read.u8(), signature: Buffer.from(read.take(64)) }));
  const relaySigners = Array.from({ length: read.u8() }, () => read.u8());
  const header = [read.u8(), read.u8(), read.u8()];
  const expectedNonce = Buffer.from(read.take(32));
  const instructions = Array.from({ length: read.u8() }, () => ({
    programIdIndex: read.u8(),
    accounts: Buffer.from(read.take(read.shortU16())),
    data: Buffer.from(read.take(read.shortU16())),
  }));
  if (!read.done()) fail('bytes follow the Execute data');
  return { signatures, relaySigners, header, expectedNonce, instructions };
}

function serializeMessage({ header, expectedNonce, instructions }, keys) {
  const parts = [Buffer.from([0x81, ...header, 0, 0, 0, 0]), expectedNonce,
    Buffer.from([instructions.length, keys.length]), ...keys];
  for (const instruction of instructions) {
    const lengths = Buffer.alloc(4);
    lengths[0] = instruction.programIdIndex;
    lengths[1] = instruction.accounts.length;
    lengths.writeUInt16LE(instruction.data.length, 2);
    parts.push(lengths);
  }
  for (const instruction of instructions) parts.push(instruction.accounts, instruction.data);
  return Buffer.concat(parts);
}

const ED25519_SPKI_PREFIX = Buffer.from('302a300506032b6570032100', 'hex');

function verifies(message, key, signature) {
  const publicKey = createPublicKey({ key: Buffer.concat([ED25519_SPKI_PREFIX, key]), format: 'der', type: 'spki' });
  return verify(null, message, publicKey, signature);
}

function accountTable(transaction) {
  const { message } = transaction.transaction;
  const { numRequiredSignatures, numReadonlySignedAccounts, numReadonlyUnsignedAccounts } = message.header;
  const loaded = transaction.meta.loadedAddresses ?? { writable: [], readonly: [] };
  const staticKeys = message.accountKeys;
  const table = staticKeys.map((key, index) => ({
    key,
    signer: index < numRequiredSignatures,
    writable: index < numRequiredSignatures
      ? index < numRequiredSignatures - numReadonlySignedAccounts
      : index < staticKeys.length - numReadonlyUnsignedAccounts,
  }));
  for (const key of loaded.writable) table.push({ key, signer: false, writable: true });
  for (const key of loaded.readonly) table.push({ key, signer: false, writable: false });
  return table;
}

function executeRecord(base, data, accounts) {
  const decoded = decodeExecute(data);
  const keys = accounts.map((account) => base58Decode(account.key));
  if (keys.some((key) => key.length !== 32)) fail(`${base.signature}: an account key is not 32 bytes`);
  const message = serializeMessage(decoded, keys);
  for (const { index, signature } of decoded.signatures) {
    if (!verifies(message, keys[index], signature)) {
      fail(`${base.signature}: the signature for account ${index} does not verify over the rebuilt message`);
    }
  }
  const consume = decoded.instructions[0];
  return {
    ...base,
    data: data.toString('base64'),
    accounts,
    message: message.toString('base64'),
    header: decoded.header,
    expectedNonce: base58Encode(decoded.expectedNonce),
    nonceAuthority: accounts[consume.accounts[0]].key,
    nonceAccount: accounts[consume.accounts[1]].key,
    authoritySignatures: decoded.signatures.map(({ index, signature }) => ({
      index, key: accounts[index].key, signature: signature.toString('base64'),
    })),
    relaySigners: decoded.relaySigners,
  };
}

async function transactionRecords(signature) {
  const transaction = await rpc('getTransaction', [signature,
    { encoding: 'json', maxSupportedTransactionVersion: 1, commitment: 'finalized' }]);
  if (transaction === null) fail(`${signature}: not found`);
  if (transaction.meta.err !== null) fail(`${signature}: failed, so it shows nothing the program accepts`);
  if (BigInt(transaction.slot) <= DEPLOY_SLOT) fail(`${signature}: in slot ${transaction.slot}, before this build`);
  const table = accountTable(transaction);
  const inner = new Map((transaction.meta.innerInstructions ?? []).map((entry) => [entry.index, entry.instructions]));
  const plain = (instruction) => ({
    // 2 is an instruction the program invoked itself; deeper ones are that instruction's own.
    stackHeight: instruction.stackHeight,
    program: table[instruction.programIdIndex].key,
    accounts: instruction.accounts.map((index) => table[index].key),
    data: base58Decode(instruction.data).toString('base64'),
  });
  const records = [];
  const topLevel = transaction.transaction.message.instructions;
  topLevel.forEach((instruction, instructionIndex) => {
    if (table[instruction.programIdIndex].key !== PROGRAM) return;
    const data = base58Decode(instruction.data);
    const kind = KINDS[data[0]] ?? fail(`${signature}: unknown instruction tag ${data[0]}`);
    const accounts = instruction.accounts.map((index) => table[index]);
    // Signer and writable flags apply per key across the transaction. For the fee payer and
    // shared accounts, they may differ from what this instruction requested.
    const elsewhere = new Set(topLevel.flatMap((other, otherIndex) => (otherIndex === instructionIndex ? [] : other.accounts)));
    const base = {
      signature,
      slot: transaction.slot,
      transactionVersion: transaction.version,
      instructionIndex,
      kind,
      feePayer: table[0].key,
      sharedAccounts: [...new Set(instruction.accounts)].filter((index) => elsewhere.has(index)).map((index) => table[index].key),
    };
    const record = kind === 'execute'
      ? executeRecord(base, data, accounts)
      : { ...base, data: data.toString('base64'), accounts };
    record.innerInstructions = (inner.get(instructionIndex) ?? []).map(plain);
    records.push(record);
  });
  return records;
}

async function programSignatures() {
  const listed = [];
  for (let before; ;) {
    const page = await rpc('getSignaturesForAddress', [PROGRAM, { limit: 1000, before, commitment: 'finalized' }]);
    listed.push(...page);
    if (page.length < 1000) break;
    before = page.at(-1).signature;
  }
  // The endpoint lists newest first, within a slot too.
  return listed.reverse().filter((entry) => entry.err === null && BigInt(entry.slot) > DEPLOY_SLOT);
}

function nextNonce(record) {
  return base58Encode(sha256(NONCE_EXECUTE_TAG, base58Decode(PROGRAM), base58Decode(record.nonceAccount),
    base58Decode(record.expectedNonce), sha256(Buffer.from(record.message, 'base64'))));
}

// An Execute's next nonce is recorded only where the chain shows it: as the nonce the following
// Execute on that account expected, or as the value the account holds now. An InitializeNonce or a
// close of the account in between ends what can be observed.
function recordNextNonces(records, nonceAccounts) {
  const current = new Map(nonceAccounts.map((account) =>
    [account.address, base58Encode(Buffer.from(account.data, 'base64').subarray(0, 32))]));
  const touches = (record, account) => record.accounts.some((entry) => entry.key === account)
    || record.innerInstructions.some((entry) => entry.program === PROGRAM && entry.accounts.includes(account));
  records.forEach((record, at) => {
    if (record.kind !== 'execute') return;
    const following = records.slice(at + 1).find((other) => touches(other, record.nonceAccount));
    let observed;
    if (following === undefined) {
      observed = current.get(record.nonceAccount);
    } else if (following.kind === 'execute' && following.nonceAccount === record.nonceAccount) {
      observed = following.expectedNonce;
    }
    if (observed === undefined) return;
    const derived = nextNonce(record);
    if (observed !== derived) {
      fail(`${record.signature}: the chain shows the next nonce ${observed}, the derivation gives ${derived}`);
    }
    record.nextNonce = derived;
  });
}

const signaturesUpTo = (listed, slot) => listed.filter((entry) => entry.slot <= slot).map((entry) => entry.signature);

const lines = (records) => records.map((record) => JSON.stringify(record)).join('\n') + '\n';
const readLines = (path) => readFileSync(path, 'utf8').trimEnd().split('\n').map((line) => JSON.parse(line));

async function main() {
  const build = await requireTheNamedBuild();
  const transactionsPath = join(outDirectory, 'transactions.jsonl');
  const nonceAccountsPath = join(outDirectory, 'nonce-accounts.jsonl');
  const capturePath = join(outDirectory, 'capture.json');
  const named = {
    cluster: 'devnet',
    genesisHash: DEVNET_GENESIS,
    program: PROGRAM,
    programData: build.programData,
    deploySlot: Number(DEPLOY_SLOT),
    payloadSha256: PAYLOAD_SHA256,
  };

  if (check) {
    const capture = JSON.parse(readFileSync(capturePath, 'utf8'));
    for (const [field, value] of Object.entries(named)) {
      if (capture[field] !== value) fail(`${capturePath}: ${field} is ${capture[field]}, not ${value}`);
    }
    const fetched = [];
    for (const signature of signaturesUpTo(await programSignatures(), capture.nonceAccountsSlot)) {
      fetched.push(...await transactionRecords(signature));
    }
    recordNextNonces(fetched, readLines(nonceAccountsPath));
    if (lines(fetched) !== lines(readLines(transactionsPath))) {
      fail(`${transactionsPath} is not what devnet returns for the program's transactions up to slot `
        + capture.nonceAccountsSlot);
    }
    console.log(`${outDirectory}: ${fetched.length} instructions reproduced`);
    return;
  }

  const listed = (await programSignatures()).map((entry) => entry.signature);
  const records = [];
  for (const signature of listed) records.push(...await transactionRecords(signature));
  const owned = await rpc('getProgramAccounts', [PROGRAM, { encoding: 'base64', commitment: 'finalized', withContext: true }]);
  // --check takes the slot of this read as the capture's end, so nothing may have landed before it unseen.
  if (signaturesUpTo(await programSignatures(), owned.context.slot).join() !== listed.join()) {
    fail('the program executed a transaction while it was being captured; run again');
  }
  const nonceAccounts = owned.value
    .map((entry) => ({ address: entry.pubkey, lamports: entry.account.lamports, data: entry.account.data[0] }))
    .sort((a, b) => (a.address < b.address ? -1 : 1));
  recordNextNonces(records, nonceAccounts);

  mkdirSync(outDirectory, { recursive: true });
  writeFileSync(transactionsPath, lines(records));
  writeFileSync(nonceAccountsPath, lines(nonceAccounts));
  writeFileSync(capturePath, JSON.stringify({ ...named, nonceAccountsSlot: owned.context.slot }, null, 2) + '\n');
  const executes = records.filter((record) => record.kind === 'execute');
  if (seedsDirectory !== undefined) {
    mkdirSync(seedsDirectory, { recursive: true });
    for (const record of executes) {
      writeFileSync(join(seedsDirectory, `${record.signature}.${record.instructionIndex}`), Buffer.from(record.message, 'base64'));
    }
  }
  console.log(`${records.length} instructions of the program in ${new Set(records.map((r) => r.signature)).size} `
    + `transactions; ${executes.length} Execute, ${executes.filter((r) => r.nextNonce !== undefined).length} with an `
    + `observed next nonce; ${nonceAccounts.length} accounts`);
}

await main();
