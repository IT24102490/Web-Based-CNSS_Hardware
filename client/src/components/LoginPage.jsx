import { useState } from 'react'

function LoginPage({ onLogin }) {
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [isSubmitting, setIsSubmitting] = useState(false)

  const submitLogin = async (event) => {
    event.preventDefault()
    setError('')
    setIsSubmitting(true)

    try {
      await onLogin(username, password)
    } catch (loginError) {
      setError(loginError.message)
    } finally {
      setIsSubmitting(false)
    }
  }

  return (
    <main className="login-page">
      <section className="login-shell">
        <div className="login-visual">
          <div className="login-grid-pattern" />
          <div className="login-visual-content">
            <div className="login-brand light">
              <span className="brand-mark">C</span>
              <div><strong>CNSS</strong><small>Workers &amp; Hardware</small></div>
            </div>
            <div className="login-visual-copy">
              <p className="eyebrow lime-eyebrow">DIGITAL OPERATIONS SYSTEM</p>
              <h1>Built for the work<br />behind every project.</h1>
              {/* <p>ected workspace for customer orders, fabrication, delivery, and installation.</p> */}
            </div>
            <div className="login-branch-strip">
              <span className="status-dot" />
              <span><small>Connected branches</small><strong>Homagama <i /> Kotte</strong></span>
            </div>
          </div>
          <div className="login-visual-footer"><span>CNSS OPERATIONS HUB</span><span>EST. 2026</span></div>
        </div>

        <div className="login-form-panel">
          <div className="login-form-content">
            <div className="login-mobile-brand login-brand">
              <span className="brand-mark">C</span>
              <div><strong>CNSS</strong><small>Workers &amp; Hardware</small></div>
            </div>
            <p className="eyebrow">SECURE STAFF ACCESS</p>
            <h2>Welcome back.</h2>
            <p className="muted">Sign in to continue to your operations workspace.</p>
            <form onSubmit={submitLogin}>
              <label>Username<input value={username} onChange={(event) => setUsername(event.target.value)} required placeholder="Enter your username" autoComplete="username" /></label>
              <label>Password<input type="password" value={password} onChange={(event) => setPassword(event.target.value)} required placeholder="Enter your password" autoComplete="current-password" /></label>
              {error && <p className="login-error">{error}</p>}
              <button className="button primary login-button" disabled={isSubmitting}>{isSubmitting ? 'Signing in...' : 'Sign in to workspace'}<span>{'->'}</span></button>
            </form>
            <p className="login-hint">Your access is managed by the CNSS administrator.</p>
          </div>
          <div className="login-form-footer"><span>Private staff workspace</span><span>Need access? Contact your administrator.</span></div>
        </div>
      </section>
    </main>
  )
}

export default LoginPage
