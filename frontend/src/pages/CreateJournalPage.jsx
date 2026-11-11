import { useEffect, useState } from 'react';
import {
    createEncounter,
    createObservation,
    createCondition,
    getAllPatients,
    getPatientInfo,
} from '../api';
import PatientJournalView from '../components/PatientJournalView';

export default function CreateJournalPage({ user, selectedPatientId }) {
    let startPatientId = '';
    if (selectedPatientId !== null && selectedPatientId !== undefined) {
        startPatientId = String(selectedPatientId);
    }

    const [patients, setPatients] = useState([]);
    const [patientId, setPatientId] = useState(startPatientId);
    const [patientInfo, setPatientInfo] = useState(null);
    const [info, setInfo] = useState('');
    const [location, setLocation] = useState('');
    const [organization, setOrganization] = useState('');
    const [note, setNote] = useState('');
    const [diagName, setDiagName] = useState('');
    const [diagText, setDiagText] = useState('');

    useEffect(function () {
        getAllPatients()
            .then(function (list) {
                setPatients(list);
            })
            .catch(function () {
                setInfo('Kunde inte hämta patienter');
            });
    }, []);

    useEffect(function () {
        if (patientId === '') {
            setPatientInfo(null);
            return;
        }

        getPatientInfo(Number(patientId))
            .then(function (data) {
                setPatientInfo(data);
            })
            .catch(function () {
                setInfo('Kunde inte hämta patient');
            });
    }, [patientId]);

    function onPatientChange(e) {
        setPatientId(e.target.value);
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

    const patientOptions = [];
    for (let i = 0; i < patients.length; i++) {
        const p = patients[i];
        patientOptions.push(
            <option value={p.patientId}>
                {p.firstName} {p.lastName}
            </option>
        );
    }

    let infoBox = null;
    if (info !== '') {
        infoBox = <p className="info">{info}</p>;
    }

    return (
        <div className="card wide stack">
            <h1>Skapa journal</h1>
            {infoBox}

            <form className="stack" onSubmit={handleCreateJournal}>
                <label>
                    Patient
                    <select value={patientId} onChange={onPatientChange}>
                        <option value="">Välj patient</option>
                        {patientOptions}
                    </select>
                </label>

                <input placeholder="Plats" value={location} onChange={onLocationChange} />
                <input placeholder="Organisation" value={organization} onChange={onOrganizationChange} />
                <textarea placeholder="Notering" value={note} onChange={onNoteChange} />
                <input placeholder="Diagnosnamn" value={diagName} onChange={onDiagNameChange} />
                <textarea placeholder="Diagnosbeskrivning" value={diagText} onChange={onDiagTextChange} />
                <button type="submit">Skapa journal</button>
            </form>

            <PatientJournalView patientInfo={patientInfo} />
        </div>
    );
}