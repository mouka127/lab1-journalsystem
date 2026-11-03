const API = '/api';

async function post(path, body){
    const res = await fetch(`${API}${path}`, {
        method: 'POST',
        headers: {'Content-Type': 'application/json'},
        body: JSON.stringify(body),
    });
    if (!res.ok) throw new Error(`Request failed:${res.status}`);
    return res.json();
}

export const createUser = (body) => post('/users/create', body);
export const login = (body) => post('/users/login', body);
export const createEncounter = (body) => post('/encounters/new', body);
export const createObservation = (body) => post('/observations/new', body);
export const createCondition = (body) => post('/conditions/new', body);