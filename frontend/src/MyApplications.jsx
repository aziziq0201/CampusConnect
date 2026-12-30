import { useEffect, useState } from 'react'

export default function MyApplications() {
  const [applications, setApplications] = useState([])

  useEffect(() => {
    fetch('/api/my-applications')
      .then((res) => (res.ok ? res.json() : []))
      .then(setApplications)
  }, [])

  return (
    <div>
      <h1>My applications</h1>
      {applications.length === 0 && <p>No applications to show.</p>}
      {applications.map((a) => (
        <div key={a.id}>
          <h3>{a.title}</h3>
          <p>{a.company} | {a.status} | Applied on {a.applied_on}</p>
        </div>
      ))}
    </div>
  )
}
