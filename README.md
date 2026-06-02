# tuya-exporter ![Static Badge](https://img.shields.io/badge/version-0.0.2-blue) ![Endpoint Badge](https://img.shields.io/endpoint?url=https%3A%2F%2Fgist.githubusercontent.com%2Ftarmolehtpuu%2Fd75adfaf96b8a3d7c0f6a592441909c0%2Fraw%2Ffe470ca8c5676d3308bf1428c65a65df2ebe2822%2Ftuya-exporter-junit-tests.json) ![Endpoint Badge](https://img.shields.io/endpoint?url=https%3A%2F%2Fgist.githubusercontent.com%2Ftarmolehtpuu%2Fd75adfaf96b8a3d7c0f6a592441909c0%2Fraw%2Ffe470ca8c5676d3308bf1428c65a65df2ebe2822%2Ftuya-exporter-jacoco-coverage.json)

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