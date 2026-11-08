import { useCallback, useEffect, useState } from 'react';
import { getMessages, getPractitioners, markMessageRead, sendMessage } from '../api';

const ROLE_LABEL = {
    PATIENT: 'Patient',
    DOCTOR: 'Läkare',
    STAFF: 'Personal',
};

// Grupperar meddelanden per motpart (den andra personen i konversationen)
function groupByCounterpart(messages, myUserId) {
    const map = new Map();

    for (const m of messages) {
        const iAmSender = m.senderId === myUserId;
        const otherId = iAmSender ? m.recipientId : m.senderId;
        const otherName = iAmSender ? m.recipientName : m.senderName;
        const otherRole = iAmSender ? m.recipientRole : m.senderRole;

        if (!map.has(otherId)) {
            map.set(otherId, { userId: otherId, name: otherName, role: otherRole, messages: [], unread: 0 });
        }

        const convo = map.get(otherId);
        convo.messages.push(m);
        if (!iAmSender && !m.read) {
            convo.unread++;
        }
    }

    // Senaste aktivitet först
    return Array.from(map.values()).sort((a, b) => {
        const lastA = a.messages[a.messages.length - 1].sentAt;
        const lastB = b.messages[b.messages.length - 1].sentAt;
        return lastB.localeCompare(lastA);
    });
}

export default function MessagesPanel({ user, onUnreadChange }) {
    const isPatient = user.role === 'PATIENT';

    const [messages, setMessages] = useState([]);
    const [practitioners, setPractitioners] = useState([]);
    const [activeId, setActiveId] = useState(null);
    const [newRecipient, setNewRecipient] = useState('');
    const [text, setText] = useState('');
    const [error, setError] = useState('');

    const loadMessages = useCallback(async () => {
        try {
            const list = await getMessages(user.userId);
            setMessages(list);
        } catch (err) {
            setError('Kunde inte hämta meddelanden');
        }
    }, [user.userId]);

    useEffect(() => {
        loadMessages();
        const timer = setInterval(loadMessages, 15000);
        return () => clearInterval(timer);
    }, [loadMessages]);

    useEffect(() => {
        if (!isPatient) return;
        getPractitioners()
            .then(setPractitioners)
            .catch(() => setError('Kunde inte hämta läkare och personal'));
    }, [isPatient]);

    const conversations = groupByCounterpart(messages, user.userId);
    const totalUnread = conversations.reduce((sum, c) => sum + c.unread, 0);

    useEffect(() => {
        if (onUnreadChange) onUnreadChange(totalUnread);
    }, [totalUnread, onUnreadChange]);

    let active = conversations.find(c => c.userId === activeId);

    // Patienten har valt en mottagare som det ännu inte finns någon konversation med
    if (!active && activeId !== null && isPatient) {
        const p = practitioners.find(pr => pr.userId === activeId);
        if (p) {
            active = { userId: p.userId, name: p.firstName + ' ' + p.lastName, role: p.role, messages: [], unread: 0 };
        }
    }

    // Id:n på olästa meddelanden i den öppna konversationen, som en sträng
    // så att effekten nedan bara körs när de faktiskt ändras
    const unreadIds = active
        ? active.messages.filter(m => m.recipientId === user.userId && !m.read).map(m => m.id).join(',')
        : '';

    // Markera mottagna olästa meddelanden som lästa när konversationen öppnas
    useEffect(() => {
        if (unreadIds === '') return;
        const ids = unreadIds.split(',').map(Number);

        Promise.all(ids.map(id => markMessageRead(id, user.userId)))
            .then(loadMessages)
            .catch(() => {});
    }, [unreadIds, user.userId, loadMessages]);

    function openConversation(userId) {
        setActiveId(userId);
        setText('');
        setError('');
    }

    function onNewRecipientChange(e) {
        setNewRecipient(e.target.value);
    }

    function startNewConversation(e) {
        e.preventDefault();
        if (newRecipient === '') return;
        openConversation(Number(newRecipient));
        setNewRecipient('');
    }

    function onTextChange(e) {
        setText(e.target.value);
    }

    async function handleSend(e) {
        e.preventDefault();
        setError('');
        if (text.trim() === '' || !active) return;

        try {
            await sendMessage({
                senderId: user.userId,
                recipientId: active.userId,
                content: text,
            });
            setText('');
            await loadMessages();
        } catch (err) {
            setError('Meddelandet kunde inte skickas');
        }
    }

    return (
        <div className="stack">
            {isPatient && (
                <form className="row" onSubmit={startNewConversation}>
                    <select value={newRecipient} onChange={onNewRecipientChange} className="grow">
                        <option value="">Skriv till läkare eller personal…</option>
                        {practitioners.map(p => (
                            <option key={p.userId} value={p.userId}>
                                {p.firstName} {p.lastName} – {p.title || ROLE_LABEL[p.role]}
                            </option>
                        ))}
                    </select>
                    <button type="submit" disabled={newRecipient === ''}>Nytt meddelande</button>
                </form>
            )}

            {error !== '' && <p className="error">{error}</p>}

            <div className="messages">
                <ul className="conversation-list">
                    {conversations.length === 0 && (
                        <li className="info">
                            {isPatient
                                ? 'Inga meddelanden än. Välj en mottagare ovan för att skriva.'
                                : 'Inga meddelanden från patienter än.'}
                        </li>
                    )}
                    {conversations.map(c => (
                        <li key={c.userId}>
                            <button
                                type="button"
                                className={'conversation' + (active && active.userId === c.userId ? ' active' : '')}
                                onClick={() => openConversation(c.userId)}
                            >
                                <span>
                                    <strong>{c.name}</strong>
                                    <small>{ROLE_LABEL[c.role]}</small>
                                </span>
                                {c.unread > 0 && <span className="badge">{c.unread}</span>}
                            </button>
                        </li>
                    ))}
                </ul>

                <div className="thread">
                    {!active && <p className="info">Välj en konversation för att läsa och svara.</p>}

                    {active && (
                        <>
                            <h3>{active.name} <small>{ROLE_LABEL[active.role]}</small></h3>

                            <div className="bubbles">
                                {active.messages.length === 0 && (
                                    <p className="info">Skriv ditt första meddelande nedan.</p>
                                )}
                                {active.messages.map(m => (
                                    <div key={m.id} className={'bubble' + (m.senderId === user.userId ? ' mine' : '')}>
                                        <p>{m.content}</p>
                                        <time>{m.sentAt}</time>
                                    </div>
                                ))}
                            </div>

                            <form className="stack" onSubmit={handleSend}>
                                <textarea
                                    placeholder={isPatient ? 'Skriv ett meddelande' : 'Skriv ett svar'}
                                    value={text}
                                    onChange={onTextChange}
                                    maxLength={2000}
                                />
                                <button type="submit" disabled={text.trim() === ''}>
                                    {isPatient ? 'Skicka meddelande' : 'Skicka svar'}
                                </button>
                            </form>
                        </>
                    )}
                </div>
            </div>

            <button type="button" className="secondary" onClick={loadMessages}>Uppdatera</button>
        </div>
    );
}
