import { useState } from 'react';
import Navbar from '../components/Navbar';
import PatientsPage from './PatientsPage';
import PatientDetailPage from './PatientDetailPage';
import CreateJournalPage from './CreateJournalPage';
import MessagesPanel from '../components/MessagesPanel';

export default function DoctorPage({ user, onLogout }) {
    const [page, setPage] = useState('patients');
    const [selectedPatientId, setSelectedPatientId] = useState(null);

    function openPatient(id) {
        setSelectedPatientId(id);
        setPage('patient');
    }

    function backToPatients() {
        setPage('patients');
    }

    function goCreateJournal() {
        setPage('journal');
    }

    let content = null;

    if (page === 'patients') {
        content = <PatientsPage onOpenPatient={openPatient} />;
    }

    if (page === 'patient') {
        content = (
            <PatientDetailPage
                patientId={selectedPatientId}
                onBack={backToPatients}
                onCreateJournal={goCreateJournal}
            />
        );
    }

    if (page === 'journal') {
        content = (
            <CreateJournalPage user={user} selectedPatientId={selectedPatientId} />
        );
    }

    if (page === 'messages') {
        content = (
            <div className="card wide">
                <MessagesPanel user={user} />
            </div>
        );
    }

    return (
        <div className="stack wide-wrap">
            <Navbar user={user} page={page} setPage={setPage} onLogout={onLogout} />
            {content}
        </div>
    );
}