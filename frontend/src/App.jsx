import { useState } from 'react'
import Openings from './Openings.jsx'
import MyApplications from './MyApplications.jsx'
import AdminPost from './AdminPost.jsx'

export default function App() {
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [message, setMessage] = useState('')
  const [role, setRole] = useState('')
  const [page, setPage] = useState('openings')

  async function handleLogin(e) {
    e.preventDefault()
    const res = await fetch('/api/login', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ email, password }),
    })
    const text = await res.text()
    if (res.ok) {
      setRole(text)
      setPassword('')
      setMessage('')
    } else {
      setMessage(res.status === 401 ? text : 'Something went wrong')
    }
  }

  async function logout() {
    await fetch('/api/logout', { method: 'POST' })
    setRole('')
    setPage('openings')
  }

  if (role === 'admin') {
    return (
      <div>
        <button onClick={logout}>Logout</button>
        <AdminPost />
      </div>
    )
  }

  if (role === 'student') {
    return (
      <div>
        <button onClick={() => setPage('openings')}>Openings</button>
        <button onClick={() => setPage('applications')}>My applications</button>
        <button onClick={logout}>Logout</button>
        {page === 'openings' ? <Openings /> : <MyApplications />}
      </div>
    )
  }

  return (
    <form onSubmit={handleLogin}>
      <h1>CampusConnect</h1>
      <input type="email" placeholder="Email" value={email}
        onChange={(e) => setEmail(e.target.value)} required />
      <input type="password" placeholder="Password" value={password}
        onChange={(e) => setPassword(e.target.value)} required />
      <button type="submit">Log in</button>
      <p>{message}</p>
    </form>
  )
}
