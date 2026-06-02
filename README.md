# tuya-exporter ![Static Badge](https://img.shields.io/badge/version-0.0.2-blue)

### ENV

```

- DEVICE_CONFIG
- DEVICE_DRIVER
- LOG_LEVEL
- BEARER_TOKEN
- LISTEN_ADDR
- LISTEN_PORT
```

### API

#### Health:

```
- GET /healthz
- GET /readyz
```

#### Metrics:

```
- GET /metrics
```

#### Devices:

```
- GET  /api/v1/devices
- GET  /api/v1/devices/1
- GET  /api/v1/devices/1/status
- GET  /api/v1/devices/1/stats
- POST /api/v1/devices/1/on
- POST /api/v1/devices/1/off
- POST /api/v1/devices/1/toggle
```