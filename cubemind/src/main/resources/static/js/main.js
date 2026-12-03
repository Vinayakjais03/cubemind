import { api } from './api.js';
import { createCubeView } from './cubeView.js';
import { renderHistory, renderBenchmarks } from './tables.js';

const $ = (id) => document.getElementById(id);
const FACES = 'URFDLB';
const view = createCubeView($('net'));

let state = null;       // 54-char facelet string, owned by the backend engine
let moveLog = [];       // moves applied since the cube was last solved/reset
let solution = null;    // last solution (array of moves) for playback
let queue = Promise.resolve();

const setResult = (html, isError = false) => {
  const el = $('result');
  el.textContent = html;
  el.className = 'result ' + (isError ? 'err' : '');
};
const fail = (e) => setResult(e.message || String(e), true);
const enqueue = (fn) => { queue = queue.then(fn).catch(fail); return queue; };
const sleep = (ms) => new Promise((r) => setTimeout(r, ms));

function show(newState) {
  state = newState;
  view.render(state);
  $('moveLog').textContent = moveLog.length ? moveLog.join(' ') : '(none)';
}

async function turn(move) {
  const r = await api.apply(state, move);
  moveLog.push(move);
  solution = null;
  $('btnPlay').disabled = true;
  show(r.state);
}

// ---- move buttons + keyboard
const movesEl = $('moves');
for (const face of FACES) {
  for (const suffix of ['', "'", '2']) {
    const b = document.createElement('button');
    b.className = 'move';
    b.textContent = face + suffix;
    b.addEventListener('click', () => enqueue(() => turn(face + suffix)));
    movesEl.appendChild(b);
  }
}
document.addEventListener('keydown', (e) => {
  if (e.ctrlKey || e.metaKey || e.altKey) return;
  if (['INPUT', 'SELECT', 'TEXTAREA'].includes(e.target.tagName)) return;
  const face = e.key.toUpperCase();
  if (face.length !== 1 || !FACES.includes(face)) return;
  enqueue(() => turn(face + (e.shiftKey ? "'" : '')));
});

// ---- scramble / reset
$('btnScramble').addEventListener('click', () => enqueue(async () => {
  const r = await api.scramble(Number($('scrambleLen').value));
  moveLog = r.moves.split(' ');
  solution = null;
  $('btnPlay').disabled = true;
  show(r.state);
  setResult('Scrambled with: ' + r.moves);
}));
$('btnReset').addEventListener('click', () => enqueue(async () => {
  const r = await api.solved();
  moveLog = [];
  solution = null;
  $('btnPlay').disabled = true;
  show(r.state);
  setResult('Cube reset.');
}));

// ---- solve + playback
$('btnSolve').addEventListener('click', () => enqueue(async () => {
  $('btnSolve').disabled = true;
  setResult('Solving... (IDA* builds its corner table the first time it is used)');
  try {
    const s = await api.solve({
      state,
      scramble: moveLog.join(' '),
      solver: $('solver').value,
      maxDepth: Number($('maxDepth').value),
      timeoutMs: Number($('timeout').value) * 1000,
    });
    const stats = `${s.solver}: ${s.status} in ${s.timeMs} ms, ${s.nodesExpanded.toLocaleString()} nodes`;
    if (s.solved) {
      solution = s.solution ? s.solution.split(' ') : [];
      $('btnPlay').disabled = solution.length === 0;
      setResult(`${stats}\nSolution (${s.solutionLength} moves): ${s.solution || '(already solved)'}`);
    } else {
      solution = null;
      $('btnPlay').disabled = true;
      setResult(`${stats}. No solution found within the limits.`);
    }
    await refreshHistory();
  } finally {
    $('btnSolve').disabled = false;
  }
}));
$('result').style.whiteSpace = 'pre-wrap';

$('btnPlay').addEventListener('click', () => enqueue(async () => {
  if (!solution) return;
  const moves = solution;
  $('btnPlay').disabled = true;
  for (const m of moves) {
    await sleep(450);
    await turn(m);
  }
  setResult('Playback finished.');
}));

// ---- history + benchmarks
async function refreshHistory() {
  renderHistory(document.querySelector('#history tbody'), await api.sessions());
}
async function refreshBenchmarks() {
  renderBenchmarks(document.querySelector('#bench tbody'), await api.benchmarks());
}
$('btnRefreshHistory').addEventListener('click', () => refreshHistory().catch(fail));

$('btnBench').addEventListener('click', async () => {
  const solvers = [...document.querySelectorAll('.bsolver:checked')].map((c) => c.value);
  const btn = $('btnBench');
  btn.disabled = true;
  $('benchMsg').textContent = 'Running benchmark... this can take a while (it runs on the server).';
  try {
    const rows = await api.runBenchmark({
      solvers,
      depth: Number($('bDepth').value),
      count: Number($('bCount').value),
      timeoutMs: Number($('bTimeout').value) * 1000,
    });
    $('benchMsg').textContent = `Saved ${rows.length} runs to MySQL (batch ${rows[0]?.batchId ?? '-'}).`;
    await refreshBenchmarks();
  } catch (e) {
    $('benchMsg').textContent = e.message;
    $('benchMsg').className = 'err small';
  } finally {
    btn.disabled = false;
  }
});

// ---- startup
(async () => {
  try {
    const r = await api.solved();
    show(r.state);
    await Promise.all([refreshHistory(), refreshBenchmarks()]);
    const poll = async () => {
      const s = await api.status();
      $('status').textContent = s.pdbReady ? 'IDA* heuristic ready' : 'building IDA* heuristic table...';
      if (!s.pdbReady) setTimeout(() => poll().catch(() => {}), 2000);
    };
    poll();
  } catch (e) {
    fail(e);
  }
})();
