// In development requests go through the Vite proxy (see vite.config.js), which
// forwards /api/* to the Spring Boot server at http://localhost:8080.
// In production (Vercel), VITE_API_BASE_URL must point straight at the deployed API.

const configuredBaseUrl = import.meta.env.VITE_API_BASE_URL?.trim()
const BASE_URL = configuredBaseUrl
  ? configuredBaseUrl.replace(/\/+$/, '')
  : import.meta.env.DEV
    ? '/api'
    : null

async function request(path, options = {}) {
  if (!BASE_URL) {
    throw new Error(
      'Backend API is not configured. Add VITE_API_BASE_URL in Vercel → Project Settings → Environment Variables, then redeploy.',
    )
  }

  const response = await fetch(`${BASE_URL}${path}`, {
    ...options,
    headers: {
      'Content-Type': 'application/json',
      ...options.headers,
    },
  })

  if (response.status === 204) {
    return null
  }

  const text = await response.text()
  const contentType = response.headers.get('content-type') ?? ''
  const isJson = contentType.toLowerCase().includes('json')
  let data = null

  if (text) {
    if (isJson) {
      try {
        data = JSON.parse(text)
      } catch {
        throw new Error('The backend returned invalid JSON. Check the API URL and backend deployment logs.')
      }
    } else {
      data = text
    }
  }

  if (response.ok && text && !isJson) {
    throw new Error(
      'The API returned a non-JSON page. Check that VITE_API_BASE_URL points to your Spring Boot backend, not the Vercel frontend.',
    )
  }

  if (!response.ok) {
    const message =
      typeof data === 'string' && data.trim()
        ? data
        : `Request failed with status ${response.status}`

    // Keep the HTTP status on the error so callers can react to 409/400.
    const error = new Error(message)
    error.status = response.status
    throw error
  }

  return data
}

export function getHealth() {
  return request('/')
}

export function listNotes({ page = 0, size = 6, sort = 'id,desc' } = {}) {
  const params = new URLSearchParams({ page, size, sort })
  return request(`/notes?${params}`)
}

export function searchNotes(keyword) {
  const params = new URLSearchParams({ keyword })
  return request(`/notes/search?${params}`)
}

export function createNote({ title, content, tagIds }) {
  return request('/notes', {
    method: 'POST',
    body: JSON.stringify({ title, content, tagIds }),
  })
}

export function updateNote(id, { title, content, tagIds }) {
  return request(`/notes/${id}`, {
    method: 'PUT',
    body: JSON.stringify({ title, content, tagIds }),
  })
}

export function deleteNote(id) {
  return request(`/notes/${id}`, { method: 'DELETE' })
}

export function createTag(name) {
  return request('/tags', {
    method: 'POST',
    body: JSON.stringify({ name }),
  })
}

export function listTags() {
  return request('/tags')
}
