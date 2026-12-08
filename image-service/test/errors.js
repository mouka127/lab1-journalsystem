export function apiError(status, message) {
    const err = new Error(message);
    err.status = status;
    return err;
}

export function badRequest(message) {
    return apiError(400, message);
}

export function notFound(message) {
    return apiError(404, message);
}

export function forbidden(message) {
    return apiError(403, message);
}

export function badGateway(message) {
    return apiError(502, message);
}
