async function request(path = '', { method = 'GET', body, signal } = {}) {
  const response = await fetch('/subscriber' + path, {
    method,
    signal,
    ...(body === undefined ? {} : {
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(body),
    }),
  });

  if (!response.ok) {
    const error = new Error('HTTP ' + response.status);
    try {
      error.serverMessage = (await response.json()).message;
    } catch {
    }
    throw error;
  }

  if (method !== 'DELETE') {
    return response.json();
  }
}

export const listSubscribers = (signal) => request('/all', { signal });
export const searchSubscribers = (field, value, signal) =>
  request('/search?' + field + '=' + encodeURIComponent(value), { signal });