export default function Navbar({ user, page, setPage, onLogout }) {
    function goPatients() { setPage('patients'); }
    function goJournal() { setPage('journal'); }
    function goMessages() { setPage('messages'); }

    return (
        <nav className="navbar">
            <strong>{user.firstName} ({user.role})</strong>
            <div className="nav-links">
                <button type="button" className={page === 'patients' ? 'active' : ''} onClick={goPatients}>
                    Patienter
                </button>
                <button type="button" className={page === 'journal' ? 'active' : ''} onClick={goJournal}>
                    Skapa journal
                </button>
                <button type="button" className={page === 'messages' ? 'active' : ''} onClick={goMessages}>
                    Meddelanden
                </button>
                <button type="button" className="secondary" onClick={onLogout}>
                    Logga ut
                </button>
            </div>
        </nav>
    );
}