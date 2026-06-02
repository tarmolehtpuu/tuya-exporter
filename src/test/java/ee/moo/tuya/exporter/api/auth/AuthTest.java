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
package ee.moo.tuya.exporter.api.auth;

import ee.moo.tiny.common.util.StringUtil;
import ee.moo.tuya.exporter.Application;
import ee.moo.tuya.exporter.IntegrationTest;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class AuthTest extends IntegrationTest {

    @BeforeAll
    public static void beforeAll() throws Exception {
        if (application != null) {
            application.stop();
            application = null;
        }

        var env = Map.of(
            "LISTEN_HOST", APPLICATION_HOST,
            "LISTEN_PORT", String.valueOf(APPLICATION_PORT),
            "DEVICE_CONFIG", DEVICE_CONFIG,
            "DEVICE_DRIVER", DEVICE_DRIVER,
            "BEARER_TOKEN", "TOKEN"
        );

        application = new Application(env);
        application.startDriver();
        application.startServer();
    }

    public static Stream<TestCase> tests() {
        var list = new ArrayList<TestCase>();
        list.add(new TestCase("GET", "/api/v1/devices"));
        list.add(new TestCase("GET", "/api/v1/devices/21"));
        list.add(new TestCase("GET", "/api/v1/devices/21/status"));
        list.add(new TestCase("POST", "/api/v1/devices/21/on"));
        list.add(new TestCase("POST", "/api/v1/devices/21/off"));
        list.add(new TestCase("POST", "/api/v1/devices/21/toggle"));
        return list.stream();
    }

    @ParameterizedTest
    @MethodSource("tests")
    public void testValidToken(TestCase t) throws Exception {
        deviceOn(21);

        var request = HttpRequest.newBuilder()
            .timeout(HTTP_READ_TIMEOUT)
            .uri(appUri(t.path()))
            .header("Authorization", "Bearer TOKEN");

        if (StringUtil.equals("GET", "method")) {
            request.GET();
        } else {
            request.method(t.method(), HttpRequest.BodyPublishers.ofString(""));
        }

        var response = http.send(request.build(), HttpResponse.BodyHandlers.ofString());

        assertEquals(200, response.statusCode());
        assertEquals("application/json", response.headers().firstValue("Content-Type").orElseThrow());
    }

    @ParameterizedTest
    @MethodSource("tests")
    public void testInvalidToken(TestCase t) throws Exception {
        var request = HttpRequest.newBuilder()
            .timeout(HTTP_READ_TIMEOUT)
            .uri(appUri(t.path()))
            .header("Authorization", "Bearer INVALID");

        if (StringUtil.equals("GET", "method")) {
            request.GET();
        } else {
            request.method(t.method(), HttpRequest.BodyPublishers.ofString(""));
        }

        var response = http.send(request.build(), HttpResponse.BodyHandlers.ofString());

        assertEquals(403, response.statusCode());
        assertEquals("text/plain", response.headers().firstValue("Content-Type").orElseThrow());
        assertEquals("ERROR 403: Forbidden", response.body());
    }

    @ParameterizedTest
    @MethodSource("tests")
    public void testInvalidAuthorizationHeader(TestCase t) throws Exception {
        var request = HttpRequest.newBuilder()
            .timeout(HTTP_READ_TIMEOUT)
            .uri(appUri(t.path()))
            .header("Authorization", "INVALID");

        if (StringUtil.equals("GET", "method")) {
            request.GET();
        } else {
            request.method(t.method(), HttpRequest.BodyPublishers.ofString(""));
        }

        var response = http.send(request.build(), HttpResponse.BodyHandlers.ofString());

        assertEquals(401, response.statusCode());
        assertEquals("text/plain", response.headers().firstValue("Content-Type").orElseThrow());
        assertEquals("ERROR 401: Unauthorized", response.body());
    }

    @ParameterizedTest
    @MethodSource("tests")
    public void testMissingAuthorizationHeader(TestCase t) throws Exception {
        var response = http.send(appRequest(t.path(), t.method()), HttpResponse.BodyHandlers.ofString());

        assertEquals(401, response.statusCode());
        assertEquals("text/plain", response.headers().firstValue("Content-Type").orElseThrow());
        assertEquals("ERROR 401: Unauthorized", response.body());
    }

    public record TestCase(String method, String path) {
    }
}
