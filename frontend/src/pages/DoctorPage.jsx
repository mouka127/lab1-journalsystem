import { useState } from 'react';
import { createEncounter, createObservation, createCondition } from '../api';

export default function DoctorPage({ user, onLogout }) {
    const [patientId, setPatientId] = useState('');
    const [encounterId, setEncounterId] = useState('');
    const [location, setLocation] = useState('');
    const [organization, setOrganization] = useState('');
    const [note, setNote] = useState('');
    const [diagName, setDiagName] = useState('');
    const [diagText, setDiagText] = useState('');
    const [info, setInfo] = useState('');

    const practitionerId = user.practitionerId;

    async function handleEncounter(e) {
        e.preventDefault();
        const id = await createEncounter({
            patientId: Number(patientId),
            practitionerId,
            location,
            organization,
        });
        setEncounterId(String(id));
        setInfo(`Encounter skapad: ${id}`);
    }

    async function handleObservation(e) {
        e.preventDefault();
        const id = await createObservation({
            text: note,
            encounterId: Number(encounterId),
            patientId: Number(patientId),
            practitionerId,
        });
        setInfo(`Observation skapad: ${id}`);
    }

    async function handleCondition(e) {
        e.preventDefault();
        const id = await createCondition({
            name: diagName,
            text: diagText,
            patientId: Number(patientId),
            practitionerId,
        });
        setInfo(`Diagnos skapad: ${id}`);
    }

    return (
        <div className="card wide stack">
            <div className="row">
                <h1>Hej {user.firstName} ({user.role})</h1>
                <button className="secondary" onClick={onLogout}>Logga ut</button>
            </div>
            {info && <p className="info">{info}</p>}

            <label>Patient-id <input value={patientId} onChange={(e) => setPatientId(e.target.value)} /></label>

            <form onSubmit={handleEncounter}>
                <h2>Ny encounter</h2>
                <input placeholder="Location" value={location} onChange={(e) => setLocation(e.target.value)} />
                <input placeholder="Organization" value={organization} onChange={(e) => setOrganization(e.target.value)} />
                <button type="submit">Skapa encounter</button>
            </form>

            <form onSubmit={handleObservation}>
                <h2>Ny notering</h2>
                <input placeholder="Encounter-id" value={encounterId} onChange={(e) => setEncounterId(e.target.value)} />
                <textarea value={note} onChange={(e) => setNote(e.target.value)} />
                <button type="submit">Skapa notering</button>
            </form>

            <form onSubmit={handleCondition}>
                <h2>Ny diagnos</h2>
                <input placeholder="Namn" value={diagName} onChange={(e) => setDiagName(e.target.value)} />
                <textarea value={diagText} onChange={(e) => setDiagText(e.target.value)} />
                <button type="submit">Skapa diagnos</button>
            </form>
        </div>
    );
}