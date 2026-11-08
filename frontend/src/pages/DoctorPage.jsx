import { useState } from 'react';
import { createEncounter, createObservation, createCondition } from '../api';
import MessagesPanel from './MessagesPanel';

export default function DoctorPage({user, onLogout}) {
    const [patientId, setPatientId] = useState('');
    const [encounterId, setEncounterId] = useState('');
    const [location, setLocation] = useState('');
    const [organization, setOrganization] = useState('');
    const [note, setNote] = useState('');
    const [diagName, setDiagName] = useState('');
    const [diagText, setDiagText] = useState('');
    const [info, setInfo] = useState('');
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
        } catch (err) {
            setInfo('Kunde inte skapa notering');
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
        } catch (err) {
            setInfo('Kunde inte skapa diagnos');
        }
    }

    function logout() {
        onLogout();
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
                <button type="button" role="tab" aria-selected={tab === 'journal'}
                        className={tab === 'journal' ? 'tab active' : 'tab'} onClick={() => setTab('journal')}>
                    Journal
                </button>
                <button type="button" role="tab" aria-selected={tab === 'messages'}
                        className={tab === 'messages' ? 'tab active' : 'tab'} onClick={() => setTab('messages')}>
                    Meddelanden {unread > 0 && <span className="badge">{unread}</span>}
                </button>
            </div>

            {/* Hålls monterad så att olästa-räknaren uppdateras även på journalfliken */}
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
