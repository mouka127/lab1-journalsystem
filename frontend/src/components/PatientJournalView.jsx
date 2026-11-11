export default function PatientJournalView({ patientInfo }) {
    if (!patientInfo) {
        return null;
    }

    const conditions = patientInfo.conditions ? patientInfo.conditions : [];
    const encounters = patientInfo.encounters ? patientInfo.encounters : [];

    return (
        <div className="stack">
            <h2>
                {patientInfo.firstName} {patientInfo.lastName}
            </h2>
            <p>{patientInfo.personalNumber}</p>
            <p>{patientInfo.email}</p>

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
                {encounters.length === 0 && <p className="info">Inga vårdkontakter.</p>}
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
    );
}