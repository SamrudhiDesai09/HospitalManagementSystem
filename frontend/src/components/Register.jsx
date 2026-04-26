import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { authAPI } from '../api.js';

function Register() {
  const [user, setUser] = useState({
    username: '',
    password: '',
    email: '',
    role: 'PATIENT',
    name: '',
    age: '',
    gender: '',
    contact: '',
    address: '',
    specialization: '',
    availability: true
  });
  const [message, setMessage] = useState('');
  const navigate = useNavigate();

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      const payload = {
        username: user.username,
        password: user.password,
        email: user.email,
        role: user.role,
        name: user.name
      };

      if (user.role === 'PATIENT') {
        payload.age = user.age ? Number(user.age) : 0;
        payload.gender = user.gender;
        payload.contact = user.contact;
        payload.address = user.address;
      }

      if (user.role === 'DOCTOR') {
        payload.specialization = user.specialization;
        payload.availability = user.availability;
      }

      await authAPI.register(payload);
      setMessage('Registration successful! Please login.');
      setTimeout(() => navigate('/login'), 2000);
    } catch (error) {
      setMessage(error.response?.data || 'Registration failed');
    }
  };

  return (
    <div className="auth-container">
      <div className="card">
        <h2>Register</h2>
        {message && <div className="message">{message}</div>}
        <form onSubmit={handleSubmit}>
          <label>
            Username
            <input
              type="text"
              value={user.username}
              onChange={(e) => setUser({ ...user, username: e.target.value })}
              required
            />
          </label>
          <label>
            Email
            <input
              type="email"
              value={user.email}
              onChange={(e) => setUser({ ...user, email: e.target.value })}
              required
            />
          </label>
          <label>
            Password
            <input
              type="password"
              value={user.password}
              onChange={(e) => setUser({ ...user, password: e.target.value })}
              required
            />
          </label>
          <label>
            Full Name
            <input
              type="text"
              value={user.name}
              onChange={(e) => setUser({ ...user, name: e.target.value })}
              required
            />
          </label>
          <label>
            Role
            <select
              value={user.role}
              onChange={(e) => setUser({ ...user, role: e.target.value })}
            >
              <option value="PATIENT">Patient</option>
              <option value="DOCTOR">Doctor</option>
              <option value="ADMIN">Admin</option>
            </select>
          </label>
          {user.role === 'PATIENT' && (
            <>
              <label>
                Age
                <input
                  type="number"
                  value={user.age}
                  onChange={(e) => setUser({ ...user, age: e.target.value })}
                  required
                />
              </label>
              <label>
                Gender
                <input
                  type="text"
                  value={user.gender}
                  onChange={(e) => setUser({ ...user, gender: e.target.value })}
                  required
                />
              </label>
              <label>
                Contact
                <input
                  type="text"
                  value={user.contact}
                  onChange={(e) => setUser({ ...user, contact: e.target.value })}
                  required
                />
              </label>
              <label>
                Address
                <input
                  type="text"
                  value={user.address}
                  onChange={(e) => setUser({ ...user, address: e.target.value })}
                  required
                />
              </label>
            </>
          )}
          {user.role === 'DOCTOR' && (
            <>
              <label>
                Specialization
                <input
                  type="text"
                  value={user.specialization}
                  onChange={(e) => setUser({ ...user, specialization: e.target.value })}
                  required
                />
              </label>
              <label>
                <input
                  type="checkbox"
                  checked={user.availability}
                  onChange={(e) => setUser({ ...user, availability: e.target.checked })}
                />
                Available for appointments
              </label>
            </>
          )}
          <button type="submit">Register</button>
        </form>
        <p>Already have an account? <Link to="/login">Login</Link></p>
      </div>
    </div>
  );
}

export default Register;