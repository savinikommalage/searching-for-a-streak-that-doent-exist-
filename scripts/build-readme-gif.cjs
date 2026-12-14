// Zero-dependency pure Node.js GIF89a animated pixel-art banner generator
// Renders Main, Py Glace, Wembu, and Mace on iconic Minecraft grass & dirt blocks!
const fs = require('fs');
const path = require('path');

const W = 460;
const H = 170;

// 32-color palette (index 0..31, 5-bit GIF color table)
const PALETTE = [
  [0x1B, 0x1B, 0x1F], // 0  surface (deepslate night)
  [0x26, 0x26, 0x2C], // 1  surfaceDark
  [0x37, 0x37, 0x37], // 2  outline
  [0x55, 0x55, 0x55], // 3  bevelDark
  [0x8B, 0x8B, 0x8B], // 4  stoneMid / slot
  [0xC6, 0xC6, 0xC6], // 5  surfaceStone
  [0xFF, 0xFF, 0xFF], // 6  white / bubble / bevelLight
  [0x00, 0x00, 0x00], // 7  shadowHard
  [0x14, 0x14, 0x18], // 8  inkBlack
  [0x18, 0x18, 0x1D], // 9  pantsDark
  [0x28, 0x2A, 0x30], // 10 hoodieSleeve
  [0x2E, 0x30, 0x36], // 11 hoodieBody
  [0x3B, 0x31, 0x2B], // 12 hairDark
  [0x4A, 0x3D, 0x35], // 13 hairMid
  [0xE6, 0xC3, 0xA5], // 14 skinPeach
  [0x7B, 0x2F, 0xBE], // 15 purpleCore
  [0x8B, 0x1F, 0xE0], // 16 purpleBright
  [0x67, 0x12, 0xAA], // 17 purpleDeep
  [0xB7, 0x6E, 0xFC], // 18 purpleGlow
  [0xFF, 0x00, 0xFF], // 19 magentaGem
  [0xD4, 0xAF, 0x37], // 20 goldCrown
  [0x5D, 0x9B, 0x3B], // 21 grassBright
  [0x3D, 0x6E, 0x23], // 22 grassDark
  [0x80, 0xFF, 0x20], // 23 xpLime
  [0x59, 0x3D, 0x29], // 24 dirt
  [0x3B, 0x28, 0x1B], // 25 dirtCrack
  [0xFF, 0x44, 0x3A], // 26 redstone
  [0x8B, 0x93, 0xA6], // 27 ironHead
  [0xCB, 0xD5, 0xE1], // 28 ironHighlight
  [0x55, 0x5B, 0x6E], // 29 ironDark
  [0x3A, 0x3F, 0x4B], // 30 slateLimb
  [0x2E, 0x3A, 0x59], // 31 slateLegs
];

// Minimal 3x5 pixel bitmap font for crisp GIF labels
const FONT = {
  'A': ['010','101','111','101','101'], 'B': ['110','101','110','101','110'],
  'C': ['011','100','100','100','011'], 'D': ['110','101','101','101','110'],
  'E': ['111','100','110','100','111'], 'F': ['111','100','110','100','100'],
  'G': ['011','100','101','101','011'], 'H': ['101','101','111','101','101'],
  'I': ['111','010','010','010','111'], 'J': ['001','001','001','101','010'],
  'K': ['101','101','110','101','101'], 'L': ['100','100','100','100','111'],
  'M': ['101','111','111','101','101'], 'N': ['110','101','101','101','101'],
  'O': ['010','101','101','101','010'], 'P': ['110','101','110','100','100'],
  'Q': ['010','101','101','111','001'], 'R': ['110','101','110','101','101'],
  'S': ['011','100','010','001','110'], 'T': ['111','010','010','010','010'],
  'U': ['101','101','101','101','111'], 'V': ['101','101','101','101','010'],
  'W': ['101','101','111','111','101'], 'X': ['101','101','010','101','101'],
  'Y': ['101','101','010','010','010'], 'Z': ['111','001','010','100','111'],
  '0': ['111','101','101','101','111'], '1': ['010','110','010','010','111'],
  '2': ['111','001','111','100','111'], '3': ['111','001','111','001','111'],
  '4': ['101','101','111','001','001'], '5': ['111','100','111','001','111'],
  '6': ['111','100','111','101','111'], '7': ['111','001','001','010','010'],
  '8': ['111','101','111','101','111'], '9': ['111','101','111','001','111'],
  '+': ['000','010','111','010','000'], ':': ['000','010','000','010','000'],
  '.': ['000','000','000','000','010'], '%': ['101','001','010','100','101'],
  '?': ['110','001','010','000','010'], ' ': ['000','000','000','000','000']
};

