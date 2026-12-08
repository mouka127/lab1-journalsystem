import multer from 'multer';

export default function apiExceptionHandler(err, req, res, next) {
    if (res.headersSent) {
        next(err);
        return;
    }
    if (err instanceof multer.MulterError) {
        res.status(400).json({ message: 'Ogiltig uppladdning: ' + err.code });
        return;
    }
    if (err.type === 'entity.parse.failed' || err.type === 'entity.too.large') {
        res.status(400).json({ message: 'Ogiltig förfrågan' });
        return;
    }
    if (err.status) {
        res.status(err.status).json({ message: err.message });
        return;
    }
    console.error(err);
    res.status(500).json({ message: 'Internt fel' });
}
