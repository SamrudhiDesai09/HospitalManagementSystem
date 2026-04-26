import { useEffect, useState } from 'react';
import { Routes, Route, Navigate, NavLink } from 'react-router-dom';
import Login from './components/Login.jsx';
import Register from './components/Register.jsx';
import Dashboard from './components/Dashboard.jsx';
import Patients from './components/Patients.jsx';
import Doctors from './components/Doctors.jsx';
import Appointments from './components/Appointments.jsx';
import Prescriptions from './components/Prescriptions.jsx';

function RequireRole({ user, allowedRoles, children }) {
  if (!allowedRoles.includes(user.role)) {
    return <Navigate to="/dashboard" replace />;
  }
  return children;
}

function App() {
  const [user, setUser] = useState(null);

  useEffect(() => {
    const token = localStorage.getItem('token');
    const role = localStorage.getItem('role');
    const username = localStorage.getItem('username');
    const userId = localStorage.getItem('userId');
    if (token && role) {
      setUser({ token, role, username, userId: userId ? Number(userId) : null });
    }
  }, []);

  const handleLogin = (userData) => {
    localStorage.setItem('token', userData.token);
    localStorage.setItem('role', userData.role);
    localStorage.setItem('username', userData.username || '');
    localStorage.setItem('userId', userData.userId?.toString() || '');
    setUser(userData);
  };

  const handleLogout = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('role');
    localStorage.removeItem('username');
    localStorage.removeItem('userId');
    setUser(null);
  };

  if (!user) {
    return (
      <Routes>
        <Route path="/login" element={<Login onLogin={handleLogin} />} />
        <Route path="/register" element={<Register />} />
        <Route path="*" element={<Navigate to="/login" />} />
      </Routes>
    );
  }

  return (
    <div className="app-shell">
      <header>
        <h1>Hospital Management System</h1>
        <button onClick={handleLogout} className="logout-btn">Logout</button>
      </header>
      <nav className="nav">
        <NavLink to="/dashboard">Dashboard</NavLink>
        {user.role === 'ADMIN' && <NavLink to="/patients">Patients</NavLink>}
        <NavLink to="/doctors">Doctors</NavLink>
        <NavLink to="/appointments">Appointments</NavLink>
        {(user.role === 'DOCTOR' || user.role === 'PATIENT' || user.role === 'ADMIN') && <NavLink to="/prescriptions">Prescriptions</NavLink>}
      </nav>
      <main>
        <Routes>
          <Route path="/dashboard" element={<Dashboard user={user} />} />
          <Route
            path="/patients"
            element={
              <RequireRole user={user} allowedRoles={['ADMIN']}>
                <Patients user={user} />
              </RequireRole>
            }
          />
          <Route path="/doctors" element={<Doctors user={user} />} />
          <Route path="/appointments" element={<Appointments user={user} />} />
          <Route
            path="/prescriptions"
            element={
              <RequireRole user={user} allowedRoles={['ADMIN', 'DOCTOR', 'PATIENT']}>
                <Prescriptions user={user} />
              </RequireRole>
            }
          />
          <Route path="*" element={<Navigate to="/dashboard" />} />
        </Routes>
      </main>
    </div>
  );
}

export default App;
