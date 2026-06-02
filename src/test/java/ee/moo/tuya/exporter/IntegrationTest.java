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

import ee.moo.tiny.common.util.StringUtil;
import ee.moo.tuya.exporter.device.Device;
import ee.moo.tuya.exporter.device.DeviceStats;
import ee.moo.tuya.exporter.device.driver.TestDriver;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.time.Duration;
import java.util.Map;
import java.util.stream.Collectors;

import static java.nio.charset.StandardCharsets.UTF_8;

public abstract class IntegrationTest {

    public static final String APPLICATION_HOST = "127.0.0.1";
    public static final int APPLICATION_PORT = 8081;

    public static final String DEVICE_CONFIG = "src/test/resources/test.properties";
    public static final String DEVICE_DRIVER = "test";

    public static final Duration HTTP_CONN_TIMEOUT = Duration.ofMillis(2000);
    public static final Duration HTTP_READ_TIMEOUT = Duration.ofMillis(2000);

    protected static Application application;

    protected static HttpClient http;

    @BeforeAll
    public static void beforeAll() throws Exception {
        var env = Map.of(
            "LISTEN_HOST", APPLICATION_HOST,
            "LISTEN_PORT", String.valueOf(APPLICATION_PORT),
            "DEVICE_CONFIG", DEVICE_CONFIG,
            "DEVICE_DRIVER", DEVICE_DRIVER
        );

        application = new Application(env);
        application.startDriver();
        application.startRegistry(false);
        application.startServer();
    }

    @AfterAll
    public static void afterAll() {
        if (application != null) {
            application.stop();
            application = null;
        }
    }

    public static String resource(String path) throws IOException {
        try (var is = IntegrationTest.class.getResourceAsStream(path)) {
            if (is == null) {
                throw new FileNotFoundException(String.format("Resource not found: %s", path));
            }

            try (var reader = new BufferedReader(new InputStreamReader(is, UTF_8))) {
                return reader.lines().collect(Collectors.joining("\n"));
            }
        }
    }

    public void deviceOn(Integer... ids) {
        for (var id : ids) {
            ((TestDriver) Device.getDriver()).addStatus(id, true);
        }
    }

    public void deviceOff(Integer... ids) {
        for (var id : ids) {
            ((TestDriver) Device.getDriver()).addStatus(id, false);
        }
    }

    public void deviceStats(Integer id, DeviceStats stats) {
        ((TestDriver) Device.getDriver()).addStats(id, stats);
    }

    public URI appUri(String path) throws URISyntaxException {
        return new URI(String.format("http://%s:%d%s", APPLICATION_HOST, APPLICATION_PORT, path));
    }

    public HttpRequest appRequest(String path) throws URISyntaxException {
        return appRequest(path, "GET", "");
    }

    public HttpRequest appRequest(String path, String method) throws URISyntaxException {
        return appRequest(path, method, "");
    }

    public HttpRequest appRequest(String path, String method, String body) throws URISyntaxException {
        var builder = HttpRequest.newBuilder()
            .timeout(HTTP_READ_TIMEOUT)
            .uri(appUri(StringUtil.trim(path)));

        if (!StringUtil.equals("GET", method)) {
            builder.method(method, HttpRequest.BodyPublishers.ofString(body));
        }

        return builder.build();
    }

    @BeforeEach
    public void beforeEach() {
        Device.setDriver(DEVICE_DRIVER);

        http = HttpClient.newBuilder()
            .connectTimeout(HTTP_CONN_TIMEOUT)
            .build();
    }

    @AfterEach
    public void afterEach() {
        http.close();
        http = null;

        Device.resetDriver();
    }
}