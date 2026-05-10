'use strict';

// ─── 关卡定义 ──────────────────────────────────────────────────────────────────
// 符号: # 墙  空格 地板  @ 玩家  + 玩家在目标  $ 箱子  * 箱子在目标  . 目标
const LEVELS = [
  { name: '热身', map: [
    '  #####  ',
    '  #   #  ',
    '  # $ #  ',
    '### . ###',
    '#   @   #',
    '#########',
  ]},
  { name: '两箱', map: [
    '#######',
    '#     #',
    '# .$. #',
    '#  @  #',
    '# .$. #',
    '#     #',
    '#######',
  ]},
  { name: '走廊', map: [
    '  ######',
    '###    #',
    '#  $@  #',
    '### $  #',
    '  # .. #',
    '  ######',
  ]},
  { name: '迷宫', map: [
    '########',
    '#      #',
    '# $.$. #',
    '# .$.$ #',
    '#   @  #',
    '#      #',
    '########',
  ]},
  { name: '进阶', map: [
    '  #####  ',
    '###   ## ',
    '#  $   # ',
    '# . #$ # ',
    '### .  ##',
    '  #  @  #',
    '  #   ## ',
    '  #####  ',
  ]},
  { name: '挑战', map: [
    ' ######  ',
    ' #    #  ',
    '## $$ ## ',
    '#  ..  # ',
    '# $..$ # ',
    '#  ..  # ',
    '## $$ ## ',
    ' #  @ #  ',
    ' ######  ',
  ]},
  { name: '大师', map: [
    '  ########',
    '  #      #',
    '  # .**. #',
    '###$    $#',
    '#   $  . #',
    '# . $    #',
    '#$    $###',
    '# .**. #  ',
    '#   @  #  ',
    '########  ',
  ]},
];

const WALL = '#', FLOOR = ' ', PLAYER = '@', PLAYER_G = '+', BOX = '$', BOX_G = '*', GOAL = '.';

// ─── 调色板 ────────────────────────────────────────────────────────────────────
const COLORS = {
  bg:      '#1a1a2e',
  floor:   '#1e2a45',
  wall:    '#0f3460',
  wallTop: '#1a4a80',
  goal:    '#e94560',
  box:     '#e8a838',
  boxDone: '#4caf50',
  player:  '#64b5f6',
  shadow:  'rgba(0,0,0,0.35)',
};

const TILE = 52; // px per cell

// ─── 状態解析 ──────────────────────────────────────────────────────────────────
function parseLevel(lines) {
  const rows = lines.map(l => l.split(''));
  const height = rows.length;
  const width = Math.max(...rows.map(r => r.length));
  // 补齐每行长度
  for (const r of rows) while (r.length < width) r.push(' ');

  let player = null;
  const boxes = new Set();
  const goals = new Set();
  const key = (r, c) => `${r},${c}`;

  for (let r = 0; r < height; r++) {
    for (let c = 0; c < width; c++) {
      const ch = rows[r][c];
      if (ch === PLAYER)   { player = [r, c]; rows[r][c] = FLOOR; }
      if (ch === PLAYER_G) { player = [r, c]; rows[r][c] = GOAL; goals.add(key(r,c)); }
      if (ch === BOX)      { boxes.add(key(r,c)); rows[r][c] = FLOOR; }
      if (ch === BOX_G)    { boxes.add(key(r,c)); goals.add(key(r,c)); rows[r][c] = GOAL; }
      if (ch === GOAL)     { goals.add(key(r,c)); }
    }
  }
  return { grid: rows, height, width, player, boxes, goals };
}

// ─── 游戏核心 ──────────────────────────────────────────────────────────────────
class Sokoban {
  constructor() {
    this.levelIndex = 0;
    this.solved = new Set();
    this._loadLevel();
    this._setupUI();
    this._setupCanvas();
    this._setupKeys();
    this._buildLevelBtns();
    this.draw();
  }

