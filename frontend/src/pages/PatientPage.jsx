import { useEffect, useState } from 'react';
import { getPatientInfo } from '../api';
import MessagesPanel from '../components/MessagesPanel';
import PatientJournalView from '../components/PatientJournalView';

export default function PatientPage({ user, onLogout }) {
    const [tab, setTab] = useState('journal');
    const [info, setInfo] = useState(null);
    const [error, setError] = useState('');

    async function loadJournal() {
        try {
            const data = await getPatientInfo(user.patientId);
            setInfo(data);
        } catch (err) {
            setError('Kunde inte hämta din journal');
        }
    }

    useEffect(function () {
        loadJournal();
    }, []);

    function showJournal() {
        setTab('journal');
    }

    function showMessages() {
        setTab('messages');
    }

    let journalClass = 'tab';
    if (tab === 'journal') {
        journalClass = 'tab active';
    }

    let messagesClass = 'tab';
    if (tab === 'messages') {
        messagesClass = 'tab active';
    }

    let content = null;

    if (tab === 'messages') {
        content = <MessagesPanel user={user} />;
    }

    if (tab === 'journal') {
        let errorBox = null;
        if (error !== '') {
            errorBox = <p className="error">{error}</p>;
        }

        let loadingBox = null;
        if (info === null && error === '') {
            loadingBox = <p className="info">Hämtar journal…</p>;
        }

        content = (
            <div className="stack">
                {errorBox}
                {loadingBox}
                <PatientJournalView patientInfo={info} />
            </div>
        );
    }

    return (
        <div className="card wide stack">
            <div className="row spread">
                <h1>Hej {user.firstName}</h1>
                <button type="button" className="secondary" onClick={onLogout}>
                    Logga ut
                </button>
            </div>

            <div className="tabs">
                <button type="button" className={journalClass} onClick={showJournal}>
                    Min journal
                </button>
                <button type="button" className={messagesClass} onClick={showMessages}>
                    Meddelanden
                </button>
            </div>

            {content}
        </div>
    );
}