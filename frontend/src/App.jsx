import { useState } from 'react'
import Openings from './Openings.jsx'

export default function App() {
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [message, setMessage] = useState('')
  const [loggedIn, setLoggedIn] = useState(false)

  async function handleLogin(e) {
    e.preventDefault()
    const res = await fetch('/api/login', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ email, password }),
    })
    setMessage(await res.text())
    if (res.ok) {
      setLoggedIn(true)
    }
  }

    if (loggedIn) return <Openings />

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