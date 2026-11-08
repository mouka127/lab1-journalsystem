import { useState } from 'react';
import { createUser } from '../api';

export default function RegisterPage({goLogin}) {
    const [username, setUsername] = useState('');
    const [password, setPassword] = useState('');
    const [email, setEmail] = useState('');
    const [firstName, setFirstName] = useState('');
    const [lastName, setLastName] = useState('');
    const [role, setRole] = useState('PATIENT');
    const [title, setTitle] = useState('');
    const [personalNumber, setPersonalNumber] = useState('');
    const [message, setMessage] = useState('');

    function onUsernameChange(e) { setUsername(e.target.value); }
    function onPasswordChange(e) { setPassword(e.target.value); }
    function onEmailChange(e) { setEmail(e.target.value); }
    function onFirstNameChange(e) { setFirstName(e.target.value); }
    function onLastNameChange(e) { setLastName(e.target.value); }
    function onRoleChange(e) { setRole(e.target.value); }
    function onTitleChange(e) { setTitle(e.target.value); }
    function onPersonalNumberChange(e) { setPersonalNumber(e.target.value); }

    async function handleSubmit(e) {
        e.preventDefault();
        setMessage('');

        const body = {
            username: username,
            password: password,
            email: email,
            firstName: firstName,
            lastName: lastName,
            role: role,
            title: title,
            personalNumber: personalNumber,
        };

        try {
            const id = await createUser(body);
            setMessage('Skapad! userId=' + id);
        } catch (err) {
            setMessage('Kunde inte skapa användare');
        }
    }

    function goToLogin() {
        goLogin();
    }

    return (
        <form className="card" onSubmit={handleSubmit}>
            <h1>Skapa konto</h1>

            <input placeholder="Användarnamn" value={username} onChange={onUsernameChange} />
            <input type="password" placeholder="Lösenord" value={password} onChange={onPasswordChange} />
            <input placeholder="Email" value={email} onChange={onEmailChange} />
            <input placeholder="Förnamn" value={firstName} onChange={onFirstNameChange} />
            <input placeholder="Efternamn" value={lastName} onChange={onLastNameChange} />

            <select value={role} onChange={onRoleChange}>
                <option value="PATIENT">Patient</option>
                <option value="DOCTOR">Läkare</option>
                <option value="STAFF">Personal</option>
            </select>

            {role === 'PATIENT' && (
                <input
                    placeholder="Personnummer"
                    value={personalNumber}
                    onChange={onPersonalNumberChange}
                />
            )}

            {(role === 'DOCTOR' || role === 'STAFF') && (
                <input
                    placeholder="Titel"
                    value={title}
                    onChange={onTitleChange}
                />
            )}

            <button type="submit">Skapa</button>

            {message !== '' && <p className="info">{message}</p>}

            <button type="button" className="secondary" onClick={goToLogin}>
                Till login
            </button>
        </form>
    );
}