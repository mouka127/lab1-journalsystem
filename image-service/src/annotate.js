import fs from 'node:fs/promises';
import sharp from 'sharp';
import { badRequest } from './errors.js';

const MAX_STROKES = 500;
const MAX_POINTS = 5000;
const MAX_TEXTS = 100;
const MAX_TEXT_LENGTH = 200;
const COLOR_PATTERN = /^(#[0-9a-fA-F]{3,8}|[a-zA-Z]{3,20})$/;

function toNumber(value, message) {
    const number = Number(value);
    if (!Number.isFinite(number)) {
        throw badRequest(message);
    }
    return number;
}

function clamp(value, min, max, fallback) {
    const number = Number(value);
    if (!Number.isFinite(number)) {
        return fallback;
    }
    return Math.min(max, Math.max(min, number));
}

function toColor(value) {
    if (typeof value === 'string' && COLOR_PATTERN.test(value)) {
        return value;
    }
    return '#d92d20';
}

export function escapeXml(value) {
    return String(value)
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&apos;');
}

export function normalizeAnnotation(body) {
    const input = body || {};
    const rawStrokes = Array.isArray(input.strokes) ? input.strokes : [];
    const rawTexts = Array.isArray(input.texts) ? input.texts : [];

    if (rawStrokes.length > MAX_STROKES || rawTexts.length > MAX_TEXTS) {
        throw badRequest('För många streck eller texter');
    }

    const strokes = [];
    for (let i = 0; i < rawStrokes.length; i++) {
        const stroke = rawStrokes[i] || {};
        const rawPoints = Array.isArray(stroke.points) ? stroke.points : [];
        if (rawPoints.length === 0) {
            continue;
        }
        if (rawPoints.length > MAX_POINTS) {
            throw badRequest('Strecket har för många punkter');
        }
        const points = [];
        for (let j = 0; j < rawPoints.length; j++) {
            const point = rawPoints[j] || {};
            points.push({
                x: toNumber(point.x, 'Ogiltig punkt i streck'),
                y: toNumber(point.y, 'Ogiltig punkt i streck'),
            });
        }
        strokes.push({
            points: points,
            color: toColor(stroke.color),
            width: clamp(stroke.width, 1, 40, 4),
        });
    }

    const texts = [];
    for (let i = 0; i < rawTexts.length; i++) {
        const item = rawTexts[i] || {};
        const text = typeof item.text === 'string' ? item.text.trim() : '';
        if (text === '') {
            continue;
        }
        if (text.length > MAX_TEXT_LENGTH) {
            throw badRequest('Texten är för lång');
        }
        texts.push({
            x: toNumber(item.x, 'Ogiltig position för text'),
            y: toNumber(item.y, 'Ogiltig position för text'),
            text: text,
            color: toColor(item.color),
            size: clamp(item.size, 8, 96, 28),
        });
    }

    if (strokes.length === 0 && texts.length === 0) {
        throw badRequest('Ritningen är tom');
    }

    return { strokes: strokes, texts: texts };
}

export function buildSvg(width, height, strokes, texts) {
    const parts = [];
    parts.push('<svg xmlns="http://www.w3.org/2000/svg" width="' + width + '" height="' + height
        + '" viewBox="0 0 ' + width + ' ' + height + '">');

    for (let i = 0; i < strokes.length; i++) {
        const stroke = strokes[i];
        let points = stroke.points;
        if (points.length === 1) {
            points = [points[0], points[0]];
        }
        const coords = [];
        for (let j = 0; j < points.length; j++) {
            coords.push(points[j].x + ',' + points[j].y);
        }
        parts.push('<polyline points="' + coords.join(' ') + '" fill="none" stroke="' + escapeXml(stroke.color)
            + '" stroke-width="' + stroke.width + '" stroke-linecap="round" stroke-linejoin="round"/>');
    }

    for (let i = 0; i < texts.length; i++) {
        const item = texts[i];
        parts.push('<text x="' + item.x + '" y="' + item.y + '" fill="' + escapeXml(item.color)
            + '" font-size="' + item.size + '" font-family="DejaVu Sans">' + escapeXml(item.text) + '</text>');
    }

    parts.push('</svg>');
    return parts.join('');
}

export async function applyAnnotation(filePath, annotation) {
    const original = await fs.readFile(filePath);
    const meta = await sharp(original).metadata();
    const svg = buildSvg(meta.width, meta.height, annotation.strokes, annotation.texts);

    const result = await sharp(original)
        .composite([{ input: Buffer.from(svg), top: 0, left: 0 }])
        .toFormat(meta.format)
        .toBuffer();

    await fs.writeFile(filePath, result);
}
