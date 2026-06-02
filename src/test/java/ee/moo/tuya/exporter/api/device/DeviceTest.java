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
package ee.moo.tuya.exporter.api.device;

import ee.moo.tiny.common.util.StringUtil;
import ee.moo.tiny.json.Json;
import ee.moo.tuya.exporter.IntegrationTest;
import ee.moo.tuya.exporter.device.DeviceStats;
import ee.moo.tuya.exporter.device.DeviceType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class DeviceTest extends IntegrationTest {

    @Test
    public void testIndex() throws Exception {
        var request = HttpRequest.newBuilder()
            .timeout(Duration.ofMillis(2000))
            .uri(appUri("/api/v1/devices"))
            .GET()
            .build();

        var response = http.send(request, HttpResponse.BodyHandlers.ofString());

        assertEquals(200, response.statusCode());
        assertEquals("application/json", response.headers().firstValue("Content-Type").orElseThrow());

        var json = Json.read(response.body()).asList();

        assertNotNull(json);
        assertEquals(4, json.size());

        var d1 = json.get(0).asObject();
        var d2 = json.get(1).asObject();
        var d3 = json.get(2).asObject();
        var d4 = json.get(3).asObject();

        // d1
        assertEquals(21, d1.getInt("id"));
        assertEquals("5g4ubndkssyosbrkqwxi3z", d1.getString("tuya_id"));
        assertEquals("breaker21", d1.getString("name"));
        assertEquals(DeviceType.CIRCUIT_BREAKER, DeviceType.parse(d1.getString("type")));
        assertEquals("3.4", d1.getString("version"));
        assertEquals("10.10.10.21", d1.getString("ip"));
        assertEquals("a0:52:13:70:83:15", d1.getString("mac"));
        assertEquals("bz5ggxxcfraescm8", d1.getString("uuid"));
        assertEquals("Cold Water Pump", d1.getString("note"));
        assertEquals("pool", d1.getString("location"));
        assertEquals(List.of("pump"), d1.getList("tags", String.class));

        // d2
        assertEquals(22, d2.getInt("id"));
        assertEquals("meuu4xwlsfmvsh4cfxnz32", d2.getString("tuya_id"));
        assertEquals("breaker22", d2.getString("name"));
        assertEquals(DeviceType.CIRCUIT_BREAKER, DeviceType.parse(d2.getString("type")));
        assertEquals("3.5", d2.getString("version"));
        assertEquals("10.10.10.22", d2.getString("ip"));
        assertEquals("f0:e3:5e:0f:54:73", d2.getString("mac"));
        assertEquals("d7rehmqnltsn9viu", d2.getString("uuid"));
        assertEquals("Hot Water Pump", d2.getString("note"));
        assertEquals("pool", d2.getString("location"));
        assertEquals(List.of("pump"), d2.getList("tags", String.class));

        // d3
        assertEquals(101, d3.getInt("id"));
        assertEquals("o4uuulapnychprkd4apcnm", d3.getString("tuya_id"));
        assertEquals("plug101", d3.getString("name"));
        assertEquals(DeviceType.SOCKET, DeviceType.parse(d3.getString("type")));
        assertEquals("3.5", d3.getString("version"));
        assertEquals("10.10.10.101", d3.getString("ip"));
        assertEquals("78:c2:f8:78:04:fb", d3.getString("mac"));
        assertEquals("ihbketpyb8tgcunr", d3.getString("uuid"));
        assertFalse(d3.contains("note"));
        assertFalse(d3.contains("location"));
        assertEquals(List.of(), d3.getList("tags", String.class));

        // d4
        assertEquals(102, d4.getInt("id"));
        assertEquals("cxk0ljyt2bmotyu3pqhyxs", d4.getString("tuya_id"));
        assertEquals("plug102", d4.getString("name"));
        assertEquals(DeviceType.SOCKET, DeviceType.parse(d4.getString("type")));
        assertEquals("3.5", d4.getString("version"));
        assertEquals("10.10.10.102", d4.getString("ip"));
        assertEquals("6b:00:c5:a2:22:e1", d4.getString("mac"));
        assertEquals("rekxknf80awounmj", d4.getString("uuid"));
        assertFalse(d4.contains("note"));
        assertEquals("solar", d4.getString("location"));
        assertEquals(List.of("miner"), d4.getList("tags", String.class));
    }

    @Test
    public void testShow() throws Exception {
        var req1 = appRequest("/api/v1/devices/21");
        var req2 = appRequest("/api/v1/devices/404");

        var res1 = http.send(req1, HttpResponse.BodyHandlers.ofString());
        var res2 = http.send(req2, HttpResponse.BodyHandlers.ofString());

        assertEquals(200, res1.statusCode());
        assertEquals(404, res2.statusCode());

        assertEquals("application/json", res1.headers().firstValue("Content-Type").orElseThrow());

        assertEquals("text/plain", res2.headers().firstValue("Content-Type").orElseThrow());
        assertEquals("ERROR 404: Not Found", res2.body());

        var json = Json.readObject(res1.body());

        assertEquals(21, json.getInt("id"));
        assertEquals("5g4ubndkssyosbrkqwxi3z", json.getString("tuya_id"));
        assertEquals("breaker21", json.getString("name"));
        assertEquals(DeviceType.CIRCUIT_BREAKER, DeviceType.parse(json.getString("type")));
        assertEquals("10.10.10.21", json.getString("ip"));
        assertEquals("a0:52:13:70:83:15", json.getString("mac"));
        assertEquals("bz5ggxxcfraescm8", json.getString("uuid"));
        assertEquals("Cold Water Pump", json.getString("note"));
        assertEquals("pool", json.getString("location"));
        assertEquals(List.of("pump"), json.getList("tags", String.class));
    }

    @Test
    public void testStatus() throws Exception {
        deviceOn(21);
        deviceOff(22);

        var req1 = appRequest("/api/v1/devices/21/status");
        var req2 = appRequest("/api/v1/devices/22/status");
        var req3 = appRequest("/api/v1/devices/404/status");

        var res1 = http.send(req1, HttpResponse.BodyHandlers.ofString());
        var res2 = http.send(req2, HttpResponse.BodyHandlers.ofString());
        var res3 = http.send(req3, HttpResponse.BodyHandlers.ofString());

        assertEquals(200, res1.statusCode());
        assertEquals(200, res2.statusCode());
        assertEquals(404, res3.statusCode());

        assertEquals("application/json", res1.headers().firstValue("Content-Type").orElseThrow());
        assertEquals("application/json", res2.headers().firstValue("Content-Type").orElseThrow());

        assertEquals("text/plain", res3.headers().firstValue("Content-Type").orElseThrow());
        assertEquals("ERROR 404: Not Found", res3.body());

        var json1 = Json.readObject(res1.body());
        var json2 = Json.readObject(res2.body());

        assertEquals(21, json1.getInt("id"));
        assertTrue(json1.getBoolean("on"));

        assertEquals(22, json2.getInt("id"));
        assertFalse(json2.getBoolean("on"));
    }

    @Test
    public void testStats() throws Exception {
        var now = System.currentTimeMillis();

        deviceStats(21, new DeviceStats(
            21,
            now,
            true,
            1.0,
            1404.0,
            6.0,
            235.0,
            42.5,
            true,
            false
        ));

        var req1 = appRequest("/api/v1/devices/21/stats");
        var req2 = appRequest("/api/v1/devices/404/stats");

        var res1 = http.send(req1, HttpResponse.BodyHandlers.ofString());
        var res2 = http.send(req2, HttpResponse.BodyHandlers.ofString());

        assertEquals(200, res1.statusCode());
        assertEquals(404, res2.statusCode());

        assertEquals("application/json", res1.headers().firstValue("Content-Type").orElseThrow());

        assertEquals("text/plain", res2.headers().firstValue("Content-Type").orElseThrow());
        assertEquals("ERROR 404: Not Found", res2.body());

        var json = Json.readObject(res1.body());

        assertEquals(21, json.getInt("id"));
        assertEquals("5g4ubndkssyosbrkqwxi3z", json.getString("tuya_id"));
        assertEquals("breaker21", json.getString("name"));
        assertEquals(DeviceType.CIRCUIT_BREAKER, DeviceType.parse(json.getString("type")));
        assertEquals("3.4", json.getString("version"));
        assertEquals("10.10.10.21", json.getString("ip"));
        assertEquals("a0:52:13:70:83:15", json.getString("mac"));
        assertEquals("bz5ggxxcfraescm8", json.getString("uuid"));
        assertEquals("Cold Water Pump", json.getString("note"));
        assertEquals("pool", json.getString("location"));
        assertEquals(List.of("pump"), json.getList("tags", String.class));

        var stats = json.get("stats").asObject();

        assertEquals(1404.0, stats.getDouble("power"));
        assertEquals(6.0, stats.getDouble("current"));
        assertEquals(235.0, stats.getDouble("voltage"));
        assertEquals(42.5, stats.getDouble("temperature"));
        assertTrue(stats.getBoolean("online"));
        assertTrue(stats.getBoolean("on"));
        assertFalse(stats.getBoolean("fault"));
    }

    @Test
    public void testOn() throws Exception {
        deviceOff(21);

        var req1 = appRequest("/api/v1/devices/21/on", "POST");
        var req2 = appRequest("/api/v1/devices/404/on", "POST");

        var res1 = http.send(req1, HttpResponse.BodyHandlers.ofString());
        var res2 = http.send(req2, HttpResponse.BodyHandlers.ofString());

        assertEquals(200, res1.statusCode());
        assertEquals(404, res2.statusCode());

        assertEquals("application/json", res1.headers().firstValue("Content-Type").orElseThrow());
        assertEquals("text/plain", res2.headers().firstValue("Content-Type").orElseThrow());

        assertEquals("ERROR 404: Not Found", res2.body());

        var json = Json.readObject(res1.body());

        assertEquals(21, json.getInt("id"));
        assertTrue(json.getBoolean("on"));
    }

    @Test
    public void testOff() throws Exception {
        deviceOn(21);

        var req1 = appRequest("/api/v1/devices/21/off", "POST");
        var req2 = appRequest("/api/v1/devices/404/off", "POST");

        var res1 = http.send(req1, HttpResponse.BodyHandlers.ofString());
        var res2 = http.send(req2, HttpResponse.BodyHandlers.ofString());

        assertEquals(200, res1.statusCode());
        assertEquals(404, res2.statusCode());

        assertEquals("application/json", res1.headers().firstValue("Content-Type").orElseThrow());
        assertEquals("text/plain", res2.headers().firstValue("Content-Type").orElseThrow());

        assertEquals("ERROR 404: Not Found", res2.body());

        var json = Json.readObject(res1.body());

        assertEquals(21, json.getInt("id"));
        assertFalse(json.getBoolean("on"));
    }

    @Test
    public void testToggle() throws Exception {
        deviceOn(21);
        deviceOff(22);

        var req1 = appRequest("/api/v1/devices/21/toggle", "POST");
        var req2 = appRequest("/api/v1/devices/22/toggle", "POST");
        var req3 = appRequest("/api/v1/devices/404/toggle", "POST");

        var res1 = http.send(req1, HttpResponse.BodyHandlers.ofString());
        var res2 = http.send(req2, HttpResponse.BodyHandlers.ofString());
        var res3 = http.send(req3, HttpResponse.BodyHandlers.ofString());

        assertEquals(200, res1.statusCode());
        assertEquals(200, res2.statusCode());
        assertEquals(404, res3.statusCode());

        assertEquals("application/json", res1.headers().firstValue("Content-Type").orElseThrow());
        assertEquals("application/json", res2.headers().firstValue("Content-Type").orElseThrow());
        assertEquals("text/plain", res3.headers().firstValue("Content-Type").orElseThrow());

        assertEquals("ERROR 404: Not Found", res3.body());

        var json1 = Json.readObject(res1.body());
        var json2 = Json.readObject(res2.body());

        assertEquals(21, json1.getInt("id"));
        assertFalse(json1.getBoolean("on"));

        assertEquals(22, json2.getInt("id"));
        assertTrue(json2.getBoolean("on"));
    }

    @ParameterizedTest
    @CsvSource({
        "POST,   /api/v1/devices",
        "POST,   /api/v1/devices/21",
        "POST,   /api/v1/devices/21/status",
        "POST,   /api/v1/devices/21/stats",
        "DELETE, /api/v1/devices",
        "DELETE, /api/v1/devices/21",
        "DELETE, /api/v1/devices/21/status",
        "DELETE, /api/v1/devices/21/stats",
        "PUT,    /api/v1/devices",
        "PUT,    /api/v1/devices/21",
        "PUT,    /api/v1/devices/21/status",
        "PUT,    /api/v1/devices/21/stats",
        "PATCH,  /api/v1/devices",
        "PATCH,  /api/v1/devices/21",
        "PATCH,  /api/v1/devices/21/status",
        "PATCH,  /api/v1/devices/21/stats"
    })
    public void testInvalidMethod_READ(String method, String path) throws Exception {
        var request = appRequest(StringUtil.trim(path), method);
        var response = http.send(request, HttpResponse.BodyHandlers.ofString());

        assertEquals(404, response.statusCode());
        assertEquals("text/plain", response.headers().firstValue("Content-Type").orElseThrow());
        assertEquals("ERROR 404: Not Found", response.body());
    }

    @ParameterizedTest
    @CsvSource({
        "GET,    /api/v1/devices/21/on",
        "GET,    /api/v1/devices/21/off",
        "GET,    /api/v1/devices/21/toggle",
        "GET,    /api/v1/devices/21/ping",
        "DELETE, /api/v1/devices/21/on",
        "DELETE, /api/v1/devices/21/off",
        "DELETE, /api/v1/devices/21/toggle",
        "PUT,    /api/v1/devices/21/on",
        "PUT,    /api/v1/devices/21/off",
        "PUT,    /api/v1/devices/21/toggle",
        "PATCH,  /api/v1/devices/21/on",
        "PATCH,  /api/v1/devices/21/off",
        "PATCH,  /api/v1/devices/21/toggle",
    })
    public void testInvalidMethod_WRITE(String method, String path) throws Exception {
        var request = appRequest(StringUtil.trim(path), method);
        var response = http.send(request, HttpResponse.BodyHandlers.ofString());

        assertEquals(404, response.statusCode());
        assertEquals("text/plain", response.headers().firstValue("Content-Type").orElseThrow());
        assertEquals("ERROR 404: Not Found", response.body());
    }
}
