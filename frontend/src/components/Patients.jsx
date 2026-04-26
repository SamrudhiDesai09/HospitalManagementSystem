import { useEffect, useState } from 'react';
import { patientAPI } from '../api.js';

function Patients({ user }) {
  const isAdmin = user?.role === 'ADMIN';
  const [patients, setPatients] = useState([]);
  const [form, setForm] = useState({ name: '', age: '', gender: '', contact: '', address: '' });
  const [editing, setEditing] = useState(null);
  const [search, setSearch] = useState('');
  const [message, setMessage] = useState('');

  useEffect(() => {
    loadPatients();
  }, []);

  const loadPatients = async () => {
    try {
      const response = await patientAPI.getPatients();
      setPatients(response.data);
    } catch (error) {
      setMessage('Failed to load patients');
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      if (editing) {
        await patientAPI.updatePatient(editing, form);
        setEditing(null);
      } else {
        await patientAPI.addPatient(form);
      }
      setForm({ name: '', age: '', gender: '', contact: '', address: '' });
      loadPatients();
      setMessage('Patient saved successfully');
    } catch (error) {
      setMessage(error.response?.data || 'Failed to save patient');
    }
  };

  const handleEdit = (patient) => {
    setForm(patient);
    setEditing(patient.id);
  };

  const handleDelete = async (id) => {
    if (window.confirm('Delete patient?')) {
      try {
        await patientAPI.deletePatient(id);
        loadPatients();
        setMessage('Patient deleted');
      } catch (error) {
        setMessage(error.response?.data || 'Failed to delete patient');
      }
    }
  };

  const handleSearch = async () => {
    if (search) {
      try {
        const response = await patientAPI.searchPatients(search);
        setPatients(response.data);
      } catch (error) {
        setMessage('Search failed');
      }
    } else {
      loadPatients();
    }
  };

  return (
    <div>
      <h2>Patients</h2>
      {message && <div className="message">{message}</div>}
      {isAdmin && (
        <>
          <div className="search-bar">
            <input
              type="text"
              placeholder="Search patients..."
              value={search}
              onChange={(e) => setSearch(e.target.value)}
            />
            <button onClick={handleSearch}>Search</button>
          </div>
          <form onSubmit={handleSubmit} className="form-grid">
            <input
              type="text"
              placeholder="Name"
              value={form.name}
              onChange={(e) => setForm({ ...form, name: e.target.value })}
              required
            />
            <input
              type="number"
              placeholder="Age"
              value={form.age}
              onChange={(e) => setForm({ ...form, age: e.target.value })}
              required
            />
            <input
              type="text"
              placeholder="Gender"
              value={form.gender}
              onChange={(e) => setForm({ ...form, gender: e.target.value })}
              required
            />
            <input
              type="text"
              placeholder="Contact"
              value={form.contact}
              onChange={(e) => setForm({ ...form, contact: e.target.value })}
            />
            <input
              type="text"
              placeholder="Address"
              value={form.address}
              onChange={(e) => setForm({ ...form, address: e.target.value })}
            />
            <button type="submit">{editing ? 'Update' : 'Add'} Patient</button>
            {editing && <button type="button" onClick={() => { setEditing(null); setForm({ name: '', age: '', gender: '', contact: '', address: '' }); }}>Cancel</button>}
          </form>
        </>
      )}
      <table>
        <thead>
          <tr>
            <th>ID</th>
            <th>Name</th>
            <th>Age</th>
            <th>Gender</th>
            <th>Contact</th>
            <th>Address</th>
            {isAdmin && <th>Actions</th>}
          </tr>
        </thead>
        <tbody>
          {patients.map((patient) => (
            <tr key={patient.id}>
              <td>{patient.id}</td>
              <td>{patient.name}</td>
              <td>{patient.age}</td>
              <td>{patient.gender}</td>
              <td>{patient.contact}</td>
              <td>{patient.address}</td>
              {isAdmin && (
                <td>
                  <button onClick={() => handleEdit(patient)}>Edit</button>
                  <button onClick={() => handleDelete(patient.id)}>Delete</button>
                </td>
              )}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

export default Patients;