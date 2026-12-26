import { Routes, Route, Navigate } from 'react-router-dom'
import AuthForm from './AuthForm.jsx'
import Dashboard from './Dashboard.jsx'

export default function App() {
  return (
    <Routes>
      <Route path="/login" element={<AuthForm key="login" mode="login" />} />
      <Route path="/signup" element={<AuthForm key="signup" mode="signup" />} />
      <Route path="/dashboard" element={<Dashboard />} />
      <Route path="*" element={<Navigate to="/login" replace />} />
    </Routes>
  )
}