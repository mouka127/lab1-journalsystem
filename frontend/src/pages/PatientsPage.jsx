import { useEffect, useState } from 'react';
import { getAllPatients } from '../api';

export default function PatientsPage({ onOpenPatient }) {
    const [patients, setPatients] = useState([]);
    const [error, setError] = useState('');

    async function load() {
        try {
            const list = await getAllPatients();
            setPatients(list);
        } catch (err) {
            setError('Kunde inte hämta patienter');
        }
    }

    useEffect(function () {
        load();
    }, []);

    function openPatient(id) {
        onOpenPatient(id);
    }

    return (
        <div className="card wide stack">
            <h1>Alla patienter</h1>
            {error !== '' && <p className="error">{error}</p>}

            <ul className="journal-list">
                {patients.length === 0 && <li className="info">Inga patienter ännu.</li>}
                {patients.map(function (p) {
                    return (
                        <li key={p.patientId}>
                            <strong>{p.firstName} {p.lastName}</strong>
                            <p>Personnr: {p.personalNumber}</p>
                            <p>Id: {p.patientId}</p>
                            <button type="button" onClick={function () { openPatient(p.patientId); }}>
                                Visa journal
                            </button>
                        </li>
                    );
                })}
            </ul>
        </div>
    );
}