import { useEffect, useState } from 'react';
import { appointmentAPI, patientAPI, doctorAPI } from '../api.js';

function Appointments({ user }) {
  const isAdmin = user?.role === 'ADMIN';
  const isDoctor = user?.role === 'DOCTOR';
  const isPatient = user?.role === 'PATIENT';
  const [appointments, setAppointments] = useState([]);
  const [patients, setPatients] = useState([]);
  const [doctors, setDoctors] = useState([]);
  const [myPatient, setMyPatient] = useState(null);
  const [form, setForm] = useState({ patientId: '', doctorId: '', appointmentDate: '' });
  const [filters, setFilters] = useState({ patientId: '', doctorId: '', date: '', status: '' });
  const [message, setMessage] = useState('');

  useEffect(() => {
    loadData();
  }, []);

  const loadData = async () => {
    try {
      const docsPromise = doctorAPI.getDoctors();
      const appsPromise = isAdmin ? appointmentAPI.getAppointments() : appointmentAPI.getMyAppointments();
      const patsPromise = isAdmin ? patientAPI.getPatients() : Promise.resolve({ data: [] });
      const myPatientPromise = isPatient ? patientAPI.getMyPatient() : Promise.resolve({ data: null });

      const [apps, pats, docs, me] = await Promise.all([appsPromise, patsPromise, docsPromise, myPatientPromise]);
      setAppointments(Array.isArray(apps.data) ? apps.data : []);
      setPatients(Array.isArray(pats.data) ? pats.data : []);
      setDoctors(Array.isArray(docs.data) ? docs.data : []);
      setMyPatient(me.data);
    } catch (error) {
      setMessage(error.response?.data || 'Failed to load data');
    }
  };

  const handleBook = async (e) => {
    e.preventDefault();
    try {
      const payload = isPatient ? { ...form, patientId: myPatient?.id } : form;
      await appointmentAPI.bookAppointment(payload);
      setForm({ patientId: '', doctorId: '', appointmentDate: '' });
      loadData();
      setMessage('Appointment booked');
    } catch (error) {
      setMessage(error.response?.data || 'Booking failed');
    }
  };

  const handleCancel = async (id) => {
    try {
      await appointmentAPI.cancelAppointment(id);
      loadData();
      setMessage('Appointment cancelled');
    } catch (error) {
      setMessage(error.response?.data || 'Cancel failed');
    }
  };

  const handleComplete = async (id) => {
    try {
      await appointmentAPI.completeAppointment(id);
      loadData();
      setMessage('Appointment completed');
    } catch (error) {
      setMessage(error.response?.data || 'Complete failed');
    }
  };

  const handleFilter = async () => {
    if (!isAdmin) {
      return;
    }
    try {
      const params = {};
      if (filters.patientId) params.patientId = filters.patientId;
      if (filters.doctorId) params.doctorId = filters.doctorId;
      if (filters.date) params.date = filters.date;
      if (filters.status) params.status = filters.status;
      const response = await appointmentAPI.getAppointments(params);
      setAppointments(response.data);
    } catch (error) {
      setMessage(error.response?.data || 'Filter failed');
    }
  };

  return (
    <div>
      <h2>Appointments</h2>
      {message && <div className="message">{message}</div>}

      {(isAdmin || isPatient) && (
        <form onSubmit={handleBook} className="form-grid">
          {isAdmin && (
            <select
              value={form.patientId}
              onChange={(e) => setForm({ ...form, patientId: e.target.value })}
              required
            >
              <option value="">Select Patient</option>
              {patients.map(p => <option key={p.id} value={p.id}>{p.name}</option>)}
            </select>
          )}
          <select
            value={form.doctorId}
            onChange={(e) => setForm({ ...form, doctorId: e.target.value })}
            required
          >
            <option value="">Select Doctor</option>
            {doctors.map(d => <option key={d.id} value={d.id}>{d.name} - {d.specialization}</option>)}
          </select>
          <input
            type="date"
            value={form.appointmentDate}
            onChange={(e) => setForm({ ...form, appointmentDate: e.target.value })}
            required
          />
          <button type="submit">Book Appointment</button>
        </form>
      )}

      {isAdmin && (
        <div className="filter-bar">
          <select value={filters.patientId} onChange={(e) => setFilters({ ...filters, patientId: e.target.value })}>
            <option value="">All Patients</option>
            {patients.map(p => <option key={p.id} value={p.id}>{p.name}</option>)}
          </select>
          <select value={filters.doctorId} onChange={(e) => setFilters({ ...filters, doctorId: e.target.value })}>
            <option value="">All Doctors</option>
            {doctors.map(d => <option key={d.id} value={d.id}>{d.name}</option>)}
          </select>
          <input
            type="date"
            value={filters.date}
            onChange={(e) => setFilters({ ...filters, date: e.target.value })}
          />
          <select value={filters.status} onChange={(e) => setFilters({ ...filters, status: e.target.value })}>
            <option value="">All Status</option>
            <option value="BOOKED">Booked</option>
            <option value="CANCELLED">Cancelled</option>
            <option value="COMPLETED">Completed</option>
          </select>
          <button onClick={handleFilter}>Filter</button>
          <button onClick={() => { setFilters({ patientId: '', doctorId: '', date: '', status: '' }); loadData(); }}>Clear</button>
        </div>
      )}

      <table>
        <thead>
          <tr>
            <th>ID</th>
            <th>Patient</th>
            <th>Doctor</th>
            <th>Date</th>
            <th>Status</th>
            <th>Actions</th>
          </tr>
        </thead>
        <tbody>
          {appointments.map((app) => (
            <tr key={app.id}>
              <td>{app.id}</td>
              <td>{app.patient.name}</td>
              <td>{app.doctor.name}</td>
              <td>{app.appointmentDate}</td>
              <td>{app.status}</td>
              <td>
                {app.status === 'BOOKED' && (
                  <>
                    <button onClick={() => handleCancel(app.id)}>Cancel</button>
                    {isDoctor && <button onClick={() => handleComplete(app.id)}>Complete</button>}
                  </>
                )}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

export default Appointments;