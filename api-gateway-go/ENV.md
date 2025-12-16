# API Gateway Environment Configuration

## Environment Files

This project uses environment variables for configuration. Three environment files are provided:

### 1. `.env.example`
Template file with all available configuration options. Use this as a reference.

### 2. `.env.development`
Development environment settings with local service URLs. Safe to commit.

### 3. `.env` (gitignored)
Your local environment file. Copy from `.env.development` and customize:
```bash
cp .env.development .env
```

### 4. `.env.production` (gitignored)
Production environment settings. Never commit this file.

---

## Usage

### Development
```bash
# Copy development template
cp .env.development .env

# Edit if needed
vim .env

# Run gateway
go run cmd/gateway/main.go
```

### Production
```bash
# Create production env file
cp .env.example .env.production

# Set all production values
vim .env.production

# Use environment-specific file
export $(cat .env.production | xargs)
./api-gateway
```

---

## Environment Variables

All config values from `config.yaml` can be overridden with environment variables using the prefix `GATEWAY_`.

### Pattern
```
GATEWAY_<SECTION>_<KEY>=value
GATEWAY_<SECTION>_<SUBSECTION>_<KEY>=value
```

### Examples
```bash
# Server
GATEWAY_SERVER_PORT=8080

# Redis
GATEWAY_REDIS_HOST=redis.production.com
GATEWAY_REDIS_PASSWORD=prod-password

# Services
GATEWAY_SERVICES_AUTHENTICATION_URL=https://auth.mim-hus.vn
GATEWAY_SERVICES_WEBHOOKSECRET=super-secret-key
```

---

## Security Notes

- ⚠️ **Never commit `.env` or `.env.production`**
- ✅ `.env.development` is safe to commit (local settings only)
- 🔒 Always use strong secrets in production
- 🔄 Rotate `WEBHOOKSECRET` regularly
