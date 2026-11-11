export default function Navbar({ user, page, setPage, onLogout }) {
    return (
        <nav className="navbar">
            <strong>
                {user.firstName} ({user.role})
            </strong>
            <div className="nav-links">
                <button
                    type="button"
                    className={page === 'patients' || page === 'patient' ? 'active' : ''}
                    onClick={function () { setPage('patients'); }}
                >
                    Patienter
                </button>
                <button
                    type="button"
                    className={page === 'journal' ? 'active' : ''}
                    onClick={function () { setPage('journal'); }}
                >
                    Skapa journal
                </button>
                <button
                    type="button"
                    className={page === 'messages' ? 'active' : ''}
                    onClick={function () { setPage('messages'); }}
                >
                    Meddelanden
                </button>
                <button type="button" className="secondary" onClick={onLogout}>
                    Logga ut
                </button>
            </div>
        </nav>
    );
}