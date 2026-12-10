import { useState } from 'react'

export default function NoteForm({
  editingNote,
  tags,
  saving,
  error,
  onSave,
  onCancel,
}) {
  // App remounts this form with a key when the edited note changes, so
  // initialising from props here is enough to prefill the fields.
  const [title, setTitle] = useState(editingNote?.title ?? '')
  const [content, setContent] = useState(editingNote?.content ?? '')
  // Pre-select the tags already linked to the note being edited.
  const [tagIds, setTagIds] = useState(
    () => editingNote?.tags?.map((tag) => tag.id) ?? [],
  )

  function toggleTag(id) {
    setTagIds((current) =>
      current.includes(id)
        ? current.filter((tagId) => tagId !== id)
        : [...current, id],
    )
  }

  async function handleSubmit(event) {
    event.preventDefault()
    const saved = await onSave({
      title: title.trim(),
      content: content.trim(),
      tagIds,
    })
    if (saved) {
      setTitle('')
      setContent('')
      setTagIds([])
    }
  }

  return (
    <form className="card note-form" onSubmit={handleSubmit}>
      <h2>{editingNote ? 'Edit note' : 'New note'}</h2>

      <label className="field">
        <span>Title</span>
        <input
          type="text"
          value={title}
          onChange={(event) => setTitle(event.target.value)}
          placeholder="e.g. System design notes"
          required
          maxLength={120}
        />
      </label>

      <label className="field">
        <span>Content</span>
        <textarea
          value={content}
          onChange={(event) => setContent(event.target.value)}
          placeholder="Write the idea down before it disappears..."
          rows={5}
          required
        />
      </label>

      {tags.length > 0 && (
        <div className="field">
          <span>{editingNote ? 'Tags for this note' : 'Tags'}</span>
          <div className="tag-picker">
            {tags.map((tag) => (
              <button
                key={tag.id}
                type="button"
                className={`chip ${tagIds.includes(tag.id) ? 'selected' : ''}`}
                onClick={() => toggleTag(tag.id)}
              >
                {tag.name}
              </button>
            ))}
          </div>
        </div>
      )}

      {error && <p className="alert error">{error}</p>}

      <div className="form-actions">
        <button type="submit" className="button primary" disabled={saving}>
          {saving ? 'Saving...' : editingNote ? 'Update note' : 'Save note'}
        </button>
        {editingNote && (
          <button
            type="button"
            className="button ghost"
            onClick={onCancel}
            disabled={saving}
          >
            Cancel
          </button>
        )}
      </div>
    </form>
  )
}
