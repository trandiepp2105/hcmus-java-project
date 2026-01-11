# SSL Certificates Directory

Place your SSL certificates here for HTTPS configuration.

## Required Files

- `certificate.crt` - SSL certificate
- `private.key` - Private key
- `ca_bundle.crt` - CA bundle (optional)

## Generate Self-Signed Certificate (for development)

```bash
openssl req -x509 -nodes -days 365 -newkey rsa:2048 \
  -keyout nginx/ssl/private.key \
  -out nginx/ssl/certificate.crt \
  -subj "/C=VN/ST=HoChiMinh/L=HoChiMinh/O=Hotello/CN=localhost"
```

## Note

- Do NOT commit real SSL certificates to version control
- Add `*.key`, `*.crt` to `.gitignore`
- Use Let's Encrypt for production SSL certificates
