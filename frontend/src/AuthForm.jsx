import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { api } from './api.js'

export default function AuthForm({ mode }) {
  const isSignup = mode === 'signup'
  const navigate = useNavigate()
  const [form, setForm] = useState({ name: '', email: '', password: '' })
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  const change = (e) => setForm({ ...form, [e.target.name]: e.target.value })

  async function submit(e) {
    e.preventDefault()
    setError('')
    setLoading(true)
    try {
      if (isSignup) {
        await api('/api/auth/signup', { method: 'POST', body: form })
        navigate('/login')
      } else {
        const { token } = await api('/api/auth/login', { method: 'POST', body: form })
        localStorage.setItem('token', token)
        navigate('/dashboard')
      }
    } catch (err) {
      setError(err.message)
    } finally {
      setLoading(false)
    }
  }

  return (
    <form className="card" onSubmit={submit}>
      <h1>{isSignup ? 'Sign up' : 'Log in'}</h1>
      {isSignup && (
        <input name="name" placeholder="Name" value={form.name} onChange={change} required />
      )}
      <input name="email" type="email" placeholder="Email" value={form.email} onChange={change} required />
      <input name="password" type="password" placeholder="Password" value={form.password}
             onChange={change} required minLength={isSignup ? 8 : undefined} />
      {error && <p className="error">{error}</p>}
      <button disabled={loading}>
        {loading ? 'Please wait...' : isSignup ? 'Create account' : 'Log in'}
      </button>
      <p>
        {isSignup
          ? <>Have an account? <Link to="/login">Log in</Link></>
          : <>New here? <Link to="/signup">Sign up</Link></>}
      </p>
    </form>
  )
}