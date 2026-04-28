import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { useTheme } from '../context/ThemeContext';
import { loginUser, verifyOtp } from '../api';
import './Auth.css';

export default function Login() {
    const { login } = useAuth();
    const { isDarkMode, toggleTheme } = useTheme();
    const navigate = useNavigate();
    const [form, setForm] = useState({ email: '', password: '' });
    const [error, setError] = useState('');
    const [info, setInfo] = useState('');
    const [loading, setLoading] = useState(false);
    const [otpStep, setOtpStep] = useState(false);
    const [otpValue, setOtpValue] = useState('');
    const [otpEmail, setOtpEmail] = useState('');

    const handleChange = (e) => { setForm({ ...form, [e.target.name]: e.target.value }); setError(''); setInfo(''); };

    const handleSubmit = async (e) => {
        e.preventDefault();
        setLoading(true); setError(''); setInfo('');
        try {
            const data = await loginUser(form.email, form.password);

            if (data.status === 'PENDING') {
                setInfo('⏳ ' + (data.message || 'Your account is pending admin approval. Please wait.'));
            } else if (data.status === 'REJECTED') {
                setError('❌ ' + (data.message || 'Your registration request was rejected by admin.'));
            } else if (data.otpRequired) {
                setOtpStep(true);
                setOtpEmail(data.email);
            } else if (data.token) {
                login(data);
                navigate(data.role === 'ADMIN' ? '/admin' : '/');
            } else {
                setError(data.message || 'Invalid email or password.');
            }
        } catch (err) {
            setError('Login failed. Please check your credentials.');
        }
        setLoading(false);
    };

    const handleOtpSubmit = async (e) => {
        e.preventDefault();
        setLoading(true); setError('');
        try {
            const data = await verifyOtp(otpEmail, otpValue);
            if (data.token) { login(data); navigate('/admin'); }
            else { setError(data.message || 'Invalid OTP.'); }
        } catch (err) { setError('OTP verification failed.'); }
        setLoading(false);
    };

    return (
        <div className="auth-page">
            <button className="theme-toggle btn btn-secondary btn-sm" onClick={toggleTheme} style={{ position: 'absolute', top: '1.5rem', right: '1.5rem', borderRadius: '50%', padding: '0.5rem', width: '36px', height: '36px', display: 'flex', alignItems: 'center', justifyContent: 'center', zIndex: 100 }} aria-label="Toggle theme">
                {isDarkMode ? '🌙' : '☀️'}
            </button>
            <div className="auth-container animate-fade-in-up">
                <div className="auth-branding">
                    <div className="auth-brand-content">
                        <Link to="/" className="auth-logo"><span className="brand-icon">🧭</span><span>Career<span className="text-gradient">Path</span></span></Link>
                        <h1 className="auth-brand-title">Welcome<br />Back</h1>
                        <p className="auth-brand-desc">Sign in to access your personalized career guidance, scheduled sessions, and resources.</p>
                        <div className="auth-brand-stats">
                            <div className="auth-brand-stat"><span className="auth-stat-value">2,800+</span><span className="auth-stat-label">Students</span></div>
                            <div className="auth-brand-stat"><span className="auth-stat-value">12</span><span className="auth-stat-label">Counselors</span></div>
                            <div className="auth-brand-stat"><span className="auth-stat-value">98%</span><span className="auth-stat-label">Satisfaction</span></div>
                        </div>
                    </div>
                    <div className="auth-orb auth-orb-1"></div>
                    <div className="auth-orb auth-orb-2"></div>
                </div>

                <div className="auth-form-section">
                    <div className="auth-form-wrapper">
                        <h2 className="auth-form-title">{otpStep ? 'Admin Verification' : 'Sign In'}</h2>
                        <p className="auth-form-subtitle">{otpStep ? 'Enter the OTP sent to your email' : 'Enter your credentials to continue'}</p>

                        {error && <div className="auth-error">{error}</div>}
                        {info && <div style={{ background: 'rgba(245,158,11,0.15)', border: '1px solid rgba(245,158,11,0.4)', color: '#f59e0b', padding: '1rem', borderRadius: '0.75rem', marginBottom: '1rem', fontSize: '0.9rem', lineHeight: '1.5' }}>{info}</div>}

                        {!otpStep ? (
                            <form className="auth-form" onSubmit={handleSubmit}>
                                <div className="form-group">
                                    <label className="form-label">Email Address</label>
                                    <div className="auth-input-wrapper"><span className="auth-input-icon">✉️</span><input type="email" name="email" className="form-input auth-input" placeholder="you@example.com" value={form.email} onChange={handleChange} required /></div>
                                </div>
                                <div className="form-group">
                                    <label className="form-label">Password</label>
                                    <div className="auth-input-wrapper"><span className="auth-input-icon">🔒</span><input type="password" name="password" className="form-input auth-input" placeholder="Enter your password" value={form.password} onChange={handleChange} required /></div>
                                </div>
                                <div className="auth-options">
                                    <label className="auth-checkbox"><input type="checkbox" /><span>Remember me</span></label>
                                    <a href="#" className="auth-link">Forgot password?</a>
                                </div>
                                <button type="submit" className="btn btn-gradient auth-submit" disabled={loading}>{loading ? <span className="auth-spinner"></span> : 'Sign In →'}</button>
                            </form>
                        ) : (
                            <form className="auth-form" onSubmit={handleOtpSubmit}>
                                <div className="form-group">
                                    <label className="form-label">OTP Code</label>
                                    <div className="auth-input-wrapper"><span className="auth-input-icon">🔑</span><input type="text" className="form-input auth-input" placeholder="Enter 6-digit OTP" value={otpValue} onChange={(e) => setOtpValue(e.target.value)} required maxLength={6} /></div>
                                </div>
                                <button type="submit" className="btn btn-gradient auth-submit" disabled={loading}>{loading ? <span className="auth-spinner"></span> : 'Verify OTP →'}</button>
                                <button type="button" className="btn btn-secondary" onClick={() => { setOtpStep(false); setError(''); }} style={{ marginTop: '0.5rem', width: '100%' }}>← Back to Login</button>
                            </form>
                        )}

                        {!otpStep && (
                            <>
                                <div className="auth-divider"><span>or continue with</span></div>
                                <div className="auth-social">
                                    <button className="btn btn-secondary auth-social-btn"><span>🔵</span> Google</button>
                                    <button className="btn btn-secondary auth-social-btn"><span>⚫</span> GitHub</button>
                                </div>
                                <p className="auth-footer-text">Don't have an account? <Link to="/signup" className="auth-link">Sign Up</Link></p>
                            </>
                        )}
                    </div>
                </div>
            </div>
        </div>
    );
}
