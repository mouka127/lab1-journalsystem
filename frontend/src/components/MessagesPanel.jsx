import { useEffect, useState } from 'react';
import { getMessages, getPractitioners, sendMessage } from '../api';

export default function MessagesPanel({ user }) {
    const isPatient = user.role === 'PATIENT';

    const [messages, setMessages] = useState([]);
    const [practitioners, setPractitioners] = useState([]);
    const [recipientId, setRecipientId] = useState('');
    const [text, setText] = useState('');
    const [error, setError] = useState('');

    async function loadMessages() {
        try {
            const list = await getMessages(user.userId);
            setMessages(list);
        } catch (err) {
            setError('Kunde inte hämta meddelanden');
        }
    }

    async function loadPractitioners() {
        if (!isPatient) {
            return;
        }
        try {
            const list = await getPractitioners();
            setPractitioners(list);
        } catch (err) {
            setError('Kunde inte hämta läkare/personal');
        }
    }

    useEffect(function () {
        loadMessages();
        loadPractitioners();
    }, []);

    function onRecipientChange(e) {
        setRecipientId(e.target.value);
    }

    function onTextChange(e) {
        setText(e.target.value);
    }

    async function handleSend(e) {
        e.preventDefault();
        setError('');

        if (text.trim() === '' || recipientId === '') {
            setError('Välj mottagare och skriv ett meddelande');
            return;
        }

        try {
            await sendMessage({
                senderId: user.userId,
                recipientId: Number(recipientId),
                content: text,
            });
            setText('');
            loadMessages();
        } catch (err) {
            setError('Meddelandet kunde inte skickas');
        }
    }

    // Patienter som skrivit till läkare/personal (för svars-dropdown)
    const replyPatients = [];
    if (!isPatient) {
        for (let i = 0; i < messages.length; i++) {
            const m = messages[i];
            if (m.senderRole === 'PATIENT') {
                let alreadyAdded = false;
                for (let j = 0; j < replyPatients.length; j++) {
                    if (replyPatients[j].userId === m.senderId) {
                        alreadyAdded = true;
                    }
                }
                if (!alreadyAdded) {
                    replyPatients.push({
                        userId: m.senderId,
                        name: m.senderName,
                    });
                }
            }
        }
    }

    const messageItems = [];
    if (messages.length === 0) {
        messageItems.push(
            <li className="info">Inga meddelanden ännu.</li>
        );
    } else {
        for (let i = 0; i < messages.length; i++) {
            const m = messages[i];
            messageItems.push(
                <li>
                    <strong>{m.senderName}</strong> → {m.recipientName}
                    <p>{m.content}</p>
                    <small>{m.sentAt}</small>
                </li>
            );
        }
    }

    const practitionerOptions = [];
    for (let i = 0; i < practitioners.length; i++) {
        const p = practitioners[i];
        practitionerOptions.push(
            <option value={p.userId}>
                {p.firstName} {p.lastName} ({p.title || p.role})
            </option>
        );
    }

    const patientOptions = [];
    for (let i = 0; i < replyPatients.length; i++) {
        const p = replyPatients[i];
        patientOptions.push(
            <option value={p.userId}>
                {p.name}
            </option>
        );
    }

    return (
        <div className="stack">
            <h2>Meddelanden</h2>
            {error !== '' && <p className="error">{error}</p>}

            <button type="button" className="secondary" onClick={loadMessages}>
                Uppdatera
            </button>

            <ul className="journal-list">
                {messageItems}
            </ul>

            <form className="stack" onSubmit={handleSend}>
                <h3>{isPatient ? 'Skicka meddelande' : 'Svara patient'}</h3>

                {isPatient && (
                    <select value={recipientId} onChange={onRecipientChange}>
                        <option value="">Välj läkare/personal</option>
                        {practitionerOptions}
                    </select>
                )}

                {!isPatient && (
                    <select value={recipientId} onChange={onRecipientChange}>
                        <option value="">Välj patient att svara</option>
                        {patientOptions}
                    </select>
                )}

                <textarea
                    value={text}
                    onChange={onTextChange}
                    placeholder="Skriv meddelande"
                />
                <button type="submit">Skicka</button>
            </form>
        </div>
    );
}