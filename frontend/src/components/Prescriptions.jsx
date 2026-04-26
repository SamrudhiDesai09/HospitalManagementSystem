import { useEffect, useState } from 'react';
import { prescriptionAPI, patientAPI, doctorAPI, appointmentAPI } from '../api.js';

function Prescriptions({ user }) {
  const isAdmin = user?.role === 'ADMIN';
  const isDoctor = user?.role === 'DOCTOR';
  const isPatient = user?.role === 'PATIENT';
  const [prescriptions, setPrescriptions] = useState([]);
  const [patients, setPatients] = useState([]);
  const [doctors, setDoctors] = useState([]);
  const [form, setForm] = useState({ patientId: '', doctorId: '', medicines: '', notes: '' });
  const [filters, setFilters] = useState({ patientId: '', doctorId: '' });
  const [message, setMessage] = useState('');

  useEffect(() => {
    loadData();
  }, []);

  const loadData = async () => {
    try {
      if (isAdmin) {
        const [pres, pats, docs] = await Promise.all([
          prescriptionAPI.getPrescriptions(),
          patientAPI.getPatients(),
          doctorAPI.getDoctors()
        ]);
        setPrescriptions(Array.isArray(pres.data) ? pres.data : []);
        setPatients(Array.isArray(pats.data) ? pats.data : []);
        setDoctors(Array.isArray(docs.data) ? docs.data : []);
      } else if (isDoctor) {
        const [pres, myDoctor, myAppointments] = await Promise.all([
          prescriptionAPI.getMyPrescriptions(),
          doctorAPI.getMyDoctor(),
          appointmentAPI.getMyAppointments()
        ]);
        const uniquePatients = [];
        const seen = new Set();
        (myAppointments.data || []).forEach((app) => {
          if (app.patient && !seen.has(app.patient.id)) {
            seen.add(app.patient.id);
            uniquePatients.push(app.patient);
          }
        });
        setPrescriptions(Array.isArray(pres.data) ? pres.data : []);
        setPatients(uniquePatients);
        setDoctors(myDoctor.data ? [myDoctor.data] : []);
        setForm((prev) => ({ ...prev, doctorId: myDoctor.data?.id || '' }));
      } else if (isPatient) {
        const [pres, myPatient] = await Promise.all([
          prescriptionAPI.getMyPrescriptions(),
          patientAPI.getMyPatient()
        ]);
        setPrescriptions(Array.isArray(pres.data) ? pres.data : []);
        setPatients(myPatient.data ? [myPatient.data] : []);
        setDoctors([]);
      }
    } catch (error) {
      setMessage(error.response?.data || 'Failed to load data');
    }
  };

  const handleAdd = async (e) => {
    e.preventDefault();
    try {
      await prescriptionAPI.addPrescription(form);
      setForm({ patientId: '', doctorId: form.doctorId, medicines: '', notes: '' });
      loadData();
      setMessage('Prescription added');
    } catch (error) {
      setMessage(error.response?.data || 'Add failed');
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
      const response = await prescriptionAPI.getPrescriptions(params);
      setPrescriptions(response.data);
    } catch (error) {
      setMessage(error.response?.data || 'Filter failed');
    }
  };

  return (
    <div>
      <h2>Prescriptions</h2>
      {message && <div className="message">{message}</div>}

      {isDoctor && (
        <form onSubmit={handleAdd} className="form-grid">
          <select
            value={form.patientId}
            onChange={(e) => setForm({ ...form, patientId: e.target.value })}
            required
          >
            <option value="">Select Patient</option>
            {patients.map(p => <option key={p.id} value={p.id}>{p.name}</option>)}
          </select>
          <select value={form.doctorId} disabled required>
            <option value={form.doctorId}>
              {doctors[0] ? `${doctors[0].name} - ${doctors[0].specialization}` : 'My Profile'}
            </option>
          </select>
          <textarea
            placeholder="Medicines (comma separated)"
            value={form.medicines}
            onChange={(e) => setForm({ ...form, medicines: e.target.value })}
            required
          />
          <textarea
            placeholder="Notes"
            value={form.notes}
            onChange={(e) => setForm({ ...form, notes: e.target.value })}
          />
          <button type="submit">Add Prescription</button>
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
          <button onClick={handleFilter}>Filter</button>
          <button onClick={() => { setFilters({ patientId: '', doctorId: '' }); loadData(); }}>Clear</button>
        </div>
      )}

      <table>
        <thead>
          <tr>
            <th>ID</th>
            <th>Patient</th>
            <th>Doctor</th>
            <th>Medicines</th>
            <th>Notes</th>
            <th>Date</th>
          </tr>
        </thead>
        <tbody>
          {prescriptions.map((pres) => (
            <tr key={pres.id}>
              <td>{pres.id}</td>
              <td>{pres.patient.name}</td>
              <td>{pres.doctor.name}</td>
              <td>{pres.medicines}</td>
              <td>{pres.notes}</td>
              <td>-</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

export default Prescriptions;