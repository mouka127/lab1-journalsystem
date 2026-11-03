import { useState } from 'react';
import { createUser } from '../api';

export default function RegisterPage({ goLogin }) {
    const [form, setForm] = useState({
        username: '', password: '', email: '',
        firstName: '', lastName: '', role: 'PATIENT',
        title: '', personalNumber: '',
    });
    const [message, setMessage] = useState('');

    function update(field, value) {
        setForm((prev) => ({ ...prev, [field]: value }));
    }

    async function handleSubmit(e) {
        e.preventDefault();
        setMessage('');
        try {
            const id = await createUser(form);
            setMessage(`Skapad! userId=${id}`);
        } catch {
            setMessage('Kunde inte skapa användare');
        }
    }

    return (
        <form className="card" onSubmit={handleSubmit}>
            <h1>Skapa konto</h1>
            <input placeholder="Användarnamn" value={form.username} onChange={(e) => update('username', e.target.value)} />
            <input type="password" placeholder="Lösenord" value={form.password} onChange={(e) => update('password', e.target.value)} />
            <input placeholder="Email" value={form.email} onChange={(e) => update('email', e.target.value)} />
            <input placeholder="Förnamn" value={form.firstName} onChange={(e) => update('firstName', e.target.value)} />
            <input placeholder="Efternamn" value={form.lastName} onChange={(e) => update('lastName', e.target.value)} />

            <select value={form.role} onChange={(e) => update('role', e.target.value)}>
                <option value="PATIENT">Patient</option>
                <option value="DOCTOR">Läkare</option>
                <option value="STAFF">Personal</option>
            </select>

            {form.role === 'PATIENT' && (
                <input placeholder="Personnummer" value={form.personalNumber} onChange={(e) => update('personalNumber', e.target.value)} />
            )}
            {(form.role === 'DOCTOR' || form.role === 'STAFF') && (
                <input placeholder="Titel" value={form.title} onChange={(e) => update('title', e.target.value)} />
            )}

            <button type="submit">Skapa</button>
            {message && <p>{message}</p>}
            <button className="Till login" type="button" onClick={goLogin}>Till login</button>
        </form>
    );
}