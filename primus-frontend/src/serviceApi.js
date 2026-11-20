export const API = '/api'
export async function api(path, options = {}) {
  const csrfCookie = document.cookie.split('; ').find(cookie => cookie.startsWith('XSRF-TOKEN='))
  const csrfHeaders = csrfCookie ? { 'X-XSRF-TOKEN': decodeURIComponent(csrfCookie.slice(11)) } : {}
  const response = await fetch(API + path, { ...options, headers: { 'Content-Type': 'application/json', ...csrfHeaders, ...options.headers }, signal: options.signal || AbortSignal.timeout(15000) })
  if (!response.ok) throw new Error(response.status === 404 ? 'Request token not found. Please check it and try again.' : `Request failed (${response.status}). Check the details and try again.`)
  return response.json()
}
