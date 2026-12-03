// Renders history and benchmark tables.
const cell = (text, cls) => {
  const td = document.createElement('td');
  td.textContent = text;
  if (cls) td.className = cls;
  return td;
};

export function renderHistory(tbody, sessions) {
  tbody.replaceChildren();
  for (const s of sessions) {
    const tr = document.createElement('tr');
    tr.append(
      cell(s.id), cell(new Date(s.createdAt).toLocaleString()), cell(s.solver), cell(s.status),
      cell(s.solved ? s.solutionLength : '-'), cell(s.nodesExpanded.toLocaleString()), cell(s.timeMs),
      cell(s.scramble || '(custom)', 'wrap'),
    );
    tbody.appendChild(tr);
  }
}

export function renderBenchmarks(tbody, runs) {
  const groups = new Map();
  for (const r of runs) {
    const key = `${r.solver}|${r.scrambleDepth}`;
    if (!groups.has(key)) groups.set(key, []);
    groups.get(key).push(r);
  }
  const avg = (xs) => (xs.length ? xs.reduce((a, b) => a + b, 0) / xs.length : null);
  const fmt = (v, d = 1) => (v === null ? '-' : v.toLocaleString(undefined, { maximumFractionDigits: d }));
  const keys = [...groups.keys()].sort((a, b) => {
    const [sa, da] = a.split('|'), [sb, db] = b.split('|');
    return Number(da) - Number(db) || sa.localeCompare(sb);
  });
  tbody.replaceChildren();
  for (const key of keys) {
    const rows = groups.get(key);
    const solved = rows.filter((r) => r.solved);
    const tr = document.createElement('tr');
    tr.append(
      cell(rows[0].solver), cell(rows[0].scrambleDepth), cell(rows.length),
      cell(`${solved.length}/${rows.length}`),
      cell(fmt(avg(solved.map((r) => r.solutionLength)))),
      cell(fmt(avg(solved.map((r) => r.nodesExpanded)), 0)),
      cell(fmt(avg(solved.map((r) => r.timeMs)))),
    );
    tbody.appendChild(tr);
  }
}
