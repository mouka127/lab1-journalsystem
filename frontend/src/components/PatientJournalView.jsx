export default function PatientJournalView({ patientInfo }) {
    if (patientInfo === null) {
        return null;
    }

    let conditions = [];
    if (patientInfo.conditions !== undefined && patientInfo.conditions !== null) {
        conditions = patientInfo.conditions;
    }

    let encounters = [];
    if (patientInfo.encounters !== undefined && patientInfo.encounters !== null) {
        encounters = patientInfo.encounters;
    }

    const conditionItems = [];
    if (conditions.length === 0) {
        conditionItems.push(<p className="info">Inga diagnoser.</p>);
    } else {
        for (let i = 0; i < conditions.length; i++) {
            const c = conditions[i];
            conditionItems.push(
                <li>
                    <strong>{c.name}</strong>
                    <p>{c.text}</p>
                </li>
            );
        }
    }

    const encounterItems = [];
    if (encounters.length === 0) {
        encounterItems.push(<p className="info">Inga vårdkontakter.</p>);
    } else {
        for (let i = 0; i < encounters.length; i++) {
            const enc = encounters[i];

            let observations = [];
            if (enc.observations !== undefined && enc.observations !== null) {
                observations = enc.observations;
            }

            const observationItems = [];
            for (let j = 0; j < observations.length; j++) {
                const o = observations[j];
                observationItems.push(<li>{o.description}</li>);
            }

            encounterItems.push(
                <li>
                    <strong>{enc.dateTime}</strong>
                    <p>
                        {enc.location} {enc.organization}
                    </p>
                    <ul className="notes">{observationItems}</ul>
                </li>
            );
        }
    }

    return (
        <div className="stack">
            <h2>
                {patientInfo.firstName} {patientInfo.lastName}
            </h2>
            <p>{patientInfo.personalNumber}</p>
            <p>{patientInfo.email}</p>

            <section>
                <h3>Diagnoser</h3>
                <ul className="journal-list">{conditionItems}</ul>
            </section>

            <section>
                <h3>Vårdkontakter</h3>
                <ul className="journal-list">{encounterItems}</ul>
            </section>
        </div>
    );
}