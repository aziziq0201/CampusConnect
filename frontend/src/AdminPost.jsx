import { useState } from 'react'

const empty = { title: '', company: '', location: '', stipend: '', lastDate: '' }

export default function AdminPost() {
  const [form, setForm] = useState(empty)
  const [message, setMessage] = useState('')

  async function handleSubmit(e) {
    e.preventDefault()
    const res = await fetch('/api/opportunities', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ ...form, stipend: form.stipend || null }),
    })
    setMessage(await res.text())
    if (res.ok) setForm(empty)
  }

  function field(name, label, type = 'text', required = true) {
    return (
      <input type={type} placeholder={label} title={label} value={form[name]}
        required={required}
        onChange={(e) => setForm({ ...form, [name]: e.target.value })} />
    )
  }

  return (
    <form onSubmit={handleSubmit}>
      <h1>Post an opening</h1>
      {field('title', 'Title')}
      {field('company', 'Company')}
      {field('location', 'Location', 'text', false)}
      {field('stipend', 'Stipend', 'number', false)}
      {field('lastDate', 'Last date', 'date')}
      <button type="submit">Post</button>
      <p>{message}</p>
    </form>
  )
}
