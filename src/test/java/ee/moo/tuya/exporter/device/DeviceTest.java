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
package ee.moo.tuya.exporter.device;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class DeviceTest {

    @Test
    public void testValidate() {
        var d1 = new DeviceBuilder(null)
            .build();
        var d2 = new DeviceBuilder(0)
            .build();
        var d3 = new DeviceBuilder(1)
            .build();
        var d4 = new DeviceBuilder(1)
            .tuyaId("12345678")
            .build();
        var d5 = new DeviceBuilder(1)
            .tuyaId("12345678")
            .name("device1")
            .build();
        var d6 = new DeviceBuilder(1)
            .tuyaId("12345678")
            .name("device1")
            .type("SOCKET")
            .build();
        var d7 = new DeviceBuilder(1)
            .tuyaId("12345678")
            .name("device1")
            .type("SOCKET")
            .key("1234567812345678")
            .build();
        var d8 = new DeviceBuilder(1)
            .tuyaId("12345678")
            .name("device1")
            .type("SOCKET")
            .key("1234567812345678")
            .version("3.4")
            .tag("foo1")
            .tag("foo2")
            .tag("bar1")
            .tag("bar2")
            .tag("baz1")
            .tag("baz2")
            .build();
        var d9 = new DeviceBuilder(1)
            .tuyaId("12345678")
            .name("device1")
            .type("SOCKET")
            .key("1234567812345678")
            .version("3.4")
            .tag("foo")
            .tag("bar")
            .build();

        var e1 = assertThrows(DeviceException.class, d1::validate);
        var e2 = assertThrows(DeviceException.class, d2::validate);
        var e3 = assertThrows(DeviceException.class, d3::validate);
        var e4 = assertThrows(DeviceException.class, d4::validate);
        var e5 = assertThrows(DeviceException.class, d5::validate);
        var e6 = assertThrows(DeviceException.class, d6::validate);
        var e7 = assertThrows(DeviceException.class, d7::validate);
        var e8 = assertThrows(DeviceException.class, d8::validate);
        assertDoesNotThrow(d9::validate);

        assertEquals("Missing device ID", e1.getMessage());
        assertEquals("Missing device ID", e2.getMessage());
        assertEquals("Missing tuya ID (device=1)", e3.getMessage());
        assertEquals("Missing name (device=1)", e4.getMessage());
        assertEquals("Missing type (device=1)", e5.getMessage());
        assertEquals("Missing key (device=1)", e6.getMessage());
        assertEquals("Missing version (device=1)", e7.getMessage());
        assertEquals("Too many tags (device=1): foo1,foo2,bar1,bar2,baz1,baz2", e8.getMessage());
    }

    @Test
    public void testCanMonitor() {
        var d1 = new DeviceBuilder(1)
            .tuyaId("12345678")
            .name("device1")
            .type("SOCKET")
            .key("1234567812345678")
            .version("3.4")
            .tag("foo")
            .tag("bar")
            .build();

        var d2 = new DeviceBuilder(1)
            .tuyaId("12345678")
            .name("device1")
            .type("SOCKET")
            .key("1234567812345678")
            .version("3.4")
            .ip("10.10.10.1")
            .tag("foo")
            .tag("bar")
            .build();

        assertFalse(d1.canMonitor());
        assertTrue(d2.canMonitor());
    }

    @Test
    public void testUnsupportedDriver() {
        var  e = assertThrows(DeviceException.class, () -> {
            Device.setDriver("foobar");
        });
        assertEquals("Unsupported driver: foobar", e.getMessage());
    }
}
