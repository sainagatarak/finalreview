const API_BASE = 'http://localhost:8080/api';

function getToken() {
    return localStorage.getItem('token');
}

function authHeaders() {
    const token = getToken();
    return token ? { 'Authorization': `Bearer ${token}`, 'Content-Type': 'application/json' } : { 'Content-Type': 'application/json' };
}

// ========== Auth ==========

export async function registerUser(name, email, password, role = 'STUDENT') {
    const res = await fetch(`${API_BASE}/auth/register`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ name, email, password, role }),
    });
    return res.json();
}

export async function loginUser(email, password) {
    const res = await fetch(`${API_BASE}/auth/login`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ email, password }),
    });
    return res.json();
}

export async function verifyOtp(email, otp) {
    const res = await fetch(`${API_BASE}/auth/verify-otp`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ email, otp }),
    });
    return res.json();
}

export async function forgotPassword(email) {
    const res = await fetch(`${API_BASE}/auth/forgot-password`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ email }),
    });
    return res.json();
}

export async function resetPassword(email, otp, newPassword) {
    const res = await fetch(`${API_BASE}/auth/reset-password`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ email, otp, newPassword }),
    });
    return res.json();
}

// ========== Assessment ==========

export async function getQuestions() {
    const res = await fetch(`${API_BASE}/assessment/questions`, { headers: authHeaders() });
    return res.json();
}

export async function createQuestion(data) {
    const res = await fetch(`${API_BASE}/assessment/questions`, {
        method: 'POST',
        headers: authHeaders(),
        body: JSON.stringify(data),
    });
    return res.json();
}

export async function deleteQuestion(id) {
    const res = await fetch(`${API_BASE}/assessment/questions/${id}`, {
        method: 'DELETE',
        headers: authHeaders(),
    });
    return res.json();
}

export async function submitAssessment(answers) {
    const res = await fetch(`${API_BASE}/assessment/submit`, {
        method: 'POST',
        headers: authHeaders(),
        body: JSON.stringify({ answers }),
    });
    return res.json();
}

export async function getMyResults() {
    const res = await fetch(`${API_BASE}/assessment/results`, { headers: authHeaders() });
    return res.json();
}

// ========== Admin ==========

export async function getAdminStats() {
    const res = await fetch(`${API_BASE}/admin/stats`, { headers: authHeaders() });
    return res.json();
}

export async function getAllStudents() {
    const res = await fetch(`${API_BASE}/admin/students`, { headers: authHeaders() });
    return res.json();
}

export async function deleteStudent(id) {
    const res = await fetch(`${API_BASE}/admin/students/${id}`, {
        method: 'DELETE',
        headers: authHeaders(),
    });
    return res.json();
}

export async function getPendingUsers() {
    const res = await fetch(`${API_BASE}/admin/pending`, { headers: authHeaders() });
    return res.json();
}

export async function approveUser(id) {
    const res = await fetch(`${API_BASE}/admin/users/${id}/approve`, {
        method: 'PATCH',
        headers: authHeaders(),
    });
    return res.json();
}

export async function rejectUser(id) {
    const res = await fetch(`${API_BASE}/admin/users/${id}/reject`, {
        method: 'PATCH',
        headers: authHeaders(),
    });
    return res.json();
}

// ========== Mentorship ==========

export async function assignMentor(studentId) {
    const res = await fetch(`${API_BASE}/mentorship/assign/${studentId}`, {
        method: 'POST',
        headers: authHeaders(),
    });
    return res.json();
}

export async function getMyStudents() {
    const res = await fetch(`${API_BASE}/mentorship/my-students`, { headers: authHeaders() });
    return res.json();
}

export async function sendTask(assignmentId, title, description, link) {
    const res = await fetch(`${API_BASE}/mentorship/tasks/${assignmentId}`, {
        method: 'POST',
        headers: authHeaders(),
        body: JSON.stringify({ title, description, link }),
    });
    return res.json();
}

export async function getTasks(assignmentId) {
    const res = await fetch(`${API_BASE}/mentorship/tasks/${assignmentId}`, { headers: authHeaders() });
    return res.json();
}

export async function completeTask(taskId) {
    const res = await fetch(`${API_BASE}/mentorship/tasks/${taskId}/complete`, {
        method: 'PUT',
        headers: authHeaders(),
    });
    return res.json();
}
