import { useEffect, useState } from 'react';
import { doctorAPI } from '../api.js';

function Doctors({ user }) {
  const isAdmin = user?.role === 'ADMIN';
  const [doctors, setDoctors] = useState([]);
  const [form, setForm] = useState({ name: '', specialization: '', availability: true });
  const [editing, setEditing] = useState(null);
  const [filter, setFilter] = useState('');
  const [message, setMessage] = useState('');

  useEffect(() => {
    loadDoctors();
  }, [filter]);

  const loadDoctors = async () => {
    try {
      const params = filter ? { specialization: filter } : {};
      const response = await doctorAPI.getDoctors(params);
      setDoctors(response.data);
    } catch (error) {
      setMessage('Failed to load doctors');
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      if (editing) {
        await doctorAPI.updateDoctor(editing, form);
        setEditing(null);
      } else {
        await doctorAPI.addDoctor(form);
      }
      setForm({ name: '', specialization: '', availability: true });
      loadDoctors();
      setMessage('Doctor saved successfully');
    } catch (error) {
      setMessage(error.response?.data || 'Failed to save doctor');
    }
  };

  const handleEdit = (doctor) => {
    setForm(doctor);
    setEditing(doctor.id);
  };

  const handleDelete = async (id) => {
    if (window.confirm('Delete doctor?')) {
      try {
        await doctorAPI.deleteDoctor(id);
        loadDoctors();
        setMessage('Doctor deleted');
      } catch (error) {
        setMessage(error.response?.data || 'Failed to delete doctor');
      }
    }
  };

  return (
    <div>
      <h2>Doctors</h2>
      {message && <div className="message">{message}</div>}
      <div className="filter-bar">
        <select value={filter} onChange={(e) => setFilter(e.target.value)}>
          <option value="">All Specializations</option>
          <option value="Cardiology">Cardiology</option>
          <option value="Orthopedics">Orthopedics</option>
          <option value="Pediatrics">Pediatrics</option>
          <option value="Neurology">Neurology</option>
          <option value="Dentist">Dentist</option>
          <option value="Endocrinologist">Endocrinologist</option>
        </select>
      </div>
      {isAdmin && (
        <form onSubmit={handleSubmit} className="form-grid">
          <input
            type="text"
            placeholder="Name"
            value={form.name}
            onChange={(e) => setForm({ ...form, name: e.target.value })}
            required
          />
          <input
            type="text"
            placeholder="Specialization"
            value={form.specialization}
            onChange={(e) => setForm({ ...form, specialization: e.target.value })}
            required
          />
          <label>
            <input
              type="checkbox"
              checked={form.availability}
              onChange={(e) => setForm({ ...form, availability: e.target.checked })}
            />
            Available
          </label>
          <button type="submit">{editing ? 'Update' : 'Add'} Doctor</button>
          {editing && <button type="button" onClick={() => { setEditing(null); setForm({ name: '', specialization: '', availability: true }); }}>Cancel</button>}
        </form>
      )}
      <table>
        <thead>
          <tr>
            <th>ID</th>
            <th>Name</th>
            <th>Specialization</th>
            <th>Availability</th>
            {isAdmin && <th>Actions</th>}
          </tr>
        </thead>
        <tbody>
          {doctors.map((doctor) => (
            <tr key={doctor.id}>
              <td>{doctor.id}</td>
              <td>{doctor.name}</td>
              <td>{doctor.specialization}</td>
              <td>{doctor.availability ? 'Yes' : 'No'}</td>
              {isAdmin && (
                <td>
                  <button onClick={() => handleEdit(doctor)}>Edit</button>
                  <button onClick={() => handleDelete(doctor.id)}>Delete</button>
                </td>
              )}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

export default Doctors;