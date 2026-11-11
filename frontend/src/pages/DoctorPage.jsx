import { useEffect, useState } from 'react';
import {
    createEncounter,
    createObservation,
    createCondition,
    getPatientInfo,
    getAllPatients,
} from '../api';
import MessagesPanel from './MessagesPanel';

export default function DoctorPage({ user, onLogout }) {
    const [page, setPage] = useState('patients');

    const [patients, setPatients] = useState([]);
    const [patientsError, setPatientsError] = useState('');

    const [patientId, setPatientId] = useState('');
    const [patientInfo, setPatientInfo] = useState(null);
    const [info, setInfo] = useState('');

    const [location, setLocation] = useState('');
    const [organization, setOrganization] = useState('');
    const [note, setNote] = useState('');
    const [diagName, setDiagName] = useState('');
    const [diagText, setDiagText] = useState('');

    const practitionerId = user.practitionerId;

    async function loadPatients() {
        setPatientsError('');
        try {
            const list = await getAllPatients();
            setPatients(list);
        } catch (err) {
            setPatientsError('Kunde inte hämta patienter');
        }
    }

    async function loadPatient(id) {
        setInfo('');
        setPatientInfo(null);
        try {
            const data = await getPatientInfo(Number(id));
            setPatientInfo(data);
        } catch (err) {
            setInfo('Kunde inte hämta patient');
        }
    }

    useEffect(function () {
        loadPatients();
    }, []);

    useEffect(function () {
        if (page === 'patients') {
            loadPatients();
        }
    }, [page]);

    function showPatients() {
        setPage('patients');
    }

    function showJournal() {
        setPage('journal');
    }

    function showMessages() {
        setPage('messages');
    }

    function openPatient(id) {
        setPatientId(String(id));
        setPage('patient');
        loadPatient(id);
    }

    function onPatientSelect(e) {
        setPatientId(e.target.value);
        setPatientInfo(null);
    }

    function onLocationChange(e) {
        setLocation(e.target.value);
    }

    function onOrganizationChange(e) {
        setOrganization(e.target.value);
    }

    function onNoteChange(e) {
        setNote(e.target.value);
    }

    function onDiagNameChange(e) {
        setDiagName(e.target.value);
    }

    function onDiagTextChange(e) {
        setDiagText(e.target.value);
    }

    async function handleCreateJournal(e) {
        e.preventDefault();
        setInfo('');

        if (patientId === '') {
            setInfo('Välj en patient först');
            return;
        }

        try {
            const newEncounterId = await createEncounter({
                patientId: Number(patientId),
                practitionerId: practitionerId,
                location: location,
                organization: organization,
            });

            await createObservation({
                text: note,
                encounterId: newEncounterId,
                patientId: Number(patientId),
                practitionerId: practitionerId,
            });

            await createCondition({
                name: diagName,
                text: diagText,
                patientId: Number(patientId),
                practitionerId: practitionerId,
            });

            setInfo('Journal skapad (encounter ' + newEncounterId + ')');
            setLocation('');
            setOrganization('');
            setNote('');
            setDiagName('');
            setDiagText('');
            loadPatient(patientId);
        } catch (err) {
            setInfo('Kunde inte skapa journal');
        }
    }

    const conditions = patientInfo && patientInfo.conditions ? patientInfo.conditions : [];
    const encounters = patientInfo && patientInfo.encounters ? patientInfo.encounters : [];

    return (
        <div className="stack wide-wrap">
            <nav className="navbar">
                <strong>
                    {user.firstName} ({user.role})
                </strong>
                <div className="nav-links">
                    <button
                        type="button"
                        className={page === 'patients' || page === 'patient' ? 'active' : ''}
                        onClick={showPatients}
                    >
                        Patienter
                    </button>
                    <button
                        type="button"
                        className={page === 'journal' ? 'active' : ''}
                        onClick={showJournal}
                    >
                        Skapa journal
                    </button>
                    <button
                        type="button"
                        className={page === 'messages' ? 'active' : ''}
                        onClick={showMessages}
                    >
                        Meddelanden
                    </button>
                    <button type="button" className="secondary" onClick={onLogout}>
                        Logga ut
                    </button>
                </div>
            </nav>

            {page === 'patients' && (
                <div className="card wide stack">
                    <h1>Alla patienter</h1>
                    {patientsError !== '' && <p className="error">{patientsError}</p>}

                    <ul className="journal-list">
                        {patients.length === 0 && (
                            <li className="info">Inga patienter ännu.</li>
                        )}
                        {patients.map(function (p) {
                            return (
                                <li key={p.patientId}>
                                    <strong>
                                        {p.firstName} {p.lastName}
                                    </strong>
                                    <p>Personnr: {p.personalNumber}</p>
                                    <p>Id: {p.patientId}</p>
                                    <button
                                        type="button"
                                        onClick={function () {
                                            openPatient(p.patientId);
                                        }}
                                    >
                                        Visa journal
                                    </button>
                                </li>
                            );
                        })}
                    </ul>
                </div>
            )}

            {page === 'patient' && (
                <div className="card wide stack">
                    <button type="button" className="secondary" onClick={showPatients}>
                        Tillbaka till patienter
                    </button>

                    {info !== '' && <p className="error">{info}</p>}
                    {!patientInfo && info === '' && <p className="info">Hämtar journal…</p>}

                    {patientInfo && (
                        <div className="stack">
                            <h1>
                                {patientInfo.firstName} {patientInfo.lastName}
                            </h1>
                            <p>{patientInfo.personalNumber}</p>
                            <p>{patientInfo.email}</p>
                            <p>Patient-id: {patientInfo.patientId}</p>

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
                                {encounters.length === 0 && (
                                    <p className="info">Inga vårdkontakter.</p>
                                )}
                                <ul className="journal-list">
                                    {encounters.map(function (enc) {
                                        const observations = enc.observations ? enc.observations : [];
                                        return (
                                            <li key={enc.id}>
                                                <strong>{enc.dateTime}</strong>
                                                <p>
                                                    {enc.location} {enc.organization}
                                                </p>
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

                            <button type="button" onClick={showJournal}>
                                Skapa journal för denna patient
                            </button>
                        </div>
                    )}
                </div>
            )}

            {page === 'journal' && (
                <div className="card wide stack">
                    <h1>Skapa journal</h1>
                    {info !== '' && <p className="info">{info}</p>}

                    <form className="stack" onSubmit={handleCreateJournal}>
                        <label>
                            Patient
                            <select value={patientId} onChange={onPatientSelect}>
                                <option value="">Välj patient</option>
                                {patients.map(function (p) {
                                    return (
                                        <option key={p.patientId} value={p.patientId}>
                                            {p.firstName} {p.lastName}
                                        </option>
                                    );
                                })}
                            </select>
                        </label>

                        <input
                            placeholder="Plats"
                            value={location}
                            onChange={onLocationChange}
                        />
                        <input
                            placeholder="Organisation"
                            value={organization}
                            onChange={onOrganizationChange}
                        />
                        <textarea
                            placeholder="Notering"
                            value={note}
                            onChange={onNoteChange}
                        />
                        <input
                            placeholder="Diagnosnamn"
                            value={diagName}
                            onChange={onDiagNameChange}
                        />
                        <textarea
                            placeholder="Diagnosbeskrivning"
                            value={diagText}
                            onChange={onDiagTextChange}
                        />

                        <button type="submit">Skapa journal</button>
                    </form>

                    {patientInfo && (
                        <div className="stack">
                            <h2>
                                Journal för {patientInfo.firstName} {patientInfo.lastName}
                            </h2>

                            <section>
                                <h3>Diagnoser</h3>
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
                                <h3>Vårdkontakter</h3>
                                {encounters.length === 0 && (
                                    <p className="info">Inga vårdkontakter.</p>
                                )}
                                <ul className="journal-list">
                                    {encounters.map(function (enc) {
                                        const observations = enc.observations ? enc.observations : [];
                                        return (
                                            <li key={enc.id}>
                                                <strong>{enc.dateTime}</strong>
                                                <p>
                                                    {enc.location} {enc.organization}
                                                </p>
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

            {page === 'messages' && (
                <div className="card wide">
                    <MessagesPanel user={user} />
                </div>
            )}
        </div>
    );
}