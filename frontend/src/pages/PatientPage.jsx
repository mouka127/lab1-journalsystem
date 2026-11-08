import { useEffect, useState } from 'react';
import { getPatientInfo } from '../api';
import MessagesPanel from './MessagesPanel';

export default function PatientPage({ user, onLogout }) {
    const [tab, setTab] = useState('journal');
    const [info, setInfo] = useState(null);
    const [error, setError] = useState('');
    const [unread, setUnread] = useState(0);

    useEffect(() => {
        getPatientInfo(user.patientId)
            .then(setInfo)
            .catch(() => setError('Kunde inte hämta din journal'));
    }, [user.patientId]);

    return (
        <div className="card wide stack">
            <div className="row spread">
                <h1>Hej {user.firstName}</h1>
                <button type="button" className="secondary" onClick={onLogout}>
                    Logga ut
                </button>
            </div>

            <div className="tabs" role="tablist">
                <button type="button" role="tab" aria-selected={tab === 'journal'}
                        className={tab === 'journal' ? 'tab active' : 'tab'} onClick={() => setTab('journal')}>
                    Min journal
                </button>
                <button type="button" role="tab" aria-selected={tab === 'messages'}
                        className={tab === 'messages' ? 'tab active' : 'tab'} onClick={() => setTab('messages')}>
                    Meddelanden {unread > 0 && <span className="badge">{unread}</span>}
                </button>
            </div>

            {/* MessagesPanel hålls monterad så att olästa-räknaren uppdateras även på journalfliken */}
            <div hidden={tab !== 'messages'}>
                <MessagesPanel user={user} onUnreadChange={setUnread} />
            </div>

            {tab === 'journal' && (
                <div className="stack">
                    {error !== '' && <p className="error">{error}</p>}
                    {!info && error === '' && <p className="info">Hämtar journal…</p>}

                    {info && (
                        <>
                            <section>
                                <h2>Personuppgifter</h2>
                                <dl className="details">
                                    <dt>Namn</dt><dd>{info.firstName} {info.lastName}</dd>
                                    <dt>Personnummer</dt><dd>{info.personalNumber}</dd>
                                    <dt>E-post</dt><dd>{info.email}</dd>
                                </dl>
                            </section>

                            <section>
                                <h2>Diagnoser</h2>
                                {info.conditions.length === 0 && <p className="info">Inga diagnoser registrerade.</p>}
                                <ul className="journal-list">
                                    {info.conditions.map(c => (
                                        <li key={c.id}>
                                            <strong>{c.name}</strong>
                                            {c.text && <p>{c.text}</p>}
                                            {c.practitionerName && <small>Ställd av {c.practitionerName}</small>}
                                        </li>
                                    ))}
                                </ul>
                            </section>

                            <section>
                                <h2>Vårdkontakter</h2>
                                {info.encounters.length === 0 && <p className="info">Inga vårdkontakter registrerade.</p>}
                                <ul className="journal-list">
                                    {info.encounters.map(e => (
                                        <li key={e.id}>
                                            <strong>{e.dateTime}</strong>
                                            <small>
                                                {[e.organization, e.location].filter(Boolean).join(', ')}
                                                {e.practitionerName && ' – ' + e.practitionerName}
                                            </small>
                                            {e.observations.length === 0
                                                ? <p className="info">Inga anteckningar.</p>
                                                : (
                                                    <ul className="notes">
                                                        {e.observations.map(o => (
                                                            <li key={o.id}>{o.description}</li>
                                                        ))}
                                                    </ul>
                                                )}
                                        </li>
                                    ))}
                                </ul>
                            </section>
                        </>
                    )}
                </div>
            )}
        </div>
    );
}