  _loadLevel(idx = this.levelIndex) {
    this.levelIndex = idx;
    const { grid, height, width, player, boxes, goals } = parseLevel(LEVELS[idx].map);
    this.grid   = grid;
    this.height = height;
    this.width  = width;
    this.player = player;
    this.boxes  = new Set(boxes);
    this.goals  = goals;
    this.moves  = 0;
    this.pushes = 0;
    this.history = [];
    this._updateStats();
    document.getElementById('winOverlay').classList.add('hidden');
    document.getElementById('levelNum').textContent = idx + 1;
    this._resizeCanvas();
    this.draw();
    this._highlightLevelBtn();
  }

  _setupUI() {
    document.getElementById('btnUndo').onclick      = () => this.undo();
    document.getElementById('btnReset').onclick     = () => this._loadLevel();
    document.getElementById('btnPrev').onclick      = () => this.levelIndex > 0 && this._loadLevel(this.levelIndex - 1);
    document.getElementById('btnNextLevel').onclick = () => this.levelIndex < LEVELS.length - 1 && this._loadLevel(this.levelIndex + 1);
    document.getElementById('btnReplay').onclick    = () => this._loadLevel();
    document.getElementById('btnNext').onclick      = () => {
      if (this.levelIndex < LEVELS.length - 1) this._loadLevel(this.levelIndex + 1);
    };
  }

  _buildLevelBtns() {
    const container = document.getElementById('levelBtns');
    container.innerHTML = '';
    LEVELS.forEach((lv, i) => {
      const btn = document.createElement('button');
      btn.textContent = i + 1;
      btn.title = lv.name;
      btn.onclick = () => this._loadLevel(i);
      container.appendChild(btn);
    });
    this._highlightLevelBtn();
  }

  _highlightLevelBtn() {
    const btns = document.querySelectorAll('#levelBtns button');
    btns.forEach((btn, i) => {
      btn.className = '';
      if (this.solved.has(i)) btn.classList.add('solved');
      if (i === this.levelIndex) btn.classList.add('active');
    });
  }

  _setupCanvas() {
    this.canvas = document.getElementById('canvas');
    this.ctx = this.canvas.getContext('2d');
    this._resizeCanvas();
  }

  _resizeCanvas() {
    if (!this.canvas) return;
    this.canvas.width  = this.width  * TILE;
    this.canvas.height = this.height * TILE;
    const maxW = Math.min(this.canvas.parentElement.clientWidth - 32, 560);
    const scale = Math.min(1, maxW / this.canvas.width);
    this.canvas.style.width  = Math.round(this.canvas.width  * scale) + 'px';
    this.canvas.style.height = Math.round(this.canvas.height * scale) + 'px';
  }

  _setupKeys() {
    const DIRS = {
      ArrowUp: [-1,0], w: [-1,0], W: [-1,0],
      ArrowDown: [1,0], s: [1,0], S: [1,0],
      ArrowLeft: [0,-1], a: [0,-1], A: [0,-1],
      ArrowRight: [0,1], d: [0,1], D: [0,1],
    };
    document.addEventListener('keydown', e => {
      if (e.key === 'u' || e.key === 'U') { this.undo(); return; }
      if (e.key === 'r' || e.key === 'R') { this._loadLevel(); return; }
      const dir = DIRS[e.key];
      if (dir) { e.preventDefault(); this.move(...dir); }
    });

    // 触屏滑动
    let tx = 0, ty = 0;
    this.canvas.addEventListener('touchstart', e => {
      tx = e.touches[0].clientX; ty = e.touches[0].clientY;
    }, { passive: true });
    this.canvas.addEventListener('touchend', e => {
      const dx = e.changedTouches[0].clientX - tx;
      const dy = e.changedTouches[0].clientY - ty;
      if (Math.abs(dx) < 10 && Math.abs(dy) < 10) return;
      if (Math.abs(dx) > Math.abs(dy)) this.move(0, dx > 0 ? 1 : -1);
      else this.move(dy > 0 ? 1 : -1, 0);
    }, { passive: true });
  }

  key(r, c) { return `${r},${c}`; }

