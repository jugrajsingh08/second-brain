
import { useCallback, useEffect, useState } from 'react'
import {
  createNote,
  createTag,
  deleteNote,
  getHealth,
  listNotes,
  listTags,
  searchNotes,
  updateNote,
} from './api'

import NoteForm from './components/NoteForm'
import TagPanel from './components/TagPanel'
import './App.css'

const PAGE_SIZE = 6

// Production is always a read-only public demo. Local development stays writable.
const readOnlyDemo = import.meta.env.PROD || import.meta.env.VITE_DEMO_READ_ONLY === 'true'

const SORT_OPTIONS = [
  { value: 'id,desc', label: 'Newest first' },
  { value: 'id,asc', label: 'Oldest first' },
  { value: 'title,asc', label: 'Title A-Z' },
  { value: 'title,desc', label: 'Title Z-A' },
]

export default function App() {
  const [health, setHealth] = useState(null)
  const [healthError, setHealthError] = useState('')

  const [keyword, setKeyword] = useState('')
  const [activeKeyword, setActiveKeyword] = useState('')
  const [sort, setSort] = useState('id,desc')
  const [page, setPage] = useState(0)

  const [pageData, setPageData] = useState(null)
  const [searchResults, setSearchResults] = useState(null)
  const [loading, setLoading] = useState(true)
  const [listError, setListError] = useState('')
  const [reloadToken, setReloadToken] = useState(0)

  const [editingNote, setEditingNote] = useState(null)
  const [saveError, setSaveError] = useState('')
  const [saving, setSaving] = useState(false)

  const [tags, setTags] = useState([])
  const [tagError, setTagError] = useState('')

  // Refresh notes after create, update or delete
  const refresh = useCallback(() => {
    setReloadToken((token) => token + 1)
  }, [])

  // Check backend health
  useEffect(() => {
    let cancelled = false

    getHealth()
      .then((data) => {
        if (!cancelled) {
          setHealth(data)
          setHealthError('')
        }
      })
      .catch((error) => {
        if (!cancelled) {
          setHealth(null)
          setHealthError(error.message)
        }
      })

    return () => {
      cancelled = true
    }
  }, [reloadToken])

  // NEW: Load existing tags automatically from the backend
  useEffect(() => {
    let cancelled = false

    async function loadTags() {
      try {
        const data = await listTags()

        if (!cancelled) {
          setTags(data)
          setTagError('')
        }
      } catch (error) {
        if (!cancelled) {
          setTagError(error.message)
        }
      }
    }

    loadTags()

    return () => {
      cancelled = true
    }
  }, [])

  // Load notes or search results
  useEffect(() => {
    let cancelled = false

    async function loadNotes() {
      setLoading(true)
      setListError('')

      try {
        if (activeKeyword) {
          const results = await searchNotes(activeKeyword)

          if (!cancelled) {
            setSearchResults(results)
            setPageData(null)
          }
        } else {
          const data = await listNotes({
            page,
            size: PAGE_SIZE,
            sort,
          })

          if (!cancelled) {
            setPageData(data)
            setSearchResults(null)
          }
        }
      } catch (error) {
        if (!cancelled) {
          setListError(error.message)
        }
      } finally {
        if (!cancelled) {
          setLoading(false)
        }
      }
    }

    loadNotes()

    return () => {
      cancelled = true
    }
  }, [page, sort, activeKeyword, reloadToken])

  // Search notes
  function handleSearch(event) {
    event.preventDefault()

    const trimmed = keyword.trim()

    setPage(0)
    setActiveKeyword(trimmed)
    setSearchResults(null)
    setPageData(null)
  }

  // Clear search
  function clearSearch() {
    setKeyword('')
    setActiveKeyword('')
    setPage(0)
  }

  // Change sorting
  function handleSortChange(event) {
    setSort(event.target.value)
    setPage(0)
  }

  // Create or update a note
  async function handleSave(values) {
    setSaving(true)
    setSaveError('')

    try {
      if (editingNote) {
        await updateNote(editingNote.id, {
          title: values.title,
          content: values.content,
          tagIds: values.tagIds,
        })
      } else {
        await createNote(values)
      }

      setEditingNote(null)
      refresh()

      return true
    } catch (error) {
      setSaveError(error.message)
      return false
    } finally {
      setSaving(false)
    }
  }

  // Delete a note
  async function handleDelete(note) {
    const confirmed = window.confirm(
      `Delete "${note.title}"?`
    )

    if (!confirmed) {
      return
    }

    setListError('')

    try {
      await deleteNote(note.id)

      if (editingNote?.id === note.id) {
        setEditingNote(null)
      }

      refresh()
    } catch (error) {
      setListError(error.message)
    }
  }

  // Edit a note
  function handleEdit(note) {
    setSaveError('')
    setEditingNote(note)
  }

  // Create a tag
  async function handleCreateTag(name) {
    setTagError('')

    try {
      const created = await createTag(name)

      // Update the list immediately, without a page refresh.
      setTags((current) => [...current, created])

      return true
    } catch (error) {
      if (error.status === 409) {
        setTagError('Tag already exists.')
      } else if (error.status === 400) {
        setTagError(error.message || 'Tag name is not valid.')
      } else {
        setTagError(error.message || 'Could not save the tag.')
      }

      return false
    }
  }

  const notes = searchResults ?? pageData?.content ?? []
  const totalPages = pageData?.totalPages ?? 0

  return (
    <div className="app">
      <header className="app-header">
        <div>
          <p className="eyebrow">
            Personal Knowledge Operating System
          </p>
          <h1>Second Brain</h1>
        </div>

        <div className="health">
          {health ? (
            <>
              <span
                className="dot online"
                aria-hidden="true"
              />
              <span>
                {health.status} · v{health.version}
              </span>
            </>
          ) : (
            <>
              <span
                className="dot offline"
                aria-hidden="true"
              />
              <span>
                {healthError
                  ? 'Backend unreachable'
                  : 'Checking...'}
              </span>
            </>
          )}
        </div>
      </header>

      {readOnlyDemo && (
        <aside className="demo-readonly-notice" role="status">
          <strong>Read-only demo</strong>
          <span>Explore sample notes, tags and search. Editing and deletion are disabled in this public preview.</span>
        </aside>
      )}

      <div className="layout">
        <main className="main">
          <section className="card toolbar">
            <form
              className="search"
              onSubmit={handleSearch}
            >
              <input
                type="search"
                value={keyword}
                onChange={(event) =>
                  setKeyword(event.target.value)
                }
                placeholder="Search notes by title or content"
                aria-label="Search notes by title"
              />

              <button
                type="submit"
                className="button primary"
              >
                Search
              </button>

              {activeKeyword && (
                <button
                  type="button"
                  className="button ghost"
                  onClick={clearSearch}
                >
                  Clear
                </button>
              )}
            </form>

            {!activeKeyword && (
              <label className="sort">
                <span>Sort</span>

                <select
                  value={sort}
                  onChange={handleSortChange}
                >
                  {SORT_OPTIONS.map((option) => (
                    <option
                      key={option.value}
                      value={option.value}
                    >
                      {option.label}
                    </option>
                  ))}
                </select>
              </label>
            )}
          </section>

          {activeKeyword && (
            <p className="muted results-note">
              Showing results for{' '}
              <strong>{activeKeyword}</strong>
            </p>
          )}

          {listError && (
            <p className="alert error">{listError}</p>
          )}

          {loading ? (
            <p className="muted">Loading notes...</p>
          ) : notes.length === 0 ? (
            <p className="empty">
              {activeKeyword
                ? 'No notes match that title.'
                : readOnlyDemo
                  ? 'No sample notes are available yet.'
                  : 'No notes yet. Write your first one below.'}
            </p>
          ) : (
            <ul className="note-grid">
              {notes.map((note) => (
                <li
                  key={note.id}
                  className="card note"
                >
                  <h3>{note.title}</h3>
                  <p>{note.content}</p>

                  {note.tags?.length > 0 && (
                    <div className="note-tags">
                      {note.tags.map((tag) => (
                        <span key={tag.id} className="chip">
                          {tag.name}
                        </span>
                      ))}
                    </div>
                  )}

                  {!readOnlyDemo && (
                    <div className="note-actions">
                      <button
                        type="button"
                        className="button ghost"
                        onClick={() => handleEdit(note)}
                      >
                        Edit
                      </button>

                      <button
                        type="button"
                        className="button danger"
                        onClick={() => handleDelete(note)}
                      >
                        Delete
                      </button>
                    </div>
                  )}
                </li>
              ))}
            </ul>
          )}

          {!activeKeyword &&
            pageData &&
            totalPages > 1 && (
              <nav
                className="pagination"
                aria-label="Pagination"
              >
                <button
                  type="button"
                  className="button ghost"
                  onClick={() =>
                    setPage((current) => current - 1)
                  }
                  disabled={pageData.first}
                >
                  Previous
                </button>

                <span>
                  Page {pageData.number + 1} of {totalPages}
                </span>

                <button
                  type="button"
                  className="button ghost"
                  onClick={() =>
                    setPage((current) => current + 1)
                  }
                  disabled={pageData.last}
                >
                  Next
                </button>
              </nav>
            )}

          {!readOnlyDemo && (
            <NoteForm
              key={editingNote?.id ?? 'new'}
              editingNote={editingNote}
              tags={tags}
              saving={saving}
              error={saveError}
              onSave={handleSave}
              onCancel={() => setEditingNote(null)}
            />
          )}
        </main>

        <TagPanel
          readOnly={readOnlyDemo}
          tags={tags}
          error={tagError}
          onCreate={handleCreateTag}
        />
      </div>
    </div>
  )
}
