// Draws the 54-sticker state as a 2D net. Purely presentational.
const FACES = 'URFDLB';
const COLORS = { U: '#ffffff', R: '#d62828', F: '#2a9d3a', D: '#ffd400', L: '#ff7f11', B: '#1d4ed8' };
// top-left cell (column, row) of each face in the 12 x 9 net
const ORIGIN = { U: [3, 0], L: [0, 3], F: [3, 3], R: [6, 3], B: [9, 3], D: [3, 6] };

export function createCubeView(container) {
  const cells = [];
  for (let f = 0; f < 6; f++) {
    const face = FACES[f];
    for (let r = 0; r < 3; r++) {
      for (let c = 0; c < 3; c++) {
        const el = document.createElement('div');
        el.className = 'sticker';
        el.style.gridColumn = ORIGIN[face][0] + c + 1;
        el.style.gridRow = ORIGIN[face][1] + r + 1;
        if (r === 1 && c === 1) el.textContent = face;
        container.appendChild(el);
        cells.push(el);
      }
    }
  }
  let first = true;
  return {
    render(state) {
      cells.forEach((el, i) => {
        const letter = state[i];
        if (el.dataset.letter === letter) return;
        el.dataset.letter = letter;
        el.style.backgroundColor = COLORS[letter];
        if (!first) {
          el.classList.add('flash');
          setTimeout(() => el.classList.remove('flash'), 180);
        }
      });
      first = false;
    },
  };
}
