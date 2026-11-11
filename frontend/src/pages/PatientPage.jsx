import { useEffect, useState } from 'react';
import { getPatientInfo } from '../api';
import MessagesPanel from '../components/MessagesPanel.jsx';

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

    const conditions = info && info.conditions ? info.conditions : [];
    const encounters = info && info.encounters ? info.encounters : [];

    return (
        <div className="card wide stack">
            <div className="row spread">
                <h1>Hej {user.firstName}</h1>
                <button type="button" className="secondary" onClick={onLogout}>
                    Logga ut
                </button>
            </div>

            <div className="tabs">
                <button type="button" className={tab === 'journal' ? 'tab active' : 'tab'} onClick={showJournal}>
                    Min journal
                </button>
                <button type="button" className={tab === 'messages' ? 'tab active' : 'tab'} onClick={showMessages}>
                    Meddelanden
                </button>
            </div>

            {tab === 'messages' && <MessagesPanel user={user} />}

            {tab === 'journal' && (
                <div className="stack">
                    {error !== '' && <p className="error">{error}</p>}
                    {!info && error === '' && <p className="info">Hämtar journal…</p>}

                    {info && (
                        <div className="stack">
                            <section>
                                <h2>Personuppgifter</h2>
                                <p>{info.firstName} {info.lastName}</p>
                                <p>{info.personalNumber}</p>
                                <p>{info.email}</p>
                            </section>

                            <section>
                                <h2>Diagnoser</h2>
                                {conditions.length === 0 && <p className="info">Inga diagnoser.</p>}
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
                            </section>

                            <section>
                                <h2>Vårdkontakter</h2>
                                {encounters.length === 0 && <p className="info">Inga vårdkontakter.</p>}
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
                            </section>
                        </div>
                    )}
                </div>
            )}
        </div>
    );
}