import { useState } from 'react';
import LoginPage from './pages/LoginPage';
import RegisterPage from './pages/RegisterPage';
import DoctorPage from './pages/DoctorPage';

export default function App() {
  const [user, setUser] = useState(() => {
    const saved = localStorage.getItem('user');
    return saved ? JSON.parse(saved) : null;
  });
  const [page, setPage] = useState(user ? 'home' : 'login');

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

  if (page === 'login') {
    return <LoginPage onLogin={handleLogin} goRegister={() => setPage('register')} />;
  }
  if (page === 'register') {
    return <RegisterPage goLogin={() => setPage('login')} />;
  }

  if (user.role === 'DOCTOR' || user.role === 'STAFF') {
    return <DoctorPage user={user} onLogout={logout} />;
  }

  return (
      <div>
        <h1>Hej {user.firstName} (patient)</h1>
        <p>Patientvy kommer senare.</p>
        <button onClick={logout}>Logga ut</button>
      </div>
  );
}