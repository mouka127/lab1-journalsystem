import { useState } from 'react';
import LoginPage from './pages/LoginPage';
import RegisterPage from './pages/RegisterPage';
import DoctorPage from './pages/DoctorPage';
import PatientPage from './pages/PatientPage';

export default function App() {
  let startUser = null;
  try {
    const saved = localStorage.getItem('user');
    if (saved !== null) {
      startUser = JSON.parse(saved);
    }
  } catch (err) {
    localStorage.removeItem('user');
    startUser = null;
  }

  let startPage = 'login';
  if (startUser !== null) {
    startPage = 'home';
  }

  const [user, setUser] = useState(startUser);
  const [page, setPage] = useState(startPage);

  function handleLogin(loginDto) {
    localStorage.setItem('user', JSON.stringify(loginDto));
    setUser(loginDto);
    setPage('home');
  }

  function logout() {
    localStorage.removeItem('user');
    setUser(null);
    setPage('login');
  }

  function goToRegister() {
    setPage('register');
  }

  function goToLogin() {
    setPage('login');
  }

  if (page === 'login') {
    return <LoginPage onLogin={handleLogin} goRegister={goToRegister} />;
  }

  if (page === 'register') {
    return <RegisterPage goLogin={goToLogin} />;
  }

  if (user.role === 'DOCTOR' || user.role === 'STAFF') {
    return <DoctorPage user={user} onLogout={logout} />;
  }

  return <PatientPage user={user} onLogout={logout} />;
}