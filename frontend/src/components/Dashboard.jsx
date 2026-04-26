import { useEffect, useState } from 'react';
import { dashboardAPI, doctorAPI, patientAPI } from '../api.js';

function Dashboard({ user }) {
  const [stats, setStats] = useState({});

  useEffect(() => {
    loadDashboard();
  }, [user]);

  const loadDashboard = async () => {
    try {
      let response;
      if (user.role === 'ADMIN') {
        response = await dashboardAPI.getAdminDashboard();
      } else if (user.role === 'DOCTOR') {
        const me = await doctorAPI.getMyDoctor();
        response = await dashboardAPI.getDoctorDashboard(me.data.id);
      } else {
        const me = await patientAPI.getMyPatient();
        response = await dashboardAPI.getPatientDashboard(me.data.id);
      }
      setStats(response.data);
    } catch (error) {
      setStats({});
    }
  };

  return (
    <div className="dashboard">
      <h2>{user.role} Dashboard</h2>
      {user.role === 'ADMIN' && (
        <div className="stats-grid">
          <div className="stat-card">
            <h3>Total Patients</h3>
            <p>{stats.totalPatients || 0}</p>
          </div>
          <div className="stat-card">
            <h3>Total Doctors</h3>
            <p>{stats.totalDoctors || 0}</p>
          </div>
          <div className="stat-card">
            <h3>Total Appointments</h3>
            <p>{stats.totalAppointments || 0}</p>
          </div>
          <div className="stat-card">
            <h3>Today's Appointments</h3>
            <p>{stats.todayAppointments?.length || 0}</p>
          </div>
        </div>
      )}
      {user.role === 'DOCTOR' && (
        <div>
          <h3>Today's Schedule</h3>
          <ul>
            {(stats.todaySchedule?.length || 0) === 0 && <li>No appointments today</li>}
            {stats.todaySchedule?.map(app => (
              <li key={app.id}>{app.patient.name} - {app.appointmentDate}</li>
            ))}
          </ul>
          <h3>Upcoming Appointments</h3>
          <ul>
            {(stats.upcomingAppointments?.length || 0) === 0 && <li>No upcoming appointments</li>}
            {stats.upcomingAppointments?.map(app => (
              <li key={app.id}>{app.patient.name} - {app.appointmentDate}</li>
            ))}
          </ul>
        </div>
      )}
      {user.role === 'PATIENT' && (
        <div>
          <h3>My Appointments</h3>
          <ul>
            {(stats.myAppointments?.length || 0) === 0 && <li>No appointments</li>}
            {stats.myAppointments?.map(app => (
              <li key={app.id}>{app.doctor.name} - {app.appointmentDate} - {app.status}</li>
            ))}
          </ul>
        </div>
      )}
    </div>
  );
}

export default Dashboard;