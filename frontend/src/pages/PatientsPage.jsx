import { useEffect, useState } from 'react';
import { getAllPatients } from '../api';

export default function PatientsPage({ onOpenPatient }) {
    const [patients, setPatients] = useState([]);
    const [error, setError] = useState('');

    useEffect(function () {
        getAllPatients()
            .then(function (list) {
                setPatients(list);
            })
            .catch(function () {
                setError('Kunde inte hämta patienter');
            });
    }, []);

    const patientItems = [];
    if (patients.length === 0) {
        patientItems.push(<li className="info">Inga patienter ännu.</li>);
    } else {
        for (let i = 0; i < patients.length; i++) {
            const p = patients[i];
            patientItems.push(
                <li>
                    <strong>
                        {p.firstName} {p.lastName}
                    </strong>
                    <p>Personnr: {p.personalNumber}</p>
                    <button
                        type="button"
                        onClick={function () {
                            onOpenPatient(p.patientId);
                        }}
                    >
                        Visa journal
                    </button>
                </li>
            );
        }
    }

    let errorBox = null;
    if (error !== '') {
        errorBox = <p className="error">{error}</p>;
    }

    return (
        <div className="card wide stack">
            <h1>Alla patienter</h1>
            {errorBox}
            <ul className="journal-list">{patientItems}</ul>
        </div>
    );
}