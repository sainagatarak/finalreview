import { createContext, useContext, useState, useEffect } from 'react';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
    const [isLoggedIn, setIsLoggedIn] = useState(false);
    const [user, setUser] = useState({ name: 'Guest', email: '', avatar: '👤' });
    const [role, setRole] = useState('user');
    const [userStatus, setUserStatus] = useState(null); // PENDING, APPROVED, REJECTED

    // On mount, restore session from localStorage
    useEffect(() => {
        const token = localStorage.getItem('token');
        const savedUser = localStorage.getItem('user');
        if (token && savedUser) {
            try {
                const parsed = JSON.parse(savedUser);
                setUser({ name: parsed.name || 'User', email: parsed.email || '', avatar: '👤' });
                setRole(parsed.role === 'ADMIN' ? 'admin' : 'user');
                setUserStatus(parsed.status || 'APPROVED');
                setIsLoggedIn(true);
            } catch (e) {
                localStorage.removeItem('token');
                localStorage.removeItem('user');
            }
        }
    }, []);

    const login = (userData) => {
        // Save token and user to localStorage
        if (userData.token) {
            localStorage.setItem('token', userData.token);
        }
        const userInfo = {
            name: userData.name || 'User',
            email: userData.email || '',
            role: userData.role || 'STUDENT',
            status: userData.status || 'APPROVED',
            userId: userData.userId,
        };
        localStorage.setItem('user', JSON.stringify(userInfo));

        setUser({ name: userInfo.name, email: userInfo.email, avatar: '👤' });
        setRole(userInfo.role === 'ADMIN' ? 'admin' : 'user');
        setUserStatus(userInfo.status);
        setIsLoggedIn(true);
    };

    const logout = () => {
        localStorage.removeItem('token');
        localStorage.removeItem('user');
        setUser({ name: 'Guest', email: '', avatar: '👤' });
        setIsLoggedIn(false);
        setRole('user');
        setUserStatus(null);
    };

    const toggleRole = () => {
        setRole((prev) => (prev === 'user' ? 'admin' : 'user'));
    };

    const isAdmin = role === 'admin';
    const isApproved = userStatus === 'APPROVED';
    const isPending = userStatus === 'PENDING';
    const isRejected = userStatus === 'REJECTED';

    return (
        <AuthContext.Provider value={{ role, user, isAdmin, isLoggedIn, isApproved, isPending, isRejected, userStatus, toggleRole, login, logout }}>
            {children}
        </AuthContext.Provider>
    );
}

export function useAuth() {
    const context = useContext(AuthContext);
    if (!context) {
        throw new Error('useAuth must be used within an AuthProvider');
    }
    return context;
}
