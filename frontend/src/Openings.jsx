import { useEffect, useState } from 'react'

export default function Openings() {
  const [openings, setOpenings] = useState([])
  const [search, setSearch] = useState('')

  useEffect(() => {
    fetch('/api/opportunities?q=' + encodeURIComponent(search))
      .then((res) => (res.ok ? res.json() : []))
      .then(setOpenings)
  }, [search])

  return (
    <div>
      <h1>Openings</h1>
      <input placeholder="Search" value={search}
        onChange={(e) => setSearch(e.target.value)} />
      {openings.map((o) => (
        <div key={o.id}>
          <h3>{o.title}</h3>
          <p>{o.company}, {o.location} | ₹{o.stipend} | Last date: {o.last_date}</p>
        </div>
      ))}
    </div>
  )
}