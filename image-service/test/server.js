import express from 'express';
import apiExceptionHandler from './apiExceptionHandler.js';
import imageController from './imageController.js';
import * as imageRepository from './imageRepository.js';

const PORT = Number(process.env.PORT || 8080);

const app = express();
app.use(express.json({ limit: '5mb' }));
app.use(function (req, res, next) {
    res.set('Access-Control-Allow-Origin', '*');
    res.set('Access-Control-Allow-Headers', 'Content-Type');
    res.set('Access-Control-Allow-Methods', 'GET, POST, OPTIONS');
    if (req.method === 'OPTIONS') {
        res.sendStatus(204);
        return;
    }
    next();
});

app.get('/health', function (req, res) {
    res.type('text/plain').send('UP');
});

app.use('/api/images', imageController);
app.use(apiExceptionHandler);

await imageRepository.init();
app.listen(PORT, function () {
    console.log('image-service on ' + PORT);
});
