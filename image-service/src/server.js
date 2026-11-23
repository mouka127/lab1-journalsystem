import express from 'express';
import fs from 'node:fs';
import path from 'node:path';
import { randomUUID } from 'node:crypto';
import multer from 'multer';
import { applyAnnotation, httpError, normalizeAnnotation } from './annotate.js';
import { ImageStore } from './store.js';

const PORT = Number(process.env.PORT || 8080);
const DATA_DIR = process.env.DATA_DIR || '/data';
const USER_SERVICE_URL = process.env.USER_SERVICE_URL || 'http://user-service:8080';

const store = new ImageStore(DATA_DIR);
const upload = multer({
    storage: multer.memoryStorage(),
    limits: { fileSize: 15 * 1024 * 1024 },
});

const app = express();
app.use(express.json({ limit: '1mb' }));

app.use(function (req, res, next) {
    res.setHeader('Access-Control-Allow-Origin', '*');
    res.setHeader('Access-Control-Allow-Headers', 'Content-Type');
    res.setHeader('Access-Control-Allow-Methods', 'GET,POST,OPTIONS');
    if (req.method === 'OPTIONS') {
        res.sendStatus(204);
        return;
    }
    next();
});

app.get('/health', function (req, res) {
    res.json({ status: 'UP' });
});

app.get('/api/images', function (req, res) {
    res.json(store.list(req.query.patientId));
});

app.get('/api/images/:id', function (req, res) {
    const image = store.get(req.params.id);
    if (!image) {
        res.status(404).json({ error: 'Bilden finns inte' });
        return;
    }
    res.json(image);
});

app.get('/api/images/:id/file', function (req, res) {
    const image = store.get(req.params.id);
    if (!image) {
        res.status(404).json({ error: 'Bilden finns inte' });
        return;
    }
    res.type(image.contentType || 'image/png');
    res.sendFile(store.filePath(image));
});

app.post('/api/images', upload.single('file'), async function (req, res, next) {
    try {
        if (!req.file) {
            throw httpError(400, 'Fil saknas');
        }
        const patientId = Number(req.body.patientId);
        const practitionerId = Number(req.body.practitionerId);
        if (!Number.isInteger(patientId) || patientId <= 0) {
            throw httpError(400, 'patientId saknas');
        }
        if (!Number.isInteger(practitionerId) || practitionerId <= 0) {
            throw httpError(400, 'practitionerId saknas');
        }
        await assertPatient(patientId);
        await assertCanEdit(practitionerId);

        const id = randomUUID();
        const filename = id + extensionFor(req.file.mimetype);
        const target = path.join(store.fileDir, filename);
        await fs.promises.writeFile(target, req.file.buffer);

        let encounterId = null;
        if (req.body.encounterId !== undefined && req.body.encounterId !== '') {
            encounterId = Number(req.body.encounterId);
            if (!Number.isInteger(encounterId)) {
                throw httpError(400, 'encounterId är ogiltigt');
            }
        }

        const image = store.add({
            id,
            patientId,
            practitionerId,
            encounterId,
            filename,
            contentType: req.file.mimetype || 'application/octet-stream',
            originalName: req.file.originalname || filename,
            createdAt: new Date().toISOString(),
            updatedAt: new Date().toISOString(),
        });
        res.status(201).json(image);
    } catch (err) {
        next(err);
    }
});

app.post('/api/images/:id/annotate', async function (req, res, next) {
    try {
        const image = store.get(req.params.id);
        if (!image) {
            throw httpError(404, 'Bilden finns inte');
        }
        const practitionerId = Number(req.body.practitionerId);
        if (!Number.isInteger(practitionerId) || practitionerId <= 0) {
            throw httpError(400, 'practitionerId saknas');
        }
        await assertCanEdit(practitionerId);
        const annotation = normalizeAnnotation(req.body);
        const filePath = store.filePath(image);
        await applyAnnotation(filePath, annotation);
        const pngName = image.id + '.png';
        if (image.filename !== pngName) {
            const nextPath = path.join(store.fileDir, pngName);
            await fs.promises.rename(filePath, nextPath);
        }
        const updated = store.update(image.id, {
            filename: pngName,
            contentType: 'image/png',
            updatedAt: new Date().toISOString(),
            editedBy: practitionerId,
        });
        res.json(updated);
    } catch (err) {
        next(err);
    }
});

app.use(function (err, req, res, next) {
    if (err instanceof multer.MulterError) {
        res.status(400).json({ error: 'Uppladdningen misslyckades' });
        return;
    }
    const status = err.status || 500;
    if (status >= 500) {
        console.error(err);
    }
    res.status(status).json({ error: err.message || 'Internt fel' });
});

async function assertPatient(patientId) {
    const response = await fetch(USER_SERVICE_URL + '/api/directory/patients/' + patientId);
    if (response.status === 404) {
        throw httpError(404, 'Patient finns inte');
    }
    if (!response.ok) {
        throw httpError(502, 'user-service svarade inte');
    }
}

async function assertCanEdit(practitionerId) {
    const response = await fetch(USER_SERVICE_URL + '/api/directory/practitioners/' + practitionerId);
    if (response.status === 404) {
        throw httpError(403, 'Bara läkare eller personal kan ändra bilder');
    }
    if (!response.ok) {
        throw httpError(502, 'user-service svarade inte');
    }
    const practitioner = await response.json();
    if (practitioner.role !== 'DOCTOR' && practitioner.role !== 'STAFF') {
        throw httpError(403, 'Bara läkare eller personal kan ändra bilder');
    }
}

function extensionFor(mime) {
    if (mime === 'image/jpeg') return '.jpg';
    if (mime === 'image/png') return '.png';
    if (mime === 'image/webp') return '.webp';
    if (mime === 'image/gif') return '.gif';
    return '.img';
}

export { app };

if (process.argv[1] && process.argv[1].endsWith('server.js')) {
    app.listen(PORT, function () {
        console.log('image-service listening on ' + PORT);
    });
}
