import { useEffect, useState } from 'react';
import { getPatientInfo } from '../api';
import ImagePanel from '../components/ImagePanel';
import PatientJournalView from '../components/PatientJournalView';

export default function PatientDetailPage({ patientId, practitionerId, onBack, onCreateJournal }) {
    const [patientInfo, setPatientInfo] = useState(null);
    const [error, setError] = useState('');

    useEffect(function () {
        setPatientInfo(null);
        getPatientInfo(patientId)
            .then(function (data) { setPatientInfo(data); })
            .catch(function () { setError('Kunde inte hämta patient'); });
    }, [patientId]);

    let errorBox = null;
    if (error !== '') {
        errorBox = <p className="error">{error}</p>;
    }

    let loadingBox = null;
    if (patientInfo === null && error === '') {
        loadingBox = <p className="info">Hämtar journal…</p>;
    }

    let createButton = null;
    if (patientInfo !== null) {
        createButton = (
            <button type="button" onClick={onCreateJournal}>
                Skapa journal för denna patient
            </button>
        );
    }

    return (
        <div className="card wide stack">
            <button type="button" className="secondary" onClick={onBack}>
                Tillbaka till patienter
            </button>
            {errorBox}
            {loadingBox}
            <PatientJournalView patientInfo={patientInfo} />
            <ImagePanel patientId={patientId} practitionerId={practitionerId} canEdit={true} />
            {createButton}
        </div>
    );
}