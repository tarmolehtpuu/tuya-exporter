package ee.moo.tuya.exporter.api.health;

import ee.moo.tuya.exporter.IntegrationTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class HealthzTest extends IntegrationTest {

    @Test
    public void testHealthz() throws Exception {
        var response = http.send(appRequest("/healthz"), HttpResponse.BodyHandlers.ofString());

        assertEquals(200, response.statusCode());
        assertEquals("text/plain", response.headers().firstValue("Content-Type").orElseThrow());
        assertEquals("Healthy!", response.body());
    }

    @ParameterizedTest
    @ValueSource(strings = {"POST", "PUT", "PATCH", "DELETE"})
    public void testInvalidMethod(String method) throws Exception {
        var response = http.send(appRequest("/healthz", method), HttpResponse.BodyHandlers.ofString());

        assertEquals(404, response.statusCode());
        assertEquals("text/plain", response.headers().firstValue("Content-Type").orElseThrow());
        assertEquals("ERROR 404: Not Found", response.body());
    }
}
