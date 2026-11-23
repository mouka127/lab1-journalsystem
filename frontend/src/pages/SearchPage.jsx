import { useEffect, useState } from 'react';
import {
    getPractitioners,
    searchPatients,
    searchPractitionerEncounters,
    searchPractitionerPatients,
} from '../api';

function todayInStockholm() {
    return new Intl.DateTimeFormat('sv-SE', {
        timeZone: 'Europe/Stockholm',
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
    }).format(new Date());
}

export default function SearchPage({ user, onOpenPatient }) {
    const [name, setName] = useState('');
    const [condition, setCondition] = useState('');
    const [personalNumber, setPersonalNumber] = useState('');
    const [email, setEmail] = useState('');
    const [location, setLocation] = useState('');
    const [freeText, setFreeText] = useState('');
    const [hits, setHits] = useState([]);
    const [practitioners, setPractitioners] = useState([]);
    const [practitionerId, setPractitionerId] = useState(String(user.practitionerId || ''));
    const [date, setDate] = useState(todayInStockholm());
    const [ownPatients, setOwnPatients] = useState([]);
    const [encounters, setEncounters] = useState([]);
    const [info, setInfo] = useState('');

    useEffect(function () {
        getPractitioners()
            .then(function (list) { setPractitioners(list); })
            .catch(function () { setInfo('Kunde inte hämta läkare'); });
    }, []);

    async function handleSearch(event) {
        event.preventDefault();
        setInfo('');
        try {
            const list = await searchPatients({
                name: name,
                condition: condition,
                personalNumber: personalNumber,
                email: email,
                location: location,
                q: freeText,
            });
            setHits(list);
        } catch (err) {
            setInfo('Sökningen misslyckades');
        }
    }

    async function handlePractitioner(event) {
        event.preventDefault();
        setInfo('');
        if (practitionerId === '') {
            setInfo('Välj en läkare');
            return;
        }
        try {
            const patients = await searchPractitionerPatients(practitionerId);
            const day = await searchPractitionerEncounters(practitionerId, date);
            setOwnPatients(patients);
            setEncounters(day);
        } catch (err) {
            setInfo('Kunde inte hämta läkarens patienter');
        }
    }

    const hitItems = [];
    if (hits.length === 0) {
        hitItems.push(<li className="info" key="none">Inga träffar ännu.</li>);
    } else {
        for (let i = 0; i < hits.length; i++) {
            const hit = hits[i];
            const conditions = (hit.conditions || []).join(', ');
            hitItems.push(
                <li key={hit.patientId}>
                    <strong>{hit.firstName} {hit.lastName}</strong>
                    <p>{hit.personalNumber} · {hit.email}</p>
                    <p>Diagnoser: {conditions || 'inga'}</p>
                    <button type="button" onClick={function () { onOpenPatient(hit.patientId); }}>
                        Visa journal
                    </button>
                </li>
            );
        }
    }

    const practitionerOptions = [];
    for (let i = 0; i < practitioners.length; i++) {
        const practitioner = practitioners[i];
        practitionerOptions.push(
            <option value={practitioner.practitionerId} key={practitioner.practitionerId}>
                {practitioner.firstName} {practitioner.lastName}
            </option>
        );
    }

    const ownItems = [];
    for (let i = 0; i < ownPatients.length; i++) {
        const patient = ownPatients[i];
        ownItems.push(
            <li key={patient.patientId}>
                <button type="button" className="secondary search-hit" onClick={function () { onOpenPatient(patient.patientId); }}>
                    {patient.firstName} {patient.lastName}
                </button>
            </li>
        );
    }

    const encounterItems = [];
    if (encounters.length === 0) {
        encounterItems.push(<li className="info" key="empty">Inga besök den dagen.</li>);
    } else {
        for (let i = 0; i < encounters.length; i++) {
            const encounter = encounters[i];
            encounterItems.push(
                <li key={encounter.id}>
                    <strong>{encounter.dateTime}</strong>
                    <p>{encounter.patientName} · {encounter.location} {encounter.organization}</p>
                    <p>{(encounter.observations || []).join(' · ')}</p>
                </li>
            );
        }
    }

    let infoBox = null;
    if (info !== '') {
        infoBox = <p className="info">{info}</p>;
    }

    return (
        <div className="card wide stack">
            <h1>Sök</h1>
            {infoBox}

            <form className="stack" onSubmit={handleSearch}>
                <h2>Patienter</h2>
                <input placeholder="Namn" value={name} onChange={function (e) { setName(e.target.value); }} />
                <input placeholder="Diagnos" value={condition} onChange={function (e) { setCondition(e.target.value); }} />
                <input placeholder="Personnummer" value={personalNumber} onChange={function (e) { setPersonalNumber(e.target.value); }} />
                <input placeholder="E-post" value={email} onChange={function (e) { setEmail(e.target.value); }} />
                <input placeholder="Plats eller organisation" value={location} onChange={function (e) { setLocation(e.target.value); }} />
                <input placeholder="Fritext" value={freeText} onChange={function (e) { setFreeText(e.target.value); }} />
                <button type="submit">Sök patienter</button>
            </form>
            <ul className="journal-list">{hitItems}</ul>

            <form className="stack" onSubmit={handlePractitioner}>
                <h2>Läkare</h2>
                <select value={practitionerId} onChange={function (e) { setPractitionerId(e.target.value); }}>
                    <option value="">Välj läkare</option>
                    {practitionerOptions}
                </select>
                <input type="date" value={date} onChange={function (e) { setDate(e.target.value); }} />
                <button type="submit">Visa patienter och besök</button>
            </form>

            <section>
                <h3>Patienter</h3>
                <ul className="journal-list">{ownItems}</ul>
            </section>
            <section>
                <h3>Besök under dagen</h3>
                <ul className="journal-list">{encounterItems}</ul>
            </section>
        </div>
    );
}