function makeCanvas() { return new Uint8Array(W * H); }

function rect(buf, x, y, w, h, c) {
  const x0 = Math.max(0, Math.floor(x)), y0 = Math.max(0, Math.floor(y));
  const x1 = Math.min(W, Math.floor(x + w)), y1 = Math.min(H, Math.floor(y + h));
  for (let py = y0; py < y1; py++) {
    const row = py * W;
    for (let px = x0; px < x1; px++) buf[row + px] = c;
  }
}

function drawText(buf, text, x, y, c, scale = 1) {
  const s = text.toUpperCase();
  let cx = x;
  for (let i = 0; i < s.length; i++) {
    const glyph = FONT[s[i]] || FONT[' '];
    for (let gy = 0; gy < 5; gy++) {
      for (let gx = 0; gx < 3; gx++) {
        if (glyph[gy][gx] === '1') rect(buf, cx + gx * scale, y + gy * scale, scale, scale, c);
      }
    }
    cx += 4 * scale;
  }
}

function drawBubble(buf, x, y, w, h, text) {
  // Soft pill bubble (rounded corners cut by 2px)
  rect(buf, x + 2, y, w - 4, h, 4);
  rect(buf, x, y + 2, w, h - 4, 4);
  rect(buf, x + 2, y + 1, w - 4, h - 2, 6);
  rect(buf, x + 1, y + 2, w - 2, h - 4, 6);
  // Tail
  rect(buf, x + Math.floor(w / 2) - 2, y + h, 5, 2, 6);
  rect(buf, x + Math.floor(w / 2) - 2, y + h + 2, 3, 2, 6);
  const tw = text.length * 4 - 1;
  drawText(buf, text, x + Math.floor((w - tw) / 2), y + Math.floor((h - 5) / 2), 3, 1);
}

function drawSprite(buf, ox, oy, scale, rects) {
  for (const [x, y, w, h, c] of rects) {
    rect(buf, ox + x * scale + 2, oy + y * scale + 2, w * scale, h * scale, 7);
  }
  for (const [x, y, w, h, c] of rects) {
    rect(buf, ox + x * scale, oy + y * scale, w * scale, h * scale, c);
  }
}

const MAIN_IDLE = [
  [7,1,10,2,12],[6,2,12,2,13],[6,4,12,2,15],[11,4,2,2,5],[7,6,10,5,14],
  [8,7,1,2,8],[15,7,1,2,8],[10,9,4,1,8],[6,11,12,10,11],[3,11,3,8,10],
  [3,19,3,2,14],[18,11,3,8,10],[18,19,3,2,14],[9,13,6,6,5],[12,13,3,6,8],
  [7,21,4,8,9],[13,21,4,8,9],[7,29,4,2,5],[13,29,4,2,5]
];
const MAIN_CELEB = [
  [2,4,3,8,10],[2,2,3,2,14],[19,4,3,8,10],[19,2,3,2,14],
  [7,1,10,2,12],[6,2,12,2,13],[6,4,12,2,15],[11,4,2,2,5],[7,6,10,5,14],
  [8,7,1,2,8],[15,7,1,2,8],[10,9,4,1,8],[6,11,12,10,11],[9,13,6,6,5],[12,13,3,6,8],
  [7,21,4,8,9],[13,21,4,8,9],[7,29,4,2,23],[13,29,4,2,23]
];
const PYGLACE = [
  [6,2,12,9,21],[8,3,8,2,6],[8,5,2,2,6],[14,5,2,2,6],[8,8,2,2,6],[14,8,2,2,6],
  [6,11,12,10,21],[3,11,3,9,22],[18,11,3,9,22],[7,21,4,9,22],[13,21,4,9,22]
];
const WEMBU = [
  [2,4,3,8,16],[19,4,3,8,16],[6,1,2,2,20],[11,1,2,2,20],[16,1,2,2,20],
  [6,3,12,2,20],[11,3,2,2,19],[6,5,12,7,16],[7,7,2,2,8],[15,7,2,2,8],
  [9,9,6,2,8],[11,9,2,1,16],[6,12,12,9,15],[7,21,4,9,17],[13,21,4,9,17]
];
const MACE = [
  [6,2,12,9,29],[7,3,10,7,27],[8,3,4,3,28],[9,6,2,2,8],[14,6,2,2,8],
  [10,11,4,10,15],[7,12,3,6,30],[14,12,3,6,30],[9,21,6,8,31],[8,29,8,2,8]
];

function renderFrame(step) {
  const buf = makeCanvas();
  // Sky & border
  rect(buf, 0, 0, W, H, 0);
  rect(buf, 0, 0, W, 2, 2); rect(buf, 0, H - 2, W, 2, 2);
  rect(buf, 0, 0, 2, H, 2); rect(buf, W - 2, 0, 2, H, 2);

  // Twinkling stars
  const stars = [[24,20,6],[68,14,18],[126,28,6],[192,16,23],[262,24,6],[324,12,18],[374,26,6]];
  stars.forEach(([sx, sy, sc], i) => {
    if ((step + i) % 3 !== 0) rect(buf, sx, sy, 2, 2, sc);
  });

  // Pixel Moon
  rect(buf, 418, 12, 22, 22, 2);
  rect(buf, 420, 14, 18, 18, 5);
  rect(buf, 422, 16, 12, 12, 6);
  rect(buf, 430, 22, 4, 4, 4);

  // Top Minecraft Stone Header
  rect(buf, 14, 12, 198, 22, 7);
  rect(buf, 12, 10, 198, 22, 2);
  rect(buf, 13, 11, 196, 20, 3);
  rect(buf, 13, 11, 194, 18, 6);
  rect(buf, 15, 13, 192, 16, 5);
  rect(buf, 20, 17, 8, 8, 15);
  drawText(buf, 'STREAK NOT FOUND', 33, 18, 26, 1);
  drawText(buf, 'STREAK NOT FOUND', 35, 18, 23, 1);
  drawText(buf, 'STREAK NOT FOUND', 34, 18, 8, 1);

  // Status badge (flips from NOT FOUND -> STREAK FOUND: 12 on step >= 8)
  const found = step >= 8;
  rect(buf, 222, 14, 130, 16, 7);
  rect(buf, 220, 12, 130, 16, found ? 15 : 2);
  rect(buf, 222, 14, 126, 12, 1);
  drawText(buf, found ? 'STREAK FOUND: 12' : 'SEARCHING...', 228, 18, found ? 23 : 18, 1);

  // Iconic Minecraft Grass & Dirt Terrain
  rect(buf, 2, 132, W - 4, 5, 23);
  rect(buf, 2, 137, W - 4, 7, 21);
  rect(buf, 2, 144, W - 4, 24, 24);
  for (let gx = 12; gx < W - 12; gx += 44) rect(buf, gx, 144, 10, 4, 21);
  for (let bx = 24; bx < W - 4; bx += 24) rect(buf, bx, 132, 1, 36, 25);
  for (let px = 10; px < W - 12; px += 54) rect(buf, px, 152 + (px % 7), 4, 4, 25);

  // Floating XP orbs bobbing
  const orbY = (step % 2 === 0) ? 0 : -4;
  if (step >= 2) rect(buf, 106, 82 + orbY, 5, 5, 23);
  if (step >= 4) rect(buf, 220, 74 - orbY, 4, 4, 18);
  if (step >= 6) rect(buf, 336, 80 + orbY, 5, 5, 23);

  // Staggered Cast Entrance (steps 1, 3, 5, 7)
  if (step >= 1) {
    drawBubble(buf, 28, 48, 72, 15, found ? 'MINED IT.' : 'LOCK IN?');
    drawSprite(buf, 40, 70, 2, found ? MAIN_CELEB : MAIN_IDLE);
    drawText(buf, 'HOTBAR', 48, 156, 6, 1);
  }
  if (step >= 3) {
    drawBubble(buf, 136, 48, 72, 15, '+1 EPISODE');
    drawSprite(buf, 148, 70, 2, PYGLACE);
    drawText(buf, 'LEARN', 158, 156, 6, 1);
  }
  if (step >= 5) {
    drawBubble(buf, 244, 48, 72, 15, 'READ 10%');
    drawSprite(buf, 256, 70, 2, WEMBU);
    drawText(buf, 'DOCS', 268, 156, 6, 1);
  }
  if (step >= 7) {
    drawBubble(buf, 352, 48, 72, 15, 'TICK KPI');
    drawSprite(buf, 364, 70, 2, MACE);
    drawText(buf, 'KPIS', 376, 156, 6, 1);
  }
  return buf;
}

// Minimal GIF89a LZW encoder (5-bit palette -> 32 colors)
function lzwEncode(indices, minCodeSize) {
  const clearCode = 1 << minCodeSize;
  const eoiCode = clearCode + 1;
  let codeSize = minCodeSize + 1;
  let nextCode = eoiCode + 1;
  let dict = new Map();

  const outBytes = [];
  let bitBuf = 0, bitCount = 0;
  function writeBits(code, size) {
    bitBuf |= (code << bitCount);
    bitCount += size;
    while (bitCount >= 8) {
      outBytes.push(bitBuf & 0xFF);
      bitBuf >>= 8;
      bitCount -= 8;
    }
  }

  writeBits(clearCode, codeSize);
  let prefix = indices[0];
  for (let i = 1; i < indices.length; i++) {
    const k = indices[i];
    const key = (prefix << 8) | k;
    const hit = dict.get(key);
    if (hit !== undefined) {
      prefix = hit;
    } else {
      writeBits(prefix, codeSize);
      if (nextCode < 4096) {
        dict.set(key, nextCode++);
        if (nextCode > (1 << codeSize) && codeSize < 12) codeSize++;
      } else {
        writeBits(clearCode, codeSize);
        dict = new Map();
        codeSize = minCodeSize + 1;
        nextCode = eoiCode + 1;
      }
      prefix = k;
    }
  }
  writeBits(prefix, codeSize);
  writeBits(eoiCode, codeSize);
  if (bitCount > 0) outBytes.push(bitBuf & 0xFF);

  const blocks = [minCodeSize];
  for (let i = 0; i < outBytes.length; i += 255) {
    const chunk = outBytes.slice(i, i + 255);
    blocks.push(chunk.length, ...chunk);
  }
  blocks.push(0);
  return Buffer.from(blocks);
}

function buildGif(frames, delaysCs) {
  const parts = [];
  // Header + Logical Screen Descriptor (32-color global table => packed 0xF4)
  const header = Buffer.alloc(13);
  header.write('GIF89a', 0, 'ascii');
  header.writeUInt16LE(W, 6);
  header.writeUInt16LE(H, 8);
  header[10] = 0xF4; // Global color table flag + 5-bit size (32 entries)
  header[11] = 0;
  header[12] = 0;
  parts.push(header);

  // Global Color Table (32 * 3 = 96 bytes)
  const gct = Buffer.alloc(32 * 3);
  PALETTE.forEach(([r, g, b], i) => {
    gct[i * 3] = r; gct[i * 3 + 1] = g; gct[i * 3 + 2] = b;
  });
  parts.push(gct);

  // NETSCAPE2.0 Infinite Loop Application Extension
  parts.push(Buffer.from([
    0x21, 0xFF, 0x0B,
    0x4E, 0x45, 0x54, 0x53, 0x43, 0x41, 0x50, 0x45, 0x32, 0x2E, 0x30,
    0x03, 0x01, 0x00, 0x00, 0x00
  ]));

  frames.forEach((frame, idx) => {
    const delay = delaysCs[idx];
    const gce = Buffer.alloc(8);
    gce[0] = 0x21; gce[1] = 0xF9; gce[2] = 0x04; gce[3] = 0x04;
    gce.writeUInt16LE(delay, 4);
    gce[6] = 0; gce[7] = 0;
    parts.push(gce);

    const imgDesc = Buffer.alloc(10);
    imgDesc[0] = 0x2C;
    imgDesc.writeUInt16LE(0, 1);
    imgDesc.writeUInt16LE(0, 3);
    imgDesc.writeUInt16LE(W, 5);
    imgDesc.writeUInt16LE(H, 7);
    imgDesc[9] = 0;
    parts.push(imgDesc);

    parts.push(lzwEncode(frame, 5));
  });

  parts.push(Buffer.from([0x3B])); // GIF Trailer
  return Buffer.concat(parts);
}

const steps = [1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11];
const delays = [55, 35, 50, 35, 50, 35, 60, 75, 75, 75, 110];
const frames = steps.map(renderFrame);
const gifBuf = buildGif(frames, delays);

const outPath = path.join(__dirname, '..', 'docs', 'hero-banner.gif');
fs.writeFileSync(outPath, gifBuf);
console.log(`Generated ${outPath} (${gifBuf.length} bytes, ${frames.length} frames)`);
