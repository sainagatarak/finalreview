import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { useTheme } from '../context/ThemeContext';
import { registerUser } from '../api';
import './Auth.css';

export default function Signup() {
    const { login } = useAuth();
    const { isDarkMode, toggleTheme } = useTheme();
    const navigate = useNavigate();
    const [form, setForm] = useState({ name: '', email: '', password: '', confirmPassword: '', role: 'student' });
    const [error, setError] = useState('');
    const [success, setSuccess] = useState('');
    const [loading, setLoading] = useState(false);

    const handleChange = (e) => { setForm({ ...form, [e.target.name]: e.target.value }); setError(''); setSuccess(''); };

    const handleSubmit = async (e) => {
        e.preventDefault();
        if (form.password !== form.confirmPassword) { setError('Passwords do not match.'); return; }
        if (form.password.length < 6) { setError('Password must be at least 6 characters.'); return; }

        setLoading(true); setError(''); setSuccess('');
        try {
            const role = form.role === 'professional' ? 'ADMIN' : 'STUDENT';
            const data = await registerUser(form.name, form.email, form.password, role);

            if (data.status === 'PENDING') {
                // Student registered but pending approval
                setSuccess('✅ Registration successful! Your account is pending admin approval. You will be notified once approved.');
            } else if (data.token) {
                // Admin or auto-approved: login directly
                login(data);
                navigate('/');
            } else {
                setError(data.message || 'Registration failed. Please try again.');
            }
        } catch (err) {
            setError('Registration failed. Email may already be in use.');
        }
        setLoading(false);
    };

    return (
        <div className="auth-page">
            <button className="theme-toggle btn btn-secondary btn-sm" onClick={toggleTheme} style={{ position: 'absolute', top: '1.5rem', right: '1.5rem', borderRadius: '50%', padding: '0.5rem', width: '36px', height: '36px', display: 'flex', alignItems: 'center', justifyContent: 'center', zIndex: 100 }} aria-label="Toggle theme">
                {isDarkMode ? '🌙' : '☀️'}
            </button>
            <div className="auth-container animate-fade-in-up">
                <div className="auth-branding auth-branding-signup">
                    <div className="auth-brand-content">
                        <Link to="/" className="auth-logo"><span className="brand-icon">🧭</span><span>Career<span className="text-gradient">Path</span></span></Link>
                        <h1 className="auth-brand-title">Start Your<br />Journey</h1>
                        <p className="auth-brand-desc">Join thousands of students who have discovered their dream career path through expert guidance.</p>
                        <div className="auth-features">
                            <div className="auth-feature"><span className="auth-feature-icon">🎯</span><div><h4>Explore Career Paths</h4><p>Browse curated paths across 6+ industries</p></div></div>
                            <div className="auth-feature"><span className="auth-feature-icon">👩‍💼</span><div><h4>Expert Counselors</h4><p>Connect with industry professionals</p></div></div>
                            <div className="auth-feature"><span className="auth-feature-icon">📚</span><div><h4>Free Resources</h4><p>Articles, guides, and videos to upskill</p></div></div>
                        </div>
                    </div>
                    <div className="auth-orb auth-orb-1"></div>
                    <div className="auth-orb auth-orb-2"></div>
                </div>

                <div className="auth-form-section">
                    <div className="auth-form-wrapper">
                        <h2 className="auth-form-title">Create Account</h2>
                        <p className="auth-form-subtitle">Fill in your details to get started</p>

                        {error && <div className="auth-error">{error}</div>}
                        {success && <div style={{ background: 'rgba(16,185,129,0.15)', border: '1px solid rgba(16,185,129,0.4)', color: '#10b981', padding: '1rem', borderRadius: '0.75rem', marginBottom: '1rem', fontSize: '0.9rem', lineHeight: '1.5' }}>{success}</div>}

                        {!success ? (
                            <form className="auth-form" onSubmit={handleSubmit}>
                                <div className="form-group">
                                    <label className="form-label">Full Name</label>
                                    <div className="auth-input-wrapper"><span className="auth-input-icon">👤</span><input type="text" name="name" className="form-input auth-input" placeholder="Enter your full name" value={form.name} onChange={handleChange} required /></div>
                                </div>
                                <div className="form-group">
                                    <label className="form-label">Email Address</label>
                                    <div className="auth-input-wrapper"><span className="auth-input-icon">✉️</span><input type="email" name="email" className="form-input auth-input" placeholder="you@example.com" value={form.email} onChange={handleChange} required /></div>
                                </div>
                                <div className="form-row-auth">
                                    <div className="form-group">
                                        <label className="form-label">Password</label>
                                        <div className="auth-input-wrapper"><span className="auth-input-icon">🔒</span><input type="password" name="password" className="form-input auth-input" placeholder="Min 6 characters" value={form.password} onChange={handleChange} required /></div>
                                    </div>
                                    <div className="form-group">
                                        <label className="form-label">Confirm Password</label>
                                        <div className="auth-input-wrapper"><span className="auth-input-icon">🔒</span><input type="password" name="confirmPassword" className="form-input auth-input" placeholder="Repeat password" value={form.confirmPassword} onChange={handleChange} required /></div>
                                    </div>
                                </div>
                                <div className="form-group">
                                    <label className="form-label">I am a...</label>
                                    <div className="auth-role-select">
                                        <button type="button" className={`auth-role-btn ${form.role === 'student' ? 'active' : ''}`} onClick={() => setForm({ ...form, role: 'student' })}>🎓 Student</button>
                                        <button type="button" className={`auth-role-btn ${form.role === 'professional' ? 'active' : ''}`} onClick={() => setForm({ ...form, role: 'professional' })}>💼 Admin</button>
                                    </div>
                                </div>
                                <label className="auth-checkbox"><input type="checkbox" required /><span>I agree to the <a href="#" className="auth-link">Terms</a> and <a href="#" className="auth-link">Privacy Policy</a></span></label>
                                <button type="submit" className="btn btn-gradient auth-submit" disabled={loading}>{loading ? <span className="auth-spinner"></span> : 'Create Account →'}</button>
                            </form>
                        ) : (
                            <div style={{ textAlign: 'center', padding: '1rem 0' }}>
                                <div style={{ fontSize: '3rem', marginBottom: '1rem' }}>⏳</div>
                                <p style={{ opacity: 0.7 }}>You can try logging in once your account is approved by an admin.</p>
                                <Link to="/login" className="btn btn-gradient" style={{ marginTop: '1rem', display: 'inline-block' }}>Go to Login →</Link>
                            </div>
                        )}

                        {!success && (
                            <p className="auth-footer-text">Already have an account? <Link to="/login" className="auth-link">Sign In</Link></p>
                        )}
                    </div>
                </div>
            </div>
        </div>
    );
}
