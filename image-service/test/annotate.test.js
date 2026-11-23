import test from 'node:test';
import assert from 'node:assert/strict';
import fs from 'node:fs';
import os from 'node:os';
import path from 'node:path';
import sharp from 'sharp';
import { applyAnnotation, buildSvg, normalizeAnnotation } from '../src/annotate.js';

test('normalizeAnnotation kräver streck eller text', function () {
    assert.throws(function () {
        normalizeAnnotation({ strokes: [], texts: [] });
    }, function (err) {
        return err.status === 400;
    });
});

test('buildSvg ritar streck och text', function () {
    const svg = buildSvg(100, 80, [
        { points: [{ x: 1, y: 2 }, { x: 10, y: 20 }], color: '#ff0000', width: 4 },
    ], [
        { x: 8, y: 16, text: 'Hej <lab>', color: 'blue', size: 20 },
    ]);
    assert.match(svg, /polyline/);
    assert.match(svg, /Hej &lt;lab&gt;/);
    assert.match(svg, /stroke="#ff0000"/);
    assert.match(svg, /fill="blue"/);
});

test('applyAnnotation bränner in ritning och text i bilden', async function () {
    const dir = fs.mkdtempSync(path.join(os.tmpdir(), 'image-service-'));
    const file = path.join(dir, 'bild.png');
    await sharp({
        create: { width: 40, height: 30, channels: 3, background: { r: 255, g: 255, b: 255 } },
    }).png().toFile(file);
    const before = fs.readFileSync(file);

    await applyAnnotation(file, normalizeAnnotation({
        strokes: [{ points: [{ x: 2, y: 2 }, { x: 30, y: 20 }], color: 'red', width: 3 }],
        texts: [{ x: 4, y: 18, text: 'Notering', color: '#101828', size: 12 }],
    }));

    const after = fs.readFileSync(file);
    const meta = await sharp(after).metadata();
    assert.equal(meta.width, 40);
    assert.equal(meta.height, 30);
    assert.equal(meta.format, 'png');
    assert.notEqual(before.equals(after), true);
});
