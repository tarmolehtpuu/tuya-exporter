/*
    tuya-exporter - Prometheus exporter for Tuya devices
    Copyright 2026 Tarmo Lehtpuu

    Licensed under the Apache License, Version 2.0 (the "License");
    you may not use this file except in compliance with the License.
    You may obtain a copy of the License at

        http://www.apache.org/licenses/LICENSE-2.0

    Unless required by applicable law or agreed to in writing, software
    distributed under the License is distributed on an "AS IS" BASIS,
    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
    See the License for the specific language governing permissions and
    limitations under the License.
 */
package ee.moo.tuya.exporter;

import com.sun.net.httpserver.HttpServer;
import ee.moo.tiny.common.log.Logger;
import ee.moo.tuya.exporter.api.auth.AuthenticationFilter;
import ee.moo.tuya.exporter.api.device.DeviceController;
import ee.moo.tuya.exporter.api.health.HealthzController;
import ee.moo.tuya.exporter.api.health.ReadyzController;
import ee.moo.tuya.exporter.api.metrics.MetricsController;
import ee.moo.tuya.exporter.device.Device;
import ee.moo.tuya.exporter.device.DeviceRegistry;

import java.io.File;
import java.io.FileInputStream;
import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.Executors;

public class Application {

    private static final Logger log = new Logger(Application.class);

    private final Map<String, String> env;

    private List<Device> devices = new ArrayList<>();

    private HttpServer server;

    private DeviceRegistry registry;

    public Application(Map<String, String> env) {
        this.env = env;
    }

    static void main() throws Exception {
        var app = new Application(System.getenv());

        app.startDriver();
        app.startRegistry(true);
        app.startServer();
    }

    public DeviceRegistry getRegistry() {
        return registry;
    }

    public void startDriver() throws Exception {
        log.info("Device Driver starting...");

        var driver = "tinytuya";
        if (env.containsKey("DEVICE_DRIVER")) {
            driver = env.get("DEVICE_DRIVER");
        }

        Device.setDriver(driver);

        var file = new File("devices.properties");
        if (env.containsKey("DEVICE_CONFIG")) {
            file = new File(env.get("DEVICE_CONFIG"));
        }

        var properties = new Properties();
        try (var is = new FileInputStream(file)) {
            properties.load(is);
        }

        devices = Device.load(properties);

        log.info("Device Driver started");
    }

    public void startRegistry(boolean poll) {
        log.info("Device Registry starting...");
        registry = new DeviceRegistry(devices);
        if (poll) {
            registry.start();
            log.info("Device registry started (POLL)");
        } else {
            log.info("Device registry started (NOPOLL)");
        }
    }

    public void startServer() throws Exception {
        log.info("HttpServer starting...");

        var host = "0.0.0.0";
        if (env.containsKey("LISTEN_HOST")) {
            host = env.get("LISTEN_HOST");
        }

        var port = 8080;
        if (env.containsKey("LISTEN_PORT")) {
            port = Integer.parseInt(env.get("LISTEN_PORT"));
        }

        server = HttpServer.create(new InetSocketAddress(host, port), 0);
        server.setExecutor(Executors.newVirtualThreadPerTaskExecutor());

        server.createContext("/healthz", new HealthzController());
        log.info("Context: /healthz -> HealthzController");

        server.createContext("/readyz", new ReadyzController());
        log.info("Context: /readyz  -> ReadyzController");

        server.createContext("/metrics", new MetricsController(registry));
        log.info("Context: /metrics -> MetricsController");

        var context = server.createContext("/api/v1/devices", new DeviceController("/api/v1", devices));
        if (env.containsKey("BEARER_TOKEN")) {
            context.getFilters().add(new AuthenticationFilter(env.get("BEARER_TOKEN")));
            log.info("Context: /api/v1/devices -> DevicesController (SECURED)");
        } else {
            log.warn("Context: /api/v1/devices -> DevicesController (UNSECURED)");
        }

        server.start();

        log.info("Started HttpServer on %s:%d", host, port);
    }

    public void stop() {
        if (server != null) {
            log.info("HttpServer shutting down...");
            server.stop(1);
            log.info("HttpServer stopped");
        }
        if (registry != null) {
            log.info("Device Registry shutting down...");
            registry.stop();
            log.info("Device Registry stopped");
        }
        if (devices != null) {
            log.info("Device Driver shutting down...");
            devices = new ArrayList<>();
            Device.resetDriver();
            log.info("Device Driver stopped");
        }
    }
}
