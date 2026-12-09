import { zodResolver } from '@hookform/resolvers/zod'
import { motion } from 'framer-motion'
import { ArrowRight, Eye, EyeOff, Leaf, LockKeyhole, Mail, Sparkles, UserRound } from 'lucide-react'
import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { Link, useNavigate } from 'react-router-dom'
import { z } from 'zod'
import { authApi } from '../api/authApi'
import { errorMessage } from '../api/client'
import { useAuth } from '../auth/AuthProvider'

const authSchema = z.object({ username: z.string().min(1, 'Enter your username'), password: z.string().min(1, 'Enter your password'), email: z.union([z.literal(''), z.email('Enter a valid email')]).optional() })

export function AuthPage({ mode }: { mode: 'login' | 'register' }) {
  const isRegister = mode === 'register'
  const [showPassword, setShowPassword] = useState(false)
  const [serverError, setServerError] = useState('')
  const [busy, setBusy] = useState(false)
  const { signIn } = useAuth()
  const navigate = useNavigate()
  const form = useForm<{ username: string; password: string; email?: string }>({ resolver: zodResolver(authSchema), defaultValues: { username: '', password: '', email: '' } })
  const submit = form.handleSubmit(async (values) => {
    setBusy(true); setServerError('')
    try {
      if (isRegister) {
        if (values.password.length < 6) { form.setError('password', { message: 'Use at least 6 characters' }); return }
        if (!values.email) { form.setError('email', { message: 'Email is required' }); return }
        await authApi.register({ username: values.username, email: values.email, password: values.password })
        navigate('/login', { replace: true, state: { notice: 'Account created. Sign in to start tracking.' } })
      } else {
        const response = await authApi.login({ username: values.username, password: values.password })
        signIn(response.token); navigate('/', { replace: true })
      }
    } catch (error) { setServerError(errorMessage(error, isRegister ? 'We could not create your account.' : 'Those credentials did not work. Try again.')) }
    finally { setBusy(false) }
  })

  return <main className="auth-screen">
    <div className="auth-grain" />
    <div className="auth-top"><Link to="/login" className="brand"><span className="brand-mark"><Leaf size={17} /></span><span>expense<span className="brand-light">tracker</span></span></Link><span className="auth-top-note">A little more clarity, every day <span className="status-dot" /></span></div>
    <div className="auth-layout">
      <motion.section className="auth-story" initial={{ opacity: 0, y: 14 }} animate={{ opacity: 1, y: 0 }} transition={{ duration: .6 }}>
        <div className="story-tag"><span className="tag-dot" /> YOUR MONEY, IN CONTEXT</div>
        <h1>Spend with<br /><em>intention.</em></h1>
        <p className="story-copy">A calmer way to see the small decisions adding up to your bigger picture.</p>
        <div className="visual-card" aria-label="Abstract spending chart illustration">
          <div className="visual-card-top"><span>Monthly rhythm</span><span className="visual-period">THIS YEAR <ArrowRight size={12} /></span></div>
          <div className="chart-legend"><span><i className="legend-mint" />Your spending</span><span className="chart-total">₹ 24,680</span></div>
          <div className="mini-chart"><div className="chart-grid"><i /><i /><i /></div><svg viewBox="0 0 560 170" preserveAspectRatio="none" role="img" aria-label="Illustrative spending curve"><defs><linearGradient id="fill" x1="0" x2="0" y1="0" y2="1"><stop offset="0" stopColor="#a7d7ad" stopOpacity=".24"/><stop offset="1" stopColor="#a7d7ad" stopOpacity="0"/></linearGradient></defs><path d="M0 130 C35 125 38 70 84 84 S135 139 176 108 S230 45 271 72 S327 129 365 91 S415 47 448 62 S514 110 560 26 V170 H0 Z" fill="url(#fill)"/><path d="M0 130 C35 125 38 70 84 84 S135 139 176 108 S230 45 271 72 S327 129 365 91 S415 47 448 62 S514 110 560 26" fill="none" stroke="#b4dfb6" strokeWidth="2.5" vectorEffect="non-scaling-stroke"/></svg></div>
          <div className="chart-months"><span>JAN</span><span>MAR</span><span>MAY</span><span>JUL</span><span>SEP</span><span>DEC</span></div>
          <div className="visual-footer"><span className="tiny-orbit"><Sparkles size={12} /></span><span>Patterns made visible. Progress made possible.</span></div>
        </div>
        <div className="auth-quote">“Small choices become a life. Make them count.” <span>— James Clear</span></div>
      </motion.section>

      <motion.section className="auth-card" initial={{ opacity: 0, y: 12 }} animate={{ opacity: 1, y: 0 }} transition={{ duration: .5, delay: .1 }}>
        <div className="auth-card-orb" />
        <div className="card-kicker">{isRegister ? 'START FRESH' : 'YOUR FINANCIAL SPACE'}</div>
        <h2>{isRegister ? 'Create your account' : 'Welcome back'}<span>.</span></h2>
        <p className="auth-subtitle">{isRegister ? 'A clearer picture starts with one small step.' : 'Pick up where your money story left off.'}</p>
        {serverError && <div className="form-alert" role="alert">{serverError}</div>}
        {form.formState.errors.root?.message && <div className="form-alert" role="alert">{form.formState.errors.root.message}</div>}
        <form onSubmit={submit} className="auth-form" noValidate>
          <label>Username<div className="input-wrap"><UserRound size={17} /><input autoComplete="username" placeholder="Your username" {...form.register('username')} /></div>{form.formState.errors.username && <small>{form.formState.errors.username.message}</small>}</label>
          {isRegister && <label>Email address<div className="input-wrap"><Mail size={17} /><input type="email" autoComplete="email" placeholder="you@example.com" {...form.register('email')} /></div>{form.formState.errors.email && <small>{form.formState.errors.email.message}</small>}</label>}
          <label>Password<div className="input-wrap"><LockKeyhole size={17} /><input type={showPassword ? 'text' : 'password'} autoComplete={isRegister ? 'new-password' : 'current-password'} placeholder={isRegister ? 'At least 6 characters' : 'Your password'} {...form.register('password')} /><button className="password-toggle" type="button" aria-label={showPassword ? 'Hide password' : 'Show password'} onClick={() => setShowPassword((v) => !v)}>{showPassword ? <EyeOff size={16} /> : <Eye size={16} />}</button></div>{form.formState.errors.password && <small>{form.formState.errors.password.message}</small>}</label>
          <button className="button auth-submit" disabled={busy}>{busy ? <span className="button-spinner" /> : isRegister ? 'Create account' : 'Sign in'} {!busy && <ArrowRight size={16} />}</button>
        </form>
        <div className="auth-switch">{isRegister ? 'Already have an account?' : 'New around here?'} <Link to={isRegister ? '/login' : '/register'}>{isRegister ? 'Sign in' : 'Create an account'}</Link></div>
        <div className="auth-security"><LockKeyhole size={13} /> Your account is protected with secure token authentication</div>
      </motion.section>
    </div>
    <footer className="auth-footer"><span>© {new Date().getFullYear()} ExpenseTracker</span><span>Made for mindful money</span></footer>
  </main>
}
