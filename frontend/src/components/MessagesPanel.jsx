import { useEffect, useState } from 'react';
import {
    createThread,
    sendMessage,
    getThreadsForPatient,
    getThreadsForPractitioner,
    getMessagesInThread,
    getPractitioners,
} from '../api';

export default function MessagesPanel({ user }) {
    const isPatient = user.role === 'PATIENT';

    const [threads, setThreads] = useState([]);
    const [selectedThreadId, setSelectedThreadId] = useState('');
    const [chat, setChat] = useState([]);
    const [text, setText] = useState('');
    const [error, setError] = useState('');

    const [practitioners, setPractitioners] = useState([]);
    const [partnerId, setPartnerId] = useState('');
    const [subject, setSubject] = useState('');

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

    async function loadThreads() {
        try {
            let list = [];
            if (isPatient) {
                list = await getThreadsForPatient(user.patientId);
            } else {
                list = await getThreadsForPractitioner(user.practitionerId);
            }
            setThreads(list);
        } catch (err) {
            setError('Kunde inte hämta trådar');
        }
    }

    async function openThread(threadId) {
        setSelectedThreadId(String(threadId));
        setError('');
        try {
            const list = await getMessagesInThread(threadId);
            setChat(list);
        } catch (err) {
            setError('Kunde inte hämta meddelanden');
            setChat([]);
        }
    }

    useEffect(function () {
        loadThreads();
        loadPractitioners();
    }, []);

    function onTextChange(e) {
        setText(e.target.value);
    }

    function onPartnerChange(e) {
        setPartnerId(e.target.value);
    }

    function onSubjectChange(e) {
        setSubject(e.target.value);
    }

    async function handleSend(e) {
        e.preventDefault();
        setError('');

        if (selectedThreadId === '') {
            setError('Välj en tråd först');
            return;
        }

        if (text.trim() === '') {
            setError('Skriv ett meddelande');
            return;
        }

        try {
            await sendMessage({
                threadId: Number(selectedThreadId),
                senderId: user.userId,
                content: text,
            });
            setText('');
            openThread(selectedThreadId);
        } catch (err) {
            setError('Kunde inte skicka');
        }
    }

    async function handleCreateThread(e) {
        e.preventDefault();
        setError('');

        if (!isPatient) {
            setError('Bara patienter kan starta en tråd');
            return;
        }

        if (partnerId === '' || subject.trim() === '') {
            setError('Välj läkare/personal och skriv ämne');
            return;
        }

        try {
            const threadId = await createThread({
                patientId: user.patientId,
                practitionerId: Number(partnerId),
                subject: subject,
            });

            setSubject('');
            setPartnerId('');
            await loadThreads();
            openThread(threadId);
        } catch (err) {
            setError('Kunde inte skapa tråd');
        }
    }

    const threadButtons = [];
    if (threads.length === 0) {
        threadButtons.push(<p className="info">Inga trådar ännu.</p>);
    } else {
        for (let i = 0; i < threads.length; i++) {
            const t = threads[i];

            let title = t.subject;
            if (title === undefined || title === null || String(title).trim() === '') {
                title = 'Tråd';
            }

            let btnClass = '';
            if (String(t.id) === selectedThreadId) {
                btnClass = 'active';
            }

            threadButtons.push(
                <button
                    key={t.id}
                    type="button"
                    className={btnClass}
                    onClick={function () {
                        openThread(t.id);
                    }}
                >
                    {title}
                </button>
            );
        }
    }

    const chatItems = [];
    if (selectedThreadId === '') {
        chatItems.push(<p className="info">Välj en tråd till vänster.</p>);
    } else if (chat.length === 0) {
        chatItems.push(<p className="info">Inga meddelanden i tråden.</p>);
    } else {
        for (let i = 0; i < chat.length; i++) {
            const m = chat[i];
            let senderLabel = 'Användare ' + m.senderId;
            if (Number(m.senderId) === Number(user.userId)) {
                senderLabel = 'Du';
            }
            chatItems.push(
                <div className="chat-bubble" key={m.id}>
                    <strong>{senderLabel}</strong>
                    <p>{m.content}</p>
                    <small>{m.sentAt}</small>
                </div>
            );
        }
    }

    const practitionerOptions = [];
    for (let i = 0; i < practitioners.length; i++) {
        const p = practitioners[i];
        practitionerOptions.push(
            <option value={p.practitionerId}>
                {p.firstName} {p.lastName}
            </option>
        );
    }

    let errorBox = null;
    if (error !== '') {
        errorBox = <p className="error">{error}</p>;
    }

    let sendForm = null;
    if (selectedThreadId !== '') {
        sendForm = (
            <form className="stack" onSubmit={handleSend}>
        <textarea
            value={text}
            onChange={onTextChange}
            placeholder="Skriv meddelande"
        />
                <button type="submit">Skicka</button>
            </form>
        );
    }

    let newThreadForm = null;
    if (isPatient) {
        newThreadForm = (
            <form className="stack" onSubmit={handleCreateThread}>
                <h3>Ny tråd</h3>
                <select value={partnerId} onChange={onPartnerChange}>
                    <option value="">Välj läkare/personal</option>
                    {practitionerOptions}
                </select>
                <input
                    placeholder="Ämne"
                    value={subject}
                    onChange={onSubjectChange}
                />
                <button type="submit">Skapa tråd</button>
            </form>
        );
    }

    return (
        <div className="stack">
            <h2>Meddelanden</h2>
            {errorBox}

            <div className="messages-layout">
                <aside className="messages-sidebar">
                    <h3>Trådar</h3>
                    {threadButtons}
                </aside>

                <section className="messages-chat">
                    {chatItems}
                    {sendForm}
                </section>
            </div>

            {newThreadForm}
        </div>
    );
}