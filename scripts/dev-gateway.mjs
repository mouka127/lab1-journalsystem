 // Gateway skript
import http from 'node:http';

const routes = [
    { test: (url) => /^\/api\/patients\/\d+\/(encounters|conditions|journal)/.test(url), port: 8082 },
    { test: (url) => url.startsWith('/api/users'), port: 8081 },
    { test: (url) => url.startsWith('/api/practitioners'), port: 8081 },
    { test: (url) => url.startsWith('/api/directory'), port: 8081 },
    { test: (url) => url.startsWith('/api/patients'), port: 8081 },
    { test: (url) => url.startsWith('/api/encounters'), port: 8082 },
    { test: (url) => url.startsWith('/api/observations'), port: 8082 },
    { test: (url) => url.startsWith('/api/conditions'), port: 8082 },
    { test: (url) => url.startsWith('/api/messages'), port: 8083 },
    { test: (url) => url.startsWith('/api/images'), port: 8084 },
    { test: (url) => url.startsWith('/api/search'), port: 8085 },
];

const server = http.createServer(function (req, res) {
    if (req.url === '/health') {
        res.writeHead(200, { 'Content-Type': 'text/plain' });
        res.end('UP');
        return;
    }
    const path = req.url.split('?')[0];
    const route = routes.find(function (item) { return item.test(path); });
    if (!route) {
        res.writeHead(404);
        res.end();
        return;
    }
    const proxy = http.request({
        hostname: '127.0.0.1',
        port: route.port,
        path: req.url,
        method: req.method,
        headers: req.headers,
    }, function (upstream) {
        res.writeHead(upstream.statusCode, upstream.headers);
        upstream.pipe(res);
    });
    proxy.on('error', function () {
        res.writeHead(502);
        res.end();
    });
    req.pipe(proxy);
});

server.listen(8080, function () {
    console.log('dev-gateway on 8080');
});