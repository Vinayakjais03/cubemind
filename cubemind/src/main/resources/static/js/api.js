// All communication with the Java backend. No cube logic lives in the browser.
async function request(method, url, body) {
  const res = await fetch(url, {
    method,
    headers: { 'Content-Type': 'application/json' },
    body: body === undefined ? undefined : JSON.stringify(body),
  });
  const data = await res.json().catch(() => ({}));
  if (!res.ok) throw new Error(data.error || `HTTP ${res.status}`);
  return data;
}

export const api = {
  solved: () => request('GET', '/api/cube/solved'),
  apply: (state, moves) => request('POST', '/api/cube/apply', { state, moves }),
  scramble: (length) => request('POST', '/api/cube/scramble', { length }),
  solve: (payload) => request('POST', '/api/solve', payload),
  sessions: () => request('GET', '/api/sessions'),
  status: () => request('GET', '/api/status'),
  runBenchmark: (payload) => request('POST', '/api/benchmarks', payload),
  benchmarks: () => request('GET', '/api/benchmarks'),
};
