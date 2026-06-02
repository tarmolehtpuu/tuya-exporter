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
package ee.moo.tuya.exporter.api.metrics;

import ee.moo.tuya.exporter.IntegrationTest;
import ee.moo.tuya.exporter.device.DeviceStats;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class MetricsTest extends IntegrationTest {

    @Test
    public void testMetrics() throws Exception {
        deviceOn(21, 22, 101, 102);

        var registry = application.getRegistry();
        var time = System.currentTimeMillis();

        var s1 = new DeviceStats(
            21,
            time,
            true,
            null,
            1410.0,
            6.0,
            235.0,
            42.5,
            true,
            false
        );

        var s2 = new DeviceStats(
            22,
            time,
            true,
            null,
            936.0,
            4.0,
            234.0,
            41.5,
            true,
            false
        );

        var s3 = new DeviceStats(
            22,
            time,
            true,
            null,
            null,
            2.0,
            232.0,
            null,
            true,
            false
        );

        var s4 = new DeviceStats(
            22,
            time,
            true,
            null,
            0.0,
            0.0,
            0.0,
            null,
            false,
            true
        );

        registry.update(registry.getDevice(21), s1);
        registry.update(registry.getDevice(22), s2);
        registry.update(registry.getDevice(101), s3);
        registry.update(registry.getDevice(102), s4);

        var response = http.send(appRequest("/metrics"), HttpResponse.BodyHandlers.ofString());

        assertEquals(200, response.statusCode());
        assertEquals("text/plain; version=0.0.4; charset=utf-8", response.headers().firstValue("Content-Type").orElseThrow());

        var lines1 = resource("/metrics.txt").lines().toList();
        var lines2 = response.body().lines().toList();

        assertNotNull(lines1);
        assertNotNull(lines2);
        assertEquals(lines1.size(), lines2.size());

        for (int i = 0; i < lines1.size(); i++) {
            assertEquals(lines1.get(i), lines2.get(i));
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"POST", "PUT", "PATCH", "DELETE"})
    public void testInvalidMethod(String method) throws Exception {
        var response = http.send(appRequest("/metrics", method), HttpResponse.BodyHandlers.ofString());

        assertEquals(404, response.statusCode());
        assertEquals("text/plain", response.headers().firstValue("Content-Type").orElseThrow());
        assertEquals("ERROR 404: Not Found", response.body());
    }
}
