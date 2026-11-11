import { useState } from 'react';
import {
    createEncounter,
    createObservation,
    createCondition,
    getPatientInfo,
} from '../api';
import MessagesPanel from './MessagesPanel';

export default function DoctorPage({ user, onLogout }) {
    const [patientId, setPatientId] = useState('');
    const [encounterId, setEncounterId] = useState('');
    const [location, setLocation] = useState('');
    const [organization, setOrganization] = useState('');
    const [note, setNote] = useState('');
    const [diagName, setDiagName] = useState('');
    const [diagText, setDiagText] = useState('');
    const [info, setInfo] = useState('');
    const [patientInfo, setPatientInfo] = useState(null);
    const [tab, setTab] = useState('journal');
    const [unread, setUnread] = useState(0);

    const practitionerId = user.practitionerId;

    function onPatientIdChange(e) { setPatientId(e.target.value); }
    function onEncounterIdChange(e) { setEncounterId(e.target.value); }
    function onLocationChange(e) { setLocation(e.target.value); }
    function onOrganizationChange(e) { setOrganization(e.target.value); }
    function onNoteChange(e) { setNote(e.target.value); }
    function onDiagNameChange(e) { setDiagName(e.target.value); }
    function onDiagTextChange(e) { setDiagText(e.target.value); }

    async function loadPatient() {
        setInfo('');
        setPatientInfo(null);

        try {
            const data = await getPatientInfo(Number(patientId));
            setPatientInfo(data);
        } catch (err) {
            setInfo('Kunde inte hämta patient');
        }
    }

    async function handleEncounter(e) {
        e.preventDefault();
        setInfo('');

        try {
            const id = await createEncounter({
                patientId: Number(patientId),
                practitionerId: practitionerId,
                location: location,
                organization: organization,
            });
            setEncounterId(String(id));
            setInfo('Encounter skapad: ' + id);
            if (patientId !== ''){
                loadPatient();
            }
        } catch (err) {
            setInfo('Kunde inte skapa encounter');
        }
    }

    async function handleObservation(e) {
        e.preventDefault();
        setInfo('');

        try {
            const id = await createObservation({
                text: note,
                encounterId: Number(encounterId),
                patientId: Number(patientId),
                practitionerId: practitionerId,
            });
            setInfo('Observation skapad: ' + id);
            if (patientId !== ''){
                loadPatient();
            }
        } catch (err) {
            setInfo('Kunde inte skapa notering');
            if (patientId !== ''){
                loadPatient();
            }
        }
    }

    async function handleCondition(e) {
        e.preventDefault();
        setInfo('');

        try {
            const id = await createCondition({
                name: diagName,
                text: diagText,
                patientId: Number(patientId),
                practitionerId: practitionerId,
            });
            setInfo('Diagnos skapad: ' + id);
            if (patientId!==''){
                loadPatient();
            }
        } catch (err) {
            setInfo('Kunde inte skapa diagnos');
            if (patientId!==''){
                loadPatient();
            }
        }
    }

    function logout() {
        onLogout();
    }

    function showJournalTab() {
        setTab('journal');
    }

    function showMessagesTab() {
        setTab('messages');
    }

    return (
        <div className="card wide stack">
            <div className="row spread">
                <h1>Hej {user.firstName} ({user.role})</h1>
                <button type="button" className="secondary" onClick={logout}>
                    Logga ut
                </button>
            </div>

            <div className="tabs" role="tablist">
                <button
                    type="button"
                    role="tab"
                    className={tab === 'journal' ? 'tab active' : 'tab'}
                    onClick={showJournalTab}
                >
                    Journal
                </button>
                <button
                    type="button"
                    role="tab"
                    className={tab === 'messages' ? 'tab active' : 'tab'}
                    onClick={showMessagesTab}
                >
                    Meddelanden {unread > 0 && <span className="badge">{unread}</span>}
                </button>
            </div>

            <div hidden={tab !== 'messages'}>
                <MessagesPanel user={user} onUnreadChange={setUnread} />
            </div>

            {tab === 'journal' && (
                <>
                    {info !== '' && <p className="info">{info}</p>}

                    <label>
                        Patient-id
                        <input value={patientId} onChange={onPatientIdChange} />
                    </label>

                    <button type="button" onClick={loadPatient}>
                        Visa journal
                    </button>

                    {patientInfo && (
                        <div className="stack">
                            <section>
                                <h2>Personuppgifter</h2>
                                <p>{patientInfo.firstName} {patientInfo.lastName}</p>
                                <p>{patientInfo.personalNumber}</p>
                                <p>{patientInfo.email}</p>
                            </section>

                            <section>
                                <h2>Diagnoser</h2>
                                {patientInfo.conditions.length === 0 && (
                                    <p className="info">Inga diagnoser.</p>
                                )}
                                <ul className="journal-list">
                                    {patientInfo.conditions.map(function (c) {
                                        return (
                                            <li key={c.id}>
                                                <strong>{c.name}</strong>
                                                {c.text && <p>{c.text}</p>}
                                                {c.practitionerName && (
                                                    <small>Ställd av {c.practitionerName}</small>
                                                )}
                                            </li>
                                        );
                                    })}
                                </ul>
                            </section>

                            <section>
                                <h2>Vårdkontakter</h2>
                                {patientInfo.encounters.length === 0 && (
                                    <p className="info">Inga vårdkontakter.</p>
                                )}
                                <ul className="journal-list">
                                    {patientInfo.encounters.map(function (enc) {
                                        return (
                                            <li key={enc.id}>
                                                <strong>{enc.dateTime}</strong>
                                                <small>
                                                    {[enc.organization, enc.location].filter(Boolean).join(', ')}
                                                    {enc.practitionerName && ' – ' + enc.practitionerName}
                                                </small>
                                                {enc.observations.length === 0 ? (
                                                    <p className="info">Inga anteckningar.</p>
                                                ) : (
                                                    <ul className="notes">
                                                        {enc.observations.map(function (o) {
                                                            return <li key={o.id}>{o.description}</li>;
                                                        })}
                                                    </ul>
                                                )}
                                            </li>
                                        );
                                    })}
                                </ul>
                            </section>
                        </div>
                    )}

                    <form onSubmit={handleEncounter}>
                        <h2>Ny encounter</h2>
                        <input placeholder="Location" value={location} onChange={onLocationChange} />
                        <input placeholder="Organization" value={organization} onChange={onOrganizationChange} />
                        <button type="submit">Skapa encounter</button>
                    </form>

                    <form onSubmit={handleObservation}>
                        <h2>Ny notering</h2>
                        <input placeholder="Encounter-id" value={encounterId} onChange={onEncounterIdChange} />
                        <textarea value={note} onChange={onNoteChange} />
                        <button type="submit">Skapa notering</button>
                    </form>

                    <form onSubmit={handleCondition}>
                        <h2>Ny diagnos</h2>
                        <input placeholder="Namn" value={diagName} onChange={onDiagNameChange} />
                        <textarea value={diagText} onChange={onDiagTextChange} />
                        <button type="submit">Skapa diagnos</button>
                    </form>
                </>
            )}
        </div>
    );
}