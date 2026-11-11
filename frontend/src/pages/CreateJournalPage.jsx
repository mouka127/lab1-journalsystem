import { useEffect, useState } from 'react';
import {createEncounter, createObservation, createCondition, getAllPatients, getPatientInfo} from '../api';
import PatientJournalView from '../components/PatientJournalView.jsx';

export default function CreateJournalPage({ user, selectedPatientId }) {
    const [patients, setPatients] = useState([]);
    const [patientId, setPatientId] = useState(selectedPatientId ? String(selectedPatientId) : '');
    const [patientInfo, setPatientInfo] = useState(null);
    const [info, setInfo] = useState('');
    const [location, setLocation] = useState('');
    const [organization, setOrganization] = useState('');
    const [note, setNote] = useState('');
    const [diagName, setDiagName] = useState('');
    const [diagText, setDiagText] = useState('');

    useEffect(function () {
        getAllPatients().then(setPatients).catch(function () {
            setInfo('Kunde inte hämta patienter');
        });
    }, []);

    useEffect(function () {
        if (patientId === '') {
            setPatientInfo(null);
            return;
        }
        getPatientInfo(Number(patientId))
            .then(setPatientInfo)
            .catch(function () {
                setInfo('Kunde inte hämta patient');
            });
    }, [patientId]);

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
                practitionerId: user.practitionerId,
                location: location,
                organization: organization,
            });

            await createObservation({
                text: note,
                encounterId: newEncounterId,
                patientId: Number(patientId),
                practitionerId: user.practitionerId,
            });

            await createCondition({
                name: diagName,
                text: diagText,
                patientId: Number(patientId),
                practitionerId: user.practitionerId,
            });

            setInfo('Journal skapad (encounter ' + newEncounterId + ')');
            setLocation('');
            setOrganization('');
            setNote('');
            setDiagName('');
            setDiagText('');

            const data = await getPatientInfo(Number(patientId));
            setPatientInfo(data);
        } catch (err) {
            setInfo('Kunde inte skapa journal');
        }
    }

    return (
        <div className="card wide stack">
            <h1>Skapa journal</h1>
            {info !== '' && <p className="info">{info}</p>}

            <form className="stack" onSubmit={handleCreateJournal}>
                <label>
                    Patient
                    <select value={patientId} onChange={function (e) { setPatientId(e.target.value); }}>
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

                <input placeholder="Plats" value={location} onChange={function (e) { setLocation(e.target.value); }} />
                <input placeholder="Organisation" value={organization} onChange={function (e) { setOrganization(e.target.value); }} />
                <textarea placeholder="Notering" value={note} onChange={function (e) { setNote(e.target.value); }} />
                <input placeholder="Diagnosnamn" value={diagName} onChange={function (e) { setDiagName(e.target.value); }} />
                <textarea placeholder="Diagnosbeskrivning" value={diagText} onChange={function (e) { setDiagText(e.target.value); }} />
                <button type="submit">Skapa journal</button>
            </form>

            <PatientJournalView patientInfo={patientInfo} />
        </div>
    );
}