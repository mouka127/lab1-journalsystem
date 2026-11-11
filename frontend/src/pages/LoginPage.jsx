import { useState } from 'react';
import { login } from '../api';

export default function LoginPage({ onLogin, goRegister }) {
    const [username, setUsername] = useState('');
    const [password, setPassword] = useState('');
    const [error, setError] = useState('');

    function onUsernameChange(e) {
        setUsername(e.target.value);
    }

    function onPasswordChange(e) {
        setPassword(e.target.value);
    }

    async function handleSubmit(e) {
        e.preventDefault();
        setError('');

        try {
            const user = await login({
                username: username,
                password: password,
            });
            onLogin(user);
        } catch (err) {
            setError('Fel användarnamn eller lösenord');
        }
    }

    let errorBox = null;
    if (error !== '') {
        errorBox = <p className="error">{error}</p>;
    }

    return (
        <form className="card" onSubmit={handleSubmit}>
            <h1>Logga in</h1>
            <input placeholder="Användarnamn" value={username} onChange={onUsernameChange} />
            <input type="password" placeholder="Lösenord" value={password} onChange={onPasswordChange} />
            <button type="submit">Logga in</button>
            {errorBox}
            <button type="button" className="secondary" onClick={goRegister}>
                Skapa konto
            </button>
        </form>
    );
}