import { useRef, useState } from 'react'

export default function TagPanel({ tags, error, onCreate, readOnly = false }) {
  const [name, setName] = useState('')
  const [saving, setSaving] = useState(false)
  const [formError, setFormError] = useState('')
  // Guards against a second submit before React re-renders the disabled button.
  const inFlight = useRef(false)

  async function handleSubmit(event) {
    event.preventDefault()

    if (inFlight.current) {
      return
    }

    const trimmed = name.trim()
    if (!trimmed) {
      setFormError('Tag name cannot be empty.')
      return
    }

    setFormError('')
    inFlight.current = true
    setSaving(true)
    const saved = await onCreate(trimmed)
    inFlight.current = false
    setSaving(false)

    if (saved) {
      setName('')
    }
  }

  function handleChange(event) {
    setName(event.target.value)
    if (formError) {
      setFormError('')
    }
  }

  const message = formError || error

  return (
    <aside className="card tag-panel">
      <h2>Tags</h2>
      <p className="muted">
        {readOnly
          ? 'Browse the tags used by the sample notes.'
          : 'Tags are saved in the database and shared by all notes.'}
      </p>

      {!readOnly && (
        <form onSubmit={handleSubmit} className="tag-form">
        <input
          type="text"
          value={name}
          onChange={handleChange}
          placeholder="Tag name"
          maxLength={40}
          aria-label="Tag name"
        />
        <button type="submit" className="button primary" disabled={saving}>
          {saving ? 'Adding...' : 'Add'}
        </button>
        </form>
      )}

      {!readOnly && message && <p className="alert error">{message}</p>}

      {tags.length === 0 ? (
        <p className="muted">
          {readOnly ? 'No sample tags are available yet.' : 'No tags yet. Create one above to start tagging notes.'}
        </p>
      ) : (
        <ul className="tag-list">
          {tags.map((tag) => (
            <li key={tag.id}>
              <span className="chip">{tag.name}</span>
            </li>
          ))}
        </ul>
      )}
    </aside>
  )
}
