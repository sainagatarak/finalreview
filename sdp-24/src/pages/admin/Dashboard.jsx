import { useState, useEffect } from 'react';
import StatCard from '../../components/StatCard';
import { getAdminStats, getAllStudents } from '../../api';
import { engagementStats } from '../../data';
import './Dashboard.css';

export default function Dashboard() {
    const [stats, setStats] = useState(null);
    const [students, setStudents] = useState([]);
    const [loading, setLoading] = useState(true);

    // Static data for charts (kept from data.js)
    const chartData = engagementStats;

    useEffect(() => {
        async function fetchData() {
            try {
                const [statsData, studentsData] = await Promise.all([
                    getAdminStats(),
                    getAllStudents()
                ]);
                setStats(statsData);
                setStudents(Array.isArray(studentsData) ? studentsData : []);
            } catch (err) {
                console.error('Failed to fetch admin data:', err);
            }
            setLoading(false);
        }
        fetchData();
    }, []);

    const maxActivity = Math.max(...chartData.monthlyActivity.map((m) => m.users));

    return (
        <div className="page">
            <div className="container">
                <div className="page-header animate-fade-in-up">
                    <h1 className="section-title">
                        Admin <span className="text-gradient">Dashboard</span>
                    </h1>
                    <p className="section-subtitle">
                        Overview of platform engagement, user activity, and session statistics.
                    </p>
                </div>

                {/* Stat Cards — real data from backend */}
                <div className="grid-4 dashboard-stats animate-fade-in-up stagger-1">
                    <StatCard icon="👥" value={loading ? '...' : (stats?.totalUsers || 0).toLocaleString()} label="Total Users" trend="+12%" color="blue" />
                    <StatCard icon="🎓" value={loading ? '...' : (stats?.totalStudents || 0).toLocaleString()} label="Students" trend="+8%" color="purple" />
                    <StatCard icon="❓" value={loading ? '...' : (stats?.totalQuestions || 0).toLocaleString()} label="Questions" trend="+5%" color="emerald" />
                    <StatCard icon="📝" value={loading ? '...' : (stats?.totalAssessmentsTaken || 0).toLocaleString()} label="Assessments" color="amber" />
                </div>

                <div className="dashboard-grid">
                    {/* Activity Chart */}
                    <div className="glass-card animate-fade-in-up stagger-2">
                        <h3 className="dashboard-card-title">📊 Monthly Activity</h3>
                        <div className="chart">
                            {chartData.monthlyActivity.map((m) => (
                                <div key={m.month} className="chart-bar-group">
                                    <div className="chart-bars">
                                        <div
                                            className="chart-bar chart-bar-users"
                                            style={{ height: `${(m.users / maxActivity) * 100}%` }}
                                        >
                                            <span className="chart-bar-tooltip">{m.users}</span>
                                        </div>
                                        <div
                                            className="chart-bar chart-bar-sessions"
                                            style={{ height: `${(m.sessions / maxActivity) * 100}%` }}
                                        >
                                            <span className="chart-bar-tooltip">{m.sessions}</span>
                                        </div>
                                    </div>
                                    <span className="chart-label">{m.month}</span>
                                </div>
                            ))}
                        </div>
                        <div className="chart-legend">
                            <span className="legend-item"><span className="legend-dot legend-users"></span> Users</span>
                            <span className="legend-item"><span className="legend-dot legend-sessions"></span> Sessions</span>
                        </div>
                    </div>

                    {/* Top Categories */}
                    <div className="glass-card animate-fade-in-up stagger-3">
                        <h3 className="dashboard-card-title">🏆 Top Categories</h3>
                        <div className="category-list">
                            {chartData.topCategories.map((cat) => (
                                <div key={cat.name} className="category-item">
                                    <div className="category-info">
                                        <span className="category-name">{cat.name}</span>
                                        <span className="category-percent">{cat.percentage}%</span>
                                    </div>
                                    <div className="category-bar-bg">
                                        <div
                                            className="category-bar-fill"
                                            style={{ width: `${cat.percentage}%` }}
                                        />
                                    </div>
                                </div>
                            ))}
                        </div>
                    </div>
                </div>

                {/* Students List — real data from backend */}
                <div className="section animate-fade-in-up stagger-4">
                    <h3 className="dashboard-card-title">🎓 Registered Students</h3>
                    {loading ? (
                        <div style={{ textAlign: 'center', padding: '2rem' }}>Loading...</div>
                    ) : students.length === 0 ? (
                        <div className="glass-card" style={{ textAlign: 'center', padding: '2rem' }}>
                            No students registered yet.
                        </div>
                    ) : (
                        <div className="table-wrapper">
                            <table className="table">
                                <thead>
                                    <tr>
                                        <th>ID</th>
                                        <th>Name</th>
                                        <th>Email</th>
                                        <th>Role</th>
                                        <th>Registered</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    {students.map((student) => (
                                        <tr key={student.id}>
                                            <td>{student.id}</td>
                                            <td>{student.name}</td>
                                            <td>{student.email}</td>
                                            <td>
                                                <span className="badge badge-blue">{student.role}</span>
                                            </td>
                                            <td>{student.createdAt ? new Date(student.createdAt).toLocaleDateString() : 'N/A'}</td>
                                        </tr>
                                    ))}
                                </tbody>
                            </table>
                        </div>
                    )}
                </div>
            </div>
        </div>
    );
}
