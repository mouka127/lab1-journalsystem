import { useEffect, useState } from 'react';
import { getAllPatients } from '../api';

export default function PatientsPage({ onOpenPatient }) {
    const [patients, setPatients] = useState([]);
    const [error, setError] = useState('');

    useEffect(function () {
        getAllPatients()
            .then(setPatients)
            .catch(function () {
                setError('Kunde inte hämta patienter');
            });
    }, []);

    return (
        <div className="card wide stack">
            <h1>Alla patienter</h1>
            {error !== '' && <p className="error">{error}</p>}
            <ul className="journal-list">
                {patients.length === 0 && <li className="info">Inga patienter ännu.</li>}
                {patients.map(function (p) {
                    return (
                        <li key={p.patientId}>
                            <strong>
                                {p.firstName} {p.lastName}
                            </strong>
                            <p>Personnr: {p.personalNumber}</p>
                            <button type="button" onClick={function () { onOpenPatient(p.patientId); }}>
                                Visa journal
                            </button>
                        </li>
                    );
                })}
            </ul>
        </div>
    );
}