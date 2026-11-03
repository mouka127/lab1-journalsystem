import { useState } from 'react';
import LoginPage from './pages/LoginPage';
import RegisterPage from './pages/RegisterPage';
import DoctorPage from './pages/DoctorPage';

export default function App() {
  const saved = localStorage.getItem('user');

  let startUser = null;
  if (saved !== null) {
    startUser = JSON.parse(saved);
  }

  const [user, setUser] = useState(startUser);
  const [page, setPage] = useState(startUser ? 'home' : 'login');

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

  return (
      <div className="card">
        <h1>Hej {user.firstName} (patient)</h1>
        <p>Patientvy kommer senare.</p>
        <button type="button" className="secondary" onClick={logout}>
          Logga ut
        </button>
      </div>
  );
}