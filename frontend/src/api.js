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