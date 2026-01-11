# Nginx Configuration

This directory contains Nginx configuration files for the Hotello project.

## Structure

```
nginx/
├── nginx.conf          # Main Nginx configuration
├── conf.d/            # Server block configurations
│   └── default.conf   # Default server configuration (placeholder)
└── ssl/               # SSL certificates (if needed)
```

## Current Status

Nginx is currently configured as a **placeholder** service. The default configuration includes:

- Health check endpoint at `/health`
- Default response at `/`
- Commented examples for:
  - Backend API proxy (Spring Boot)
  - Frontend static files serving
  - SSL configuration

## Future Use Cases

### 1. Reverse Proxy for Backend API
Uncomment and configure the backend proxy section in `conf.d/default.conf` to:
- Route API requests to Spring Boot backend
- Load balancing (if multiple backend instances)
- API rate limiting
- Request/response caching

### 2. Serve Frontend Application
Configure to serve:
- React/Vue/Angular frontend
- Static assets with caching
- SPA routing support

### 3. SSL/TLS Configuration
Add SSL certificates to `ssl/` directory and configure HTTPS.

### 4. Load Balancing
Configure multiple upstream servers for high availability.

## Environment Variables

In `.env` file:
```env
NGINX_HTTP_PORT=80
NGINX_HTTPS_PORT=443
```

## Testing

To test Nginx configuration:
```bash
docker-compose exec nginx nginx -t
```

To reload Nginx:
```bash
docker-compose exec nginx nginx -s reload
```

## Access

- HTTP: http://localhost:80
- HTTPS: https://localhost:443 (when configured)
- Health check: http://localhost:80/health
