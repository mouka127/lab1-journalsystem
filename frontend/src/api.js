const API = '/api';

async function post(path, body) {
    const res = await fetch(API + path, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(body),
    });

    if (!res.ok) {
        throw new Error('Request failed: ' + res.status);
    }

    const text = await res.text();
    if (text === '') {
        return null;
    }
    return JSON.parse(text);
}

async function get(path) {
    const res = await fetch(API + path);

    if (!res.ok) {
        throw new Error('Request failed: ' + res.status);
    }

    return res.json();
}

export function createUser(body) {
    return post('/users/create', body);
}

export function login(body) {
    return post('/users/login', body);
}

export function createEncounter(body) {
    return post('/encounters/new', body);
}

export function createObservation(body) {
    return post('/observations/new', body);
}

export function createCondition(body) {
    return post('/conditions/new', body);
}

export function getPatientInfo(patientId) {
    return get('/patients/' + patientId);
}

export function getMessages(userId) {
    return get('/messages/' + userId);
}

export function getPractitioners() {
    return get('/practitioners/all');
}

export function sendMessage(body) {
    return post('/messages/send', body);
}

export function markMessageRead(messageId, userId) {
    return post('/messages/' + messageId + '/read?userId=' + userId, {});
}

export function getAllPatients(){
    return get('/patients/all');
}