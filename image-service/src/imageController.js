import express from 'express';
import multer from 'multer';
import * as imageService from './imageService.js';

const upload = multer({
    storage: multer.memoryStorage(),
    limits: { fileSize: 20 * 1024 * 1024 },
});

function handle(work) {
    return function (req, res, next) {
        work(req, res).catch(next);
    };
}

const router = express.Router();

router.get('/', handle(async function (req, res) {
    res.json(await imageService.listImages(req.query.patientId));
}));

router.post('/', upload.single('file'), handle(async function (req, res) {
    res.status(201).json(await imageService.uploadImage(req.file, req.body));
}));

router.get('/:id', handle(async function (req, res) {
    res.json(await imageService.getImage(req.params.id));
}));

router.get('/:id/file', handle(async function (req, res) {
    const file = await imageService.getImageFile(req.params.id);
    res.set('Cache-Control', 'no-cache');
    res.type(file.contentType);
    res.sendFile(file.path);
}));

router.post('/:id/annotate', handle(async function (req, res) {
    res.json(await imageService.annotateImage(req.params.id, req.body));
}));

export default router;
