import crypto from 'node:crypto';
import sharp from 'sharp';
import { applyAnnotation, normalizeAnnotation } from './annotate.js';
import { badRequest, forbidden, notFound } from './errors.js';
import * as imageRepository from './imageRepository.js';
import { patientExists, practitionerExists } from './userClient.js';

const FORMATS = {
    png: { extension: 'png', contentType: 'image/png' },
    jpeg: { extension: 'jpg', contentType: 'image/jpeg' },
    webp: { extension: 'webp', contentType: 'image/webp' },
    gif: { extension: 'gif', contentType: 'image/gif' },
};

function toId(value, message) {
    const number = Number(value);
    if (!Number.isInteger(number) || number <= 0) {
        throw badRequest(message);
    }
    return number;
}

function toDto(image) {
    return {
        id: image.id,
        patientId: image.patientId,
        practitionerId: image.practitionerId,
        encounterId: image.encounterId,
        contentType: image.contentType,
        createdAt: image.createdAt,
        updatedAt: image.updatedAt,
    };
}

function now() {
    return new Date().toISOString();
}

async function requirePractitioner(practitionerId) {
    if (!(await practitionerExists(practitionerId))) {
        throw forbidden('Endast vårdpersonal får ändra bilder');
    }
}

async function findImage(id) {
    const image = await imageRepository.findById(id);
    if (image === null) {
        throw notFound('Bilden finns inte');
    }
    return image;
}

export async function listImages(patientIdValue) {
    const patientId = toId(patientIdValue, 'patientId saknas');
    const images = await imageRepository.findByPatientId(patientId);
    images.sort(function (a, b) {
        return b.createdAt.localeCompare(a.createdAt);
    });
    const result = [];
    for (let i = 0; i < images.length; i++) {
        result.push(toDto(images[i]));
    }
    return result;
}

export async function getImage(id) {
    return toDto(await findImage(id));
}

export async function getImageFile(id) {
    const image = await findImage(id);
    return { path: imageRepository.filePath(image), contentType: image.contentType };
}

export async function uploadImage(file, fields) {
    if (!file) {
        throw badRequest('Ingen bild skickades');
    }
    const patientId = toId(fields.patientId, 'patientId saknas');
    const practitionerId = toId(fields.practitionerId, 'practitionerId saknas');
    let encounterId = null;
    if (fields.encounterId !== undefined && fields.encounterId !== '') {
        encounterId = toId(fields.encounterId, 'Ogiltigt encounterId');
    }

    let meta;
    try {
        meta = await sharp(file.buffer).metadata();
    } catch (err) {
        throw badRequest('Filen är ingen bild');
    }
    const format = FORMATS[meta.format];
    if (!format) {
        throw badRequest('Bildformatet stöds inte');
    }

    await requirePractitioner(practitionerId);
    if (!(await patientExists(patientId))) {
        throw badRequest('Patienten finns inte');
    }

    const id = crypto.randomUUID();
    const image = {
        id: id,
        patientId: patientId,
        practitionerId: practitionerId,
        encounterId: encounterId,
        fileName: id + '.' + format.extension,
        contentType: format.contentType,
        createdAt: now(),
        updatedAt: now(),
    };
    await imageRepository.writeFile(image, file.buffer);
    await imageRepository.save(image);
    return toDto(image);
}

export async function annotateImage(id, body) {
    const input = body || {};
    const practitionerId = toId(input.practitionerId, 'practitionerId saknas');
    const annotation = normalizeAnnotation(input);
    const image = await findImage(id);
    await requirePractitioner(practitionerId);

    await imageRepository.withFileLock(function () {
        return applyAnnotation(imageRepository.filePath(image), annotation);
    });

    image.updatedAt = now();
    image.lastEditedBy = practitionerId;
    await imageRepository.save(image);
    return toDto(image);
}
