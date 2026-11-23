import fs from 'node:fs';
import sharp from 'sharp';

const NAMED = new Set(['black', 'white', 'red', 'blue', 'green', 'yellow', 'orange']);

export function httpError(status, message) {
    const err = new Error(message);
    err.status = status;
    return err;
}

export function safeColor(value, fallback) {
    if (typeof value !== 'string') {
        return fallback;
    }
    const trimmed = value.trim();
    if (/^#[0-9a-fA-F]{6}$/.test(trimmed)) {
        return trimmed;
    }
    const lower = trimmed.toLowerCase();
    if (NAMED.has(lower)) {
        return lower;
    }
    return fallback;
}

export function escapeXml(value) {
    return String(value)
        .replaceAll('&', '&amp;')
        .replaceAll('<', '&lt;')
        .replaceAll('>', '&gt;')
        .replaceAll('"', '&quot;')
        .replaceAll("'", '&apos;');
}

function clamp(value, min, max, fallback) {
    const number = Number(value);
    if (!Number.isFinite(number)) {
        return fallback;
    }
    return Math.min(max, Math.max(min, number));
}

export function normalizeAnnotation(body) {
    if (body === null || typeof body !== 'object') {
        throw httpError(400, 'Annotation saknas');
    }
    const strokes = Array.isArray(body.strokes) ? body.strokes : [];
    const texts = Array.isArray(body.texts) ? body.texts : [];
    if (strokes.length > 400 || texts.length > 80) {
        throw httpError(400, 'För många ritobjekt');
    }

    const cleanStrokes = [];
    for (const stroke of strokes) {
        if (stroke === null || !Array.isArray(stroke.points) || stroke.points.length < 2) {
            throw httpError(400, 'Ett streck behöver minst två punkter');
        }
        if (stroke.points.length > 4000) {
            throw httpError(400, 'Strecket är för långt');
        }
        const points = [];
        for (const point of stroke.points) {
            const x = Number(point.x);
            const y = Number(point.y);
            if (!Number.isFinite(x) || !Number.isFinite(y)) {
                throw httpError(400, 'Ogiltig punkt');
            }
            points.push({ x, y });
        }
        cleanStrokes.push({
            points,
            color: stroke.color,
            width: stroke.width,
        });
    }

    const cleanTexts = [];
    for (const text of texts) {
        if (text === null || typeof text.text !== 'string' || text.text.trim() === '') {
            throw httpError(400, 'Text saknas');
        }
        if (text.text.length > 200) {
            throw httpError(400, 'Texten är för lång');
        }
        const x = Number(text.x);
        const y = Number(text.y);
        if (!Number.isFinite(x) || !Number.isFinite(y)) {
            throw httpError(400, 'Ogiltig textposition');
        }
        cleanTexts.push({
            x,
            y,
            text: text.text,
            color: text.color,
            size: text.size,
        });
    }

    if (cleanStrokes.length === 0 && cleanTexts.length === 0) {
        throw httpError(400, 'Inget att rita');
    }
    return { strokes: cleanStrokes, texts: cleanTexts };
}

export function buildSvg(width, height, strokes, texts) {
    const parts = [];
    for (const stroke of strokes) {
        const points = stroke.points
            .map(function (point) {
                return point.x.toFixed(2) + ',' + point.y.toFixed(2);
            })
            .join(' ');
        const color = safeColor(stroke.color, '#d92d20');
        const strokeWidth = clamp(stroke.width, 1, 40, 3);
        parts.push(
            '<polyline points="' + points + '" fill="none" stroke="' + color +
            '" stroke-width="' + strokeWidth + '" stroke-linecap="round" stroke-linejoin="round"/>'
        );
    }
    for (const text of texts) {
        const color = safeColor(text.color, '#101828');
        const size = clamp(text.size, 8, 96, 28);
        parts.push(
            '<text x="' + text.x + '" y="' + text.y + '" fill="' + color +
            '" font-size="' + size + '" font-family="sans-serif">' + escapeXml(text.text) + '</text>'
        );
    }
    return '<?xml version="1.0" encoding="UTF-8"?>' +
        '<svg width="' + width + '" height="' + height + '" viewBox="0 0 ' + width + ' ' + height +
        '" xmlns="http://www.w3.org/2000/svg">' + parts.join('') + '</svg>';
}

export async function applyAnnotation(filePath, annotation) {
    const meta = await sharp(filePath, { failOn: 'none' }).metadata();
    if (!meta.width || !meta.height) {
        throw httpError(400, 'Bilden saknar storlek');
    }
    const svg = buildSvg(meta.width, meta.height, annotation.strokes, annotation.texts);
    const rendered = await sharp(filePath, { failOn: 'none' })
        .composite([{ input: Buffer.from(svg) }])
        .png()
        .toBuffer();
    const tempPath = filePath + '.tmp';
    await fs.promises.writeFile(tempPath, rendered);
    await fs.promises.rename(tempPath, filePath);
    return { width: meta.width, height: meta.height };
}
