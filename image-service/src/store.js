import fs from 'node:fs';
import path from 'node:path';

export class ImageStore {
    constructor(dataDir) {
        this.dataDir = dataDir;
        this.fileDir = path.join(dataDir, 'files');
        this.indexPath = path.join(dataDir, 'index.json');
        fs.mkdirSync(this.fileDir, { recursive: true });
        if (!fs.existsSync(this.indexPath)) {
            fs.writeFileSync(this.indexPath, '[]');
        }
    }

    list(patientId) {
        const images = this.read();
        if (patientId === undefined || patientId === null || patientId === '') {
            return images;
        }
        const id = Number(patientId);
        return images.filter(function (image) {
            return image.patientId === id;
        });
    }

    get(id) {
        return this.read().find(function (image) {
            return image.id === id;
        });
    }

    add(image) {
        const images = this.read();
        images.push(image);
        this.write(images);
        return image;
    }

    update(id, patch) {
        const images = this.read();
        const index = images.findIndex(function (image) {
            return image.id === id;
        });
        if (index === -1) {
            return null;
        }
        images[index] = { ...images[index], ...patch };
        this.write(images);
        return images[index];
    }

    filePath(image) {
        return path.join(this.fileDir, image.filename);
    }

    read() {
        const raw = fs.readFileSync(this.indexPath, 'utf8');
        const parsed = JSON.parse(raw);
        if (!Array.isArray(parsed)) {
            return [];
        }
        return parsed;
    }

    write(images) {
        const temp = this.indexPath + '.tmp';
        fs.writeFileSync(temp, JSON.stringify(images, null, 2));
        fs.renameSync(temp, this.indexPath);
    }
}
