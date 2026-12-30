import { useEffect, useState } from 'react'

export default function Openings() {
  const [openings, setOpenings] = useState([])
  const [search, setSearch] = useState('')
  const [message, setMessage] = useState('')

  useEffect(() => {
    fetch('/api/opportunities?q=' + encodeURIComponent(search))
      .then((res) => (res.ok ? res.json() : []))
      .then(setOpenings)
  }, [search])

  async function apply(id) {
    const res = await fetch(`/api/opportunities/${id}/apply`, { method: 'POST' })
    setMessage(await res.text())
  }

  return (
    <div>
      <h1>Openings</h1>
      <p>{message}</p>
      <input placeholder="Search" value={search}
        onChange={(e) => setSearch(e.target.value)} />
      {openings.map((o) => (
        <div key={o.id}>
          <h3>{o.title}</h3>
          <p>{o.company}, {o.location} | ₹{o.stipend} | Last date: {o.last_date}</p>
          <button onClick={() => apply(o.id)}>Apply</button>
        </div>
      ))}
    </div>
  )
}
