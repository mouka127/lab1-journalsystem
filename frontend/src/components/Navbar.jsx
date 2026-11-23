export default function Navbar({ user, page, setPage, onLogout }) {
    let patientsClass = '';
    if (page === 'patients' || page === 'patient') {
        patientsClass = 'active';
    }

    let journalClass = '';
    if (page === 'journal') {
        journalClass = 'active';
    }

    let messagesClass = '';
    if (page === 'messages') {
        messagesClass = 'active';
    }

    let searchClass = '';
    if (page === 'search') {
        searchClass = 'active';
    }

    function goPatients() { setPage('patients'); }
    function goJournal() { setPage('journal'); }
    function goMessages() { setPage('messages'); }
    function goSearch() { setPage('search'); }

    return (
        <nav className="navbar">
            <strong>{user.firstName} ({user.role})</strong>
            <div className="nav-links">
                <button type="button" className={patientsClass} onClick={goPatients}>Patienter</button>
                <button type="button" className={journalClass} onClick={goJournal}>Skapa journal</button>
                <button type="button" className={messagesClass} onClick={goMessages}>Meddelanden</button>
                <button type="button" className={searchClass} onClick={goSearch}>Sök</button>
                <button type="button" className="secondary" onClick={onLogout}>Logga ut</button>
            </div>
        </nav>
    );
}