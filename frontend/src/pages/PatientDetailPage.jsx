import { useEffect, useState } from 'react';
import { getPatientInfo } from '../api';
import PatientJournalView from '../components/PatientJournalView.jsx';

export default function PatientDetailPage({ patientId, onBack, onCreateJournal }) {
    const [patientInfo, setPatientInfo] = useState(null);
    const [error, setError] = useState('');

    useEffect(function () {
        setPatientInfo(null);
        getPatientInfo(patientId)
            .then(setPatientInfo)
            .catch(function () {
                setError('Kunde inte hämta patient');
            });
    }, [patientId]);

    return (
        <div className="card wide stack">
            <button type="button" className="secondary" onClick={onBack}>
                Tillbaka till patienter
            </button>
            {error !== '' && <p className="error">{error}</p>}
            {!patientInfo && error === '' && <p className="info">Hämtar journal…</p>}
            <PatientJournalView patientInfo={patientInfo} />
            {patientInfo && (
                <button type="button" onClick={onCreateJournal}>
                    Skapa journal för denna patient
                </button>
            )}
        </div>
    );
}