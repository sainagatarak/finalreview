import { useState, useEffect } from 'react';
import { getAllStudents, deleteStudent, assignMentor, getMyStudents, getPendingUsers, approveUser, rejectUser } from '../../api';
import './ManageConnections.css';

export default function ManageConnections() {
    const [students, setStudents] = useState([]);
    const [mentored, setMentored] = useState([]);
    const [pending, setPending] = useState([]);
    const [loading, setLoading] = useState(true);
    const [tab, setTab] = useState('pending');
    const [actionMsg, setActionMsg] = useState('');

    const fetchData = async () => {
        try {
            const [studentsData, mentoredData, pendingData] = await Promise.all([
                getAllStudents(), getMyStudents(), getPendingUsers()
            ]);
            setStudents(Array.isArray(studentsData) ? studentsData : []);
            setMentored(Array.isArray(mentoredData) ? mentoredData : []);
            setPending(Array.isArray(pendingData) ? pendingData : []);
        } catch (err) { console.error('Failed to fetch data:', err); }
        setLoading(false);
    };

    useEffect(() => { fetchData(); }, []);

    const showMsg = (msg) => { setActionMsg(msg); setTimeout(() => setActionMsg(''), 3000); };

    const handleApprove = async (id) => {
        try {
            await approveUser(id);
            showMsg('✅ User approved successfully!');
            fetchData(); // Re-fetch fresh data
        } catch (err) { showMsg('❌ Failed to approve user.'); }
    };

    const handleReject = async (id) => {
        if (!window.confirm('Are you sure you want to reject this user?')) return;
        try {
            await rejectUser(id);
            showMsg('❌ User rejected.');
            fetchData();
        } catch (err) { showMsg('Failed to reject user.'); }
    };

    const handleDeleteStudent = async (id) => {
        if (!window.confirm('Are you sure you want to delete this student?')) return;
        try {
            await deleteStudent(id);
            showMsg('Student deleted successfully!');
            fetchData();
        } catch (err) { showMsg('Failed to delete student.'); }
    };

    const handleAssignMentor = async (studentId) => {
        try {
            const res = await assignMentor(studentId);
            showMsg(res.message || 'Mentor assigned!');
            fetchData();
        } catch (err) { showMsg('Failed to assign mentor.'); }
    };

    const isMentored = (studentId) => mentored.some((m) => m.studentId === studentId);

    return (
        <div className="page">
            <div className="container">
                <div className="page-header animate-fade-in-up">
                    <h1 className="section-title">Manage <span className="text-gradient">Connections</span></h1>
                    <p className="section-subtitle">Approve new users, manage students, and assign mentors.</p>
                </div>

                {actionMsg && (
                    <div className="glass-card animate-fade-in-up" style={{ padding: '0.75rem 1.25rem', marginBottom: '1rem', background: actionMsg.includes('❌') ? 'rgba(239,68,68,0.15)' : 'rgba(16,185,129,0.15)', color: actionMsg.includes('❌') ? '#ef4444' : '#10b981', borderRadius: '0.5rem', textAlign: 'center', fontWeight: 600 }}>
                        {actionMsg}
                    </div>
                )}

                {/* Stats */}
                <div className="connection-stats animate-fade-in-up stagger-1">
                    <div className="glass-card connection-stat-card" onClick={() => setTab('pending')} style={{ cursor: 'pointer' }}>
                        <span className="connection-stat-value" style={{ color: 'var(--accent-amber)' }}>{pending.length}</span>
                        <span className="connection-stat-label">⏳ Pending</span>
                    </div>
                    <div className="glass-card connection-stat-card" onClick={() => setTab('students')} style={{ cursor: 'pointer' }}>
                        <span className="connection-stat-value">{students.length}</span>
                        <span className="connection-stat-label">🎓 Students</span>
                    </div>
                    <div className="glass-card connection-stat-card">
                        <span className="connection-stat-value" style={{ color: 'var(--accent-purple)' }}>{mentored.length}</span>
                        <span className="connection-stat-label">🤝 Mentored</span>
                    </div>
                </div>

                {/* Tab Switcher */}
                <div className="filter-bar animate-fade-in-up stagger-2">
                    <div className="filter-tags">
                        <button className={`filter-tag ${tab === 'pending' ? 'active' : ''}`} onClick={() => setTab('pending')}>
                            ⏳ Pending Approvals ({pending.length})
                        </button>
                        <button className={`filter-tag ${tab === 'students' ? 'active' : ''}`} onClick={() => setTab('students')}>
                            🎓 Students & Mentorship
                        </button>
                    </div>
                </div>

                {/* ========== PENDING APPROVALS TAB ========== */}
                {tab === 'pending' && (
                    <div className="animate-fade-in-up stagger-3">
                        {loading ? (
                            <div className="glass-card" style={{ textAlign: 'center', padding: '3rem' }}>Loading...</div>
                        ) : pending.length === 0 ? (
                            <div className="glass-card" style={{ textAlign: 'center', padding: '3rem' }}>
                                <div style={{ fontSize: '3rem', marginBottom: '1rem' }}>✅</div>
                                <h3 style={{ marginBottom: '0.5rem' }}>No Pending Approvals</h3>
                                <p style={{ opacity: 0.7 }}>All user requests have been processed.</p>
                            </div>
                        ) : (
                            <div className="table-wrapper">
                                <table className="table">
                                    <thead>
                                        <tr>
                                            <th>Name</th>
                                            <th>Email</th>
                                            <th>Role</th>
                                            <th>Registered</th>
                                            <th>Actions</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        {pending.map((user) => (
                                            <tr key={user.id}>
                                                <td><strong>{user.name}</strong></td>
                                                <td>{user.email}</td>
                                                <td><span className="badge badge-blue">{user.role}</span></td>
                                                <td>{user.createdAt ? new Date(user.createdAt).toLocaleDateString() : 'N/A'}</td>
                                                <td>
                                                    <div className="action-btns">
                                                        <button className="btn btn-success btn-sm" onClick={() => handleApprove(user.id)}>
                                                            ✅ Approve
                                                        </button>
                                                        <button className="btn btn-danger btn-sm" onClick={() => handleReject(user.id)}>
                                                            ❌ Reject
                                                        </button>
                                                    </div>
                                                </td>
                                            </tr>
                                        ))}
                                    </tbody>
                                </table>
                            </div>
                        )}
                    </div>
                )}

                {/* ========== STUDENTS TAB ========== */}
                {tab === 'students' && (
                    <div className="animate-fade-in-up stagger-3">
                        {loading ? (
                            <div className="glass-card" style={{ textAlign: 'center', padding: '3rem' }}>Loading...</div>
                        ) : students.length === 0 ? (
                            <div className="glass-card" style={{ textAlign: 'center', padding: '3rem' }}>
                                <div style={{ fontSize: '3rem', marginBottom: '1rem' }}>👥</div>
                                <h3>No students yet</h3>
                                <p style={{ opacity: 0.7 }}>Students will appear here after registering and being approved.</p>
                            </div>
                        ) : (
                            <div className="table-wrapper">
                                <table className="table">
                                    <thead>
                                        <tr>
                                            <th>Name</th>
                                            <th>Email</th>
                                            <th>Status</th>
                                            <th>Mentorship</th>
                                            <th>Actions</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        {students.map((student) => (
                                            <tr key={student.id}>
                                                <td><strong>{student.name}</strong></td>
                                                <td>{student.email}</td>
                                                <td>
                                                    <span className={`badge ${student.status === 'APPROVED' ? 'badge-emerald' : student.status === 'REJECTED' ? 'badge-red' : 'badge-amber'}`}>
                                                        {student.status || 'N/A'}
                                                    </span>
                                                </td>
                                                <td>
                                                    {isMentored(student.id) ? (
                                                        <span className="badge badge-emerald">✅ Mentored</span>
                                                    ) : (
                                                        <button className="btn btn-gradient btn-sm" onClick={() => handleAssignMentor(student.id)}>Assign Me</button>
                                                    )}
                                                </td>
                                                <td>
                                                    <button className="btn btn-danger btn-sm" onClick={() => handleDeleteStudent(student.id)}>Delete</button>
                                                </td>
                                            </tr>
                                        ))}
                                    </tbody>
                                </table>
                            </div>
                        )}
                    </div>
                )}
            </div>
        </div>
    );
}
