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

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class DeviceBuilderTest {

    @Test
    public void testTuyaId() {
        var d1 = new DeviceBuilder(1).tuyaId("123").build();
        var d2 = new DeviceBuilder(1).tuyaId("123 ").build();
        var d3 = new DeviceBuilder(1).tuyaId(" ").build();
        var d4 = new DeviceBuilder(1).tuyaId("").build();
        var d5 = new DeviceBuilder(1).tuyaId(null).build();

        assertEquals("123", d1.tuyaId());
        assertEquals("123", d2.tuyaId());
        assertNull(d3.tuyaId());
        assertNull(d4.tuyaId());
        assertNull(d5.tuyaId());
    }

    @Test
    public void testName() {
        var d1 = new DeviceBuilder(1).name("breaker1").build();
        var d2 = new DeviceBuilder(1).name("breaker1 ").build();
        var d3 = new DeviceBuilder(1).name(" ").build();
        var d4 = new DeviceBuilder(1).name("").build();
        var d5 = new DeviceBuilder(1).name(null).build();

        assertEquals("breaker1", d1.name());
        assertEquals("breaker1", d2.name());
        assertNull(d3.name());
        assertNull(d4.name());
        assertNull(d5.name());
    }

    @Test
    public void testType() {
        var d1 = new DeviceBuilder(1).type("SOCKET").build();
        var d2 = new DeviceBuilder(1).type("SOCKET ").build();
        var d3 = new DeviceBuilder(1).type(" ").build();
        var d4 = new DeviceBuilder(1).type("").build();
        var d5 = new DeviceBuilder(1).type(null).build();

        assertEquals(DeviceType.SOCKET, d1.type());
        assertEquals(DeviceType.SOCKET, d2.type());
        assertNull(d3.type());
        assertNull(d4.type());
        assertNull(d5.type());
    }

    @Test
    public void testVersion() {
        var d1 = new DeviceBuilder(1).version("3.4").build();
        var d2 = new DeviceBuilder(1).version("3.4 ").build();
        var d3 = new DeviceBuilder(1).version(" ").build();
        var d4 = new DeviceBuilder(1).version("").build();
        var d5 = new DeviceBuilder(1).version(null).build();

        assertEquals("3.4", d1.version());
        assertEquals("3.4", d2.version());
        assertNull(d3.type());
        assertNull(d4.type());
        assertNull(d5.type());
    }

    @Test
    public void testIp() {
        var d1 = new DeviceBuilder(1).ip("10.10.10.1").build();
        var d2 = new DeviceBuilder(1).ip("10.10.10.1 ").build();
        var d3 = new DeviceBuilder(1).ip(" ").build();
        var d4 = new DeviceBuilder(1).ip("").build();
        var d5 = new DeviceBuilder(1).ip(null).build();

        assertEquals("10.10.10.1", d1.ip());
        assertEquals("10.10.10.1", d2.ip());
        assertNull(d3.ip());
        assertNull(d4.ip());
        assertNull(d5.ip());
    }

    @Test
    public void testMac() {
        var d1 = new DeviceBuilder(1).mac("f9:24:04:50:0d:48").build();
        var d2 = new DeviceBuilder(1).mac("f9:24:04:50:0d:48 ").build();
        var d3 = new DeviceBuilder(1).mac(" ").build();
        var d4 = new DeviceBuilder(1).mac("").build();
        var d5 = new DeviceBuilder(1).mac(null).build();

        assertEquals("f9:24:04:50:0d:48", d1.mac());
        assertEquals("f9:24:04:50:0d:48", d2.mac());
        assertNull(d3.mac());
        assertNull(d4.mac());
        assertNull(d5.mac());
    }

    @Test
    public void testUuid() {
        var d1 = new DeviceBuilder(1).uuid("9omfijunxh2zuzuy").build();
        var d2 = new DeviceBuilder(1).uuid("9omfijunxh2zuzuy ").build();
        var d3 = new DeviceBuilder(1).uuid(" ").build();
        var d4 = new DeviceBuilder(1).uuid("").build();
        var d5 = new DeviceBuilder(1).uuid(null).build();

        assertEquals("9omfijunxh2zuzuy", d1.uuid());
        assertEquals("9omfijunxh2zuzuy", d2.uuid());
        assertNull(d3.uuid());
        assertNull(d4.uuid());
        assertNull(d5.uuid());
    }


    @Test
    public void testKey() {
        var d1 = new DeviceBuilder(1).key("9omfijunxh2zuzuy").build();
        var d2 = new DeviceBuilder(1).key("9omfijunxh2zuzuy ").build();
        var d3 = new DeviceBuilder(1).key(" ").build();
        var d4 = new DeviceBuilder(1).key("").build();
        var d5 = new DeviceBuilder(1).key(null).build();

        assertEquals("9omfijunxh2zuzuy", d1.key());
        assertEquals("9omfijunxh2zuzuy", d2.key());
        assertNull(d3.key());
        assertNull(d4.key());
        assertNull(d5.key());
    }

    @Test
    public void testNote() {
        var d1 = new DeviceBuilder(1).note("Boiler").build();
        var d2 = new DeviceBuilder(1).note("Boiler ").build();
        var d3 = new DeviceBuilder(1).note(" ").build();
        var d4 = new DeviceBuilder(1).note("").build();
        var d5 = new DeviceBuilder(1).note(null).build();

        assertEquals("Boiler", d1.note());
        assertEquals("Boiler", d2.note());
        assertNull(d3.note());
        assertNull(d4.note());
        assertNull(d5.note());
    }

    @Test
    public void testLocation() {
        var d1 = new DeviceBuilder(1).location("room01").build();
        var d2 = new DeviceBuilder(1).location("room01 ").build();
        var d3 = new DeviceBuilder(1).location(" ").build();
        var d4 = new DeviceBuilder(1).location("").build();
        var d5 = new DeviceBuilder(1).location(null).build();

        assertEquals("room01", d1.location());
        assertEquals("room01", d2.location());
        assertNull(d3.location());
        assertNull(d4.location());
        assertNull(d5.location());
    }

    @Test
    public void testTags() {
        assertEquals(List.of("foo", "bar", "baz"), new DeviceBuilder(1)
            .tag("")
            .tag("foo")
            .tag("bar ")
            .tag(" baz")
            .tag(null)
            .build()
            .tags()
        );
    }


    @Test
    public void testSetInvalidProperty() {
        assertEquals(
            "Unknown device property name=foobar, value=hello",
            assertThrows(DeviceException.class, () -> new DeviceBuilder(1).set("foobar", "hello")).getMessage()
        );
    }
}
