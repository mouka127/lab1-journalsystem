import { useEffect, useState } from 'react';
import { getPatientInfo } from '../api';

export default function PatientDetailPage({ patientId, onBack }) {
    const [info, setInfo] = useState(null);
    const [error, setError] = useState('');

    async function load() {
        try {
            const data = await getPatientInfo(patientId);
            setInfo(data);
        } catch (err) {
            setError('Kunde inte hämta patient');
        }
    }

    useEffect(function () {
        load();
    }, [patientId]);

    const conditions = info && info.conditions ? info.conditions : [];
    const encounters = info && info.encounters ? info.encounters : [];

    return (
        <div className="card wide stack">
            <button type="button" className="secondary" onClick={onBack}>
                Tillbaka till patienter
            </button>

            {error !== '' && <p className="error">{error}</p>}
            {!info && error === '' && <p className="info">Hämtar…</p>}

            {info && (
                <div className="stack">
                    <h1>{info.firstName} {info.lastName}</h1>
                    <p>{info.personalNumber}</p>
                    <p>{info.email}</p>

                    <h2>Diagnoser</h2>
                    <ul className="journal-list">
                        {conditions.map(function (c) {
                            return (
                                <li key={c.id}>
                                    <strong>{c.name}</strong>
                                    <p>{c.text}</p>
                                </li>
                            );
                        })}
                    </ul>

                    <h2>Vårdkontakter</h2>
                    <ul className="journal-list">
                        {encounters.map(function (enc) {
                            const observations = enc.observations ? enc.observations : [];
                            return (
                                <li key={enc.id}>
                                    <strong>{enc.dateTime}</strong>
                                    <p>{enc.location} {enc.organization}</p>
                                    <ul className="notes">
                                        {observations.map(function (o) {
                                            return <li key={o.id}>{o.description}</li>;
                                        })}
                                    </ul>
                                </li>
                            );
                        })}
                    </ul>
                </div>
            )}
        </div>
    );
}