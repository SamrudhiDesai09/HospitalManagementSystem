import axios from 'axios';

const API_BASE = 'http://localhost:8080/api';

const api = axios.create({
  baseURL: API_BASE,
});

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

export const authAPI = {
  register: (user) => api.post('/auth/register', user),
  login: (credentials) => api.post('/auth/login', credentials),
};

export const patientAPI = {
  getPatients: () => api.get('/patients'),
  getMyPatient: () => api.get('/patients/me'),
  addPatient: (patient) => api.post('/patients', patient),
  updatePatient: (id, patient) => api.put(`/patients/${id}`, patient),
  deletePatient: (id) => api.delete(`/patients/${id}`),
  searchPatients: (query) => api.get(`/patients/search?query=${query}`),
};

export const doctorAPI = {
  getDoctors: (params) => api.get('/doctors', { params }),
  getMyDoctor: () => api.get('/doctors/me'),
  addDoctor: (doctor) => api.post('/doctors', doctor),
  updateDoctor: (id, doctor) => api.put(`/doctors/${id}`, doctor),
  deleteDoctor: (id) => api.delete(`/doctors/${id}`),
  getAvailableDoctors: () => api.get('/doctors/available'),
};

export const appointmentAPI = {
  getAppointments: (params) => api.get('/appointments', { params }),
  getMyAppointments: () => api.get('/appointments/my-appointments'),
  bookAppointment: (appointment) => api.post('/appointments', appointment),
  cancelAppointment: (id) => api.put(`/appointments/${id}/cancel`),
  rescheduleAppointment: (id, data) => api.put(`/appointments/${id}/reschedule`, data),
  completeAppointment: (id) => api.put(`/appointments/${id}/complete`),
};

export const prescriptionAPI = {
  getPrescriptions: (params) => api.get('/prescriptions', { params }),
  getMyPrescriptions: () => api.get('/prescriptions/my-prescriptions'),
  addPrescription: (prescription) => api.post('/prescriptions', prescription),
};

export const dashboardAPI = {
  getAdminDashboard: () => api.get('/dashboard/admin'),
  getDoctorDashboard: (id) => api.get(`/dashboard/doctor/${id}`),
  getPatientDashboard: (id) => api.get(`/dashboard/patient/${id}`),
};
