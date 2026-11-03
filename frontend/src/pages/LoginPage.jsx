import {useState} from 'react';
import {login} from '../api';

export default function LoginPage({onLogin, goRegister}) {
    const [username, setUsername] = useState('');
    const [password, setPassword] = useState('');
    const [error, setError] = useState('');

    async function handleSubmit(e){
        e.preventDefault();
        setError('');
        try {
            const user = await login({username, password});
            onLogin(user);
        } catch {
            setError('Fel användarnamn eller lösenord');
        }
    }

    return(
        <form className="card" onSubmit={handleSubmit}>
            <h1>Logga in</h1>
            <input placeholder="Användarnamn" value={username} onChange={(e) => setUsername(e.target.value)}/>
            <input type="password" placeholder="Lösenord" value={password} onChange={(e) => setPassword(e.target.value)}/>
            <button type="submit">Logga in</button>
            {error && <p className="error">{error}</p>}
            <button type="button" className="secondary" onClick={goRegister}>Skapa Konto</button>
        </form>
    );
}