  move(dr, dc) {
    if (document.getElementById('winOverlay').classList.contains('hidden') === false) return;
    const [pr, pc] = this.player;
    const nr = pr + dr, nc = pc + dc;

    if (nr < 0 || nr >= this.height || nc < 0 || nc >= this.width) return;
    if (this.grid[nr][nc] === WALL) return;

    let pushed = false;
    const nk = this.key(nr, nc);

    if (this.boxes.has(nk)) {
      const br = nr + dr, bc = nc + dc;
      if (br < 0 || br >= this.height || bc < 0 || bc >= this.width) return;
      if (this.grid[br][bc] === WALL) return;
      if (this.boxes.has(this.key(br, bc))) return;
      // 保存快照
      this.history.push({ player: [...this.player], boxes: new Set(this.boxes), moves: this.moves, pushes: this.pushes });
      this.boxes.delete(nk);
      this.boxes.add(this.key(br, bc));
      pushed = true;
      this.pushes++;
    } else {
      this.history.push({ player: [...this.player], boxes: new Set(this.boxes), moves: this.moves, pushes: this.pushes });
    }

    this.player = [nr, nc];
    this.moves++;
    this._updateStats();
    this.draw();

    if (this._isWon()) this._win();
  }

  undo() {
    if (!this.history.length) return;
    const snap = this.history.pop();
    this.player = snap.player;
    this.boxes  = snap.boxes;
    this.moves  = snap.moves;
    this.pushes = snap.pushes;
    this._updateStats();
    document.getElementById('winOverlay').classList.add('hidden');
    this.draw();
  }

  _isWon() {
    for (const g of this.goals) if (!this.boxes.has(g)) return false;
    return true;
  }

  _win() {
    this.solved.add(this.levelIndex);
    this._highlightLevelBtn();
    document.getElementById('winMoves').textContent  = this.moves;
    document.getElementById('winPushes').textContent = this.pushes;
    const overlay = document.getElementById('winOverlay');
    overlay.classList.remove('hidden');
    const btnNext = document.getElementById('btnNext');
    btnNext.style.display = this.levelIndex < LEVELS.length - 1 ? '' : 'none';
  }

  _updateStats() {
    document.getElementById('moves').textContent  = this.moves;
    document.getElementById('pushes').textContent = this.pushes;
  }

  // ─── 绘制 ────────────────────────────────────────────────────────────────────
  draw() {
    const ctx = this.ctx;
    const T = TILE;
    ctx.clearRect(0, 0, this.canvas.width, this.canvas.height);

    for (let r = 0; r < this.height; r++) {
      for (let c = 0; c < this.width; c++) {
        const cell = this.grid[r][c];
        const x = c * T, y = r * T;

        if (cell === WALL) {
          this._drawWall(ctx, x, y, T);
        } else {
          this._drawFloor(ctx, x, y, T);
          if (this.goals.has(this.key(r, c))) this._drawGoal(ctx, x, y, T);
        }
      }
    }

    // 绘制箱子
    for (const bk of this.boxes) {
      const [br, bc] = bk.split(',').map(Number);
      const done = this.goals.has(bk);
      this._drawBox(ctx, bc * T, br * T, T, done);
    }

    // 绘制玩家
    const [pr, pc] = this.player;
    this._drawPlayer(ctx, pc * T, pr * T, T);
  }

  _drawFloor(ctx, x, y, T) {
    ctx.fillStyle = COLORS.floor;
    ctx.fillRect(x, y, T, T);
    // 细格线
    ctx.strokeStyle = 'rgba(255,255,255,0.03)';
    ctx.lineWidth = 1;
    ctx.strokeRect(x + 0.5, y + 0.5, T - 1, T - 1);
  }

  _drawWall(ctx, x, y, T) {
    // 主体
    ctx.fillStyle = COLORS.wall;
    ctx.fillRect(x, y, T, T);
    // 高光顶边
    ctx.fillStyle = COLORS.wallTop;
    ctx.fillRect(x, y, T, 6);
    // 右阴影
    ctx.fillStyle = 'rgba(0,0,0,0.2)';
    ctx.fillRect(x + T - 5, y + 6, 5, T - 6);
    // 砖块纹理
    ctx.strokeStyle = 'rgba(0,0,0,0.3)';
    ctx.lineWidth = 1;
    const half = T / 2;
    ctx.beginPath();
    ctx.moveTo(x, y + half); ctx.lineTo(x + T, y + half);
    ctx.moveTo(x + T/4, y); ctx.lineTo(x + T/4, y + half);
    ctx.moveTo(x + 3*T/4, y + half); ctx.lineTo(x + 3*T/4, y + T);
    ctx.stroke();
  }

  _drawGoal(ctx, x, y, T) {
    const cx = x + T / 2, cy = y + T / 2, r = T * 0.18;
    ctx.beginPath();
    ctx.arc(cx, cy, r, 0, Math.PI * 2);
    ctx.fillStyle = COLORS.goal;
    ctx.fill();
    // 外圆环
    ctx.beginPath();
    ctx.arc(cx, cy, T * 0.3, 0, Math.PI * 2);
    ctx.strokeStyle = COLORS.goal;
    ctx.lineWidth = 2;
    ctx.globalAlpha = 0.4;
    ctx.stroke();
    ctx.globalAlpha = 1;
  }

  _drawBox(ctx, x, y, T, done) {
    const pad = 5, r = 8;
    const bx = x + pad, by = y + pad, bw = T - pad*2, bh = T - pad*2;
    const color = done ? COLORS.boxDone : COLORS.box;

    // 阴影
    ctx.fillStyle = COLORS.shadow;
    ctx.beginPath();
    this._roundRect(ctx, bx + 3, by + 4, bw, bh, r);
    ctx.fill();

    // 主体
    ctx.fillStyle = color;
    ctx.beginPath();
    this._roundRect(ctx, bx, by, bw, bh, r);
    ctx.fill();

    // 高光
    ctx.fillStyle = 'rgba(255,255,255,0.18)';
    ctx.beginPath();
    this._roundRect(ctx, bx, by, bw, bh * 0.45, r);
    ctx.fill();

    // 图标
    ctx.fillStyle = done ? '#fff' : '#5d3a00';
    ctx.font = `bold ${T * 0.38}px sans-serif`;
    ctx.textAlign = 'center';
    ctx.textBaseline = 'middle';
    ctx.fillText(done ? '✓' : '📦', x + T / 2, y + T / 2);
  }

  _drawPlayer(ctx, x, y, T) {
    const cx = x + T / 2, cy = y + T / 2;

    // 身体阴影
    ctx.fillStyle = COLORS.shadow;
    ctx.beginPath();
    ctx.ellipse(cx + 2, cy + T * 0.28 + 3, T * 0.22, T * 0.12, 0, 0, Math.PI * 2);
    ctx.fill();

    // 身体
    ctx.fillStyle = COLORS.player;
    ctx.beginPath();
    ctx.ellipse(cx, cy + T * 0.1, T * 0.2, T * 0.28, 0, 0, Math.PI * 2);
    ctx.fill();

    // 头
    const headR = T * 0.18;
    ctx.fillStyle = '#ffd6a5';
    ctx.beginPath();
    ctx.arc(cx, cy - T * 0.15, headR, 0, Math.PI * 2);
    ctx.fill();

    // 眼睛
    ctx.fillStyle = '#333';
    ctx.beginPath();
    ctx.arc(cx - 3, cy - T * 0.17, 2, 0, Math.PI * 2);
    ctx.arc(cx + 3, cy - T * 0.17, 2, 0, Math.PI * 2);
    ctx.fill();
  }

  _roundRect(ctx, x, y, w, h, r) {
    ctx.moveTo(x + r, y);
    ctx.lineTo(x + w - r, y);
    ctx.quadraticCurveTo(x + w, y, x + w, y + r);
    ctx.lineTo(x + w, y + h - r);
    ctx.quadraticCurveTo(x + w, y + h, x + w - r, y + h);
    ctx.lineTo(x + r, y + h);
    ctx.quadraticCurveTo(x, y + h, x, y + h - r);
    ctx.lineTo(x, y + r);
    ctx.quadraticCurveTo(x, y, x + r, y);
    ctx.closePath();
  }
}

// ─── 启动 ───────────────────────────────────────────────────────────────────
window.addEventListener('DOMContentLoaded', () => new Sokoban());
window.addEventListener('resize', () => {
  // 简单处理：重绘
  if (window._sokoban) window._sokoban._resizeCanvas();
});
