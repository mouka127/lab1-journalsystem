import { useEffect, useState } from 'react';
import { getMessages, getPractitioners, sendMessage } from '../api.js';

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

    // För läkare/personal: möjliga mottagare = patienter som skrivit till dem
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

    return (
        <div className="stack">
            <h2>Meddelanden</h2>
            {error !== '' && <p className="error">{error}</p>}

            <button type="button" className="secondary" onClick={loadMessages}>
                Uppdatera
            </button>

            <ul className="journal-list">
                {messages.length === 0 && <li className="info">Inga meddelanden ännu.</li>}
                {messages.map(function (m) {
                    return (
                        <li key={m.id}>
                            <strong>{m.senderName}</strong> → {m.recipientName}
                            <p>{m.content}</p>
                            <small>{m.sentAt}</small>
                        </li>
                    );
                })}
            </ul>

            <form className="stack" onSubmit={handleSend}>
                <h3>{isPatient ? 'Skicka meddelande' : 'Svara patient'}</h3>

                {isPatient && (
                    <select value={recipientId} onChange={onRecipientChange}>
                        <option value="">Välj läkare/personal</option>
                        {practitioners.map(function (p) {
                            return (
                                <option key={p.userId} value={p.userId}>
                                    {p.firstName} {p.lastName} ({p.title || p.role})
                                </option>
                            );
                        })}
                    </select>
                )}

                {!isPatient && (
                    <select value={recipientId} onChange={onRecipientChange}>
                        <option value="">Välj patient att svara</option>
                        {replyPatients.map(function (p) {
                            return (
                                <option key={p.userId} value={p.userId}>
                                    {p.name}
                                </option>
                            );
                        })}
                    </select>
                )}

                <textarea value={text} onChange={onTextChange} placeholder="Skriv meddelande" />
                <button type="submit">Skicka</button>
            </form>
        </div>
    );
}