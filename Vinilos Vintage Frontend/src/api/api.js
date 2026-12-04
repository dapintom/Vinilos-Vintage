export const BASE = 'http://localhost:8080';
export async function api(path, method = 'GET', body) {
  const r = await fetch(BASE + '/api/' + path, {
    method,
    credentials: 'include',
    headers: {
      'Content-Type': 'application/json'
    },
    ...(body === undefined ? {} : {
      body: JSON.stringify(body)
    })
  });
  if (!r.ok) {
    const e = await r.json().catch(() => ({}));
    throw Error(e.mensaje || e.message || `Error ${r.status}`);
  }
  return r.status === 204 ? null : await r.text().then(t => t ? JSON.parse(t) : null);
}
