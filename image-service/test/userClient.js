import { badGateway } from './errors.js';

const USER_SERVICE_URL = process.env.USER_SERVICE_URL || 'http://user-service:8080';

async function exists(path) {
    let res;
    try {
        res = await fetch(USER_SERVICE_URL + path, { signal: AbortSignal.timeout(5000) });
    } catch (err) {
        throw badGateway('Kunde inte nå user-service');
    }
    if (res.status === 404) {
        return false;
    }
    if (!res.ok) {
        throw badGateway('user-service svarade ' + res.status);
    }
    return true;
}

export function patientExists(patientId) {
    return exists('/api/patients/' + patientId);
}

export function practitionerExists(practitionerId) {
    return exists('/api/practitioners/' + practitionerId);
}
