import fs from 'node:fs/promises';
import path from 'node:path';

const DATA_DIR = process.env.DATA_DIR || path.resolve('data');
const FILE_DIR = path.join(DATA_DIR, 'files');
const INDEX_FILE = path.join(DATA_DIR, 'images.json');

let queue = Promise.resolve();

function locked(work) {
    const next = queue.then(work, work);
    queue = next.catch(function () {});
    return next;
}

async function readAll() {
    try {
        const text = await fs.readFile(INDEX_FILE, 'utf8');
        return JSON.parse(text);
    } catch (err) {
        if (err.code === 'ENOENT') {
            return [];
        }
        throw err;
    }
}

async function writeAll(images) {
    const tmp = INDEX_FILE + '.tmp';
    await fs.writeFile(tmp, JSON.stringify(images, null, 2));
    await fs.rename(tmp, INDEX_FILE);
}

export async function init() {
    await fs.mkdir(FILE_DIR, { recursive: true });
}

export function filePath(image) {
    return path.join(FILE_DIR, image.fileName);
}

export async function findById(id) {
    const images = await readAll();
    for (let i = 0; i < images.length; i++) {
        if (images[i].id === id) {
            return images[i];
        }
    }
    return null;
}

export async function findByPatientId(patientId) {
    const images = await readAll();
    const result = [];
    for (let i = 0; i < images.length; i++) {
        if (images[i].patientId === patientId) {
            result.push(images[i]);
        }
    }
    return result;
}

export function save(image) {
    return locked(async function () {
        const images = await readAll();
        let replaced = false;
        for (let i = 0; i < images.length; i++) {
            if (images[i].id === image.id) {
                images[i] = image;
                replaced = true;
            }
        }
        if (!replaced) {
            images.push(image);
        }
        await writeAll(images);
        return image;
    });
}

export function writeFile(image, buffer) {
    return fs.writeFile(filePath(image), buffer);
}

export function withFileLock(work) {
    return locked(work);
}
