/* Actual vendored PNGs -> Android preprocessing -> real ONNX model. No fabricated pieces. */
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const { spawnSync } = require('node:child_process');
const { PNG } = require('pngjs');
const ort = require('onnxruntime-web');

const root = path.resolve(__dirname, '../..');
process.chdir(root);
const classes = path.join(process.env.HARNESS_SCRATCH || path.join(root, 'build'), 'stockingfish-test-classes');
const labels = '.KQRBNPkqrbnp';
const expected = JSON.parse(fs.readFileSync('tests/fixtures/testset-manifest.json', 'utf8'));
ort.env.wasm.numThreads = 1;

function resize(image) {
  const scale = Math.min(1, 1000 / Math.max(image.width, image.height));
  const width = Math.round(image.width * scale), height = Math.round(image.height * scale);
  const raw = Buffer.alloc(8 + width * height * 4);
  raw.writeInt32BE(width); raw.writeInt32BE(height, 4);
  for (let y = 0; y < height; y++) for (let x = 0; x < width; x++) {
    const sx = Math.max(0, Math.min(image.width - 1, (x + .5) / scale - .5));
    const sy = Math.max(0, Math.min(image.height - 1, (y + .5) / scale - .5));
    const x0 = Math.floor(sx), y0 = Math.floor(sy), fx = sx - x0, fy = sy - y0;
    const x1 = Math.min(image.width - 1, x0 + 1), y1 = Math.min(image.height - 1, y0 + 1);
    let color = 0xff000000;
    for (let c = 0; c < 3; c++) {
      const v = image.data[(y0 * image.width + x0) * 4 + c] * (1 - fx) * (1 - fy)
        + image.data[(y0 * image.width + x1) * 4 + c] * fx * (1 - fy)
        + image.data[(y1 * image.width + x0) * 4 + c] * (1 - fx) * fy
        + image.data[(y1 * image.width + x1) * 4 + c] * fx * fy;
      color |= Math.round(v) << (16 - c * 8);
    }
    raw.writeUInt32BE(color >>> 0, 8 + (y * width + x) * 4);
  }
  return raw;
}

function placement(board) {
  const rows = [];
  for (let rank = 7; rank >= 0; rank--) {
    let row = '', empty = 0;
    for (let file = 0; file < 8; file++) {
      const piece = board[rank * 8 + file];
      if (piece === '.') empty++;
      else { if (empty) row += empty; empty = 0; row += piece; }
    }
    if (empty) row += empty;
    rows.push(row);
  }
  return rows.join('/');
}

(async () => {
  const session = await ort.InferenceSession.create(new Uint8Array(fs.readFileSync('assets/models/chess-tiles-v2.onnx')));
  try {
    for (const name of ['chesscom-italian-white', 'pale-blue-tds-board']) {
      const png = PNG.sync.read(fs.readFileSync(`vendor/fenshot/packages/fenshot/tests/fixtures/${name}.png`));
      fs.mkdirSync('build', { recursive: true });
      const pixels = `build/${name}-regression.pixels`;
      fs.writeFileSync(pixels, resize(png));
      const java = spawnSync('java', ['-cp', classes, 'dev.stockingfish.app.GeometryCli', pixels, `build/${name}-regression`], { encoding: 'utf8' });
      assert.equal(java.status, 0, java.stderr);
      const geometry = JSON.parse(java.stdout), reads = [];
      for (const box of geometry.boxes) {
        const raw = fs.readFileSync(box.file);
        const tensor = new Float32Array(raw.buffer.slice(raw.byteOffset, raw.byteOffset + raw.byteLength));
        const output = await session.run({ [session.inputNames[0]]: new ort.Tensor('float32', tensor, [64, 1024]) });
        const probs = output[session.outputNames[0]].data;
        let board = '', min = 1, sum = 0;
        for (let square = 0; square < 64; square++) {
          let best = 0;
          for (let label = 1; label < 13; label++) if (probs[square * 13 + label] > probs[square * 13 + best]) best = label;
          board += labels[best]; min = Math.min(min, probs[square * 13 + best]); sum += probs[square * 13 + best];
        }
        if (min >= .7 && sum / 64 >= .8) reads.push({ placement: placement(board), min, mean: sum / 64 });
      }
      assert(reads.length > 0, `${name}: no confident read`);
      assert(reads.every(read => read.placement === expected[name + '.png'].fen), `${name}: shifted or wrong read ${JSON.stringify(reads)}`);
      console.log(`PASS ${name}: exact 64-square placement, minimum confidence ${reads[0].min.toFixed(3)}`);
    }
  } finally { await session.release(); }
})().catch(error => { console.error(error); process.exit(1); });
