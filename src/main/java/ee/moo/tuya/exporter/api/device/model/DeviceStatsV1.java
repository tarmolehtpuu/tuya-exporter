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
package ee.moo.tuya.exporter.api.device.model;

import ee.moo.tiny.common.util.StringUtil;
import ee.moo.tiny.json.JsonObject;
import ee.moo.tuya.exporter.device.Device;
import ee.moo.tuya.exporter.device.DeviceStats;
import ee.moo.tuya.exporter.device.DeviceType;

import java.util.List;

public record DeviceStatsV1(
    Integer id,
    String tuyaId,
    String name,
    DeviceType type,
    String version,
    String ip,
    String mac,
    String uuid,
    String note,
    String location,
    List<String> tags,
    Boolean online,
    Double power,
    Double current,
    Double voltage,
    Double temperature,
    Boolean on,
    Boolean fault
) {

    public DeviceStatsV1(Device device, DeviceStats stats) {
        this(
            device.id(),
            device.tuyaId(),
            device.name(),
            device.type(),
            device.version(),
            device.ip(),
            device.mac(),
            device.uuid(),
            device.note(),
            device.location(),
            device.tags(),
            stats != null ? stats.online() : false,
            stats != null ? stats.power() : null,
            stats != null ? stats.current() : null,
            stats != null ? stats.voltage() : null,
            stats != null ? stats.temperature() : null,
            stats != null ? stats.on() : null,
            stats != null ? stats.fault() : null
        );
    }

    @SuppressWarnings("DuplicatedCode")
    public JsonObject toJson() {
        var stats = new JsonObject();
        stats.put("online", online());
        stats.put("power", power());
        stats.put("current", current());
        stats.put("voltage", voltage());
        if (temperature != null) {
            stats.put("temperature", temperature());
        }
        stats.put("on", on());
        stats.put("fault", fault());

        var obj = new JsonObject();

        obj.put("id", id());
        obj.put("tuya_id", tuyaId());
        obj.put("name", name());
        obj.put("type", type().toString());
        obj.put("version", version());

        if (!StringUtil.isEmpty(ip())) {
            obj.put("ip", ip());
        }
        if (!StringUtil.isEmpty(mac())) {
            obj.put("mac", mac());
        }
        if (!StringUtil.isEmpty(uuid())) {
            obj.put("uuid", uuid());
        }
        if (!StringUtil.isEmpty(note())) {
            obj.put("note", note());
        }
        if (!StringUtil.isEmpty(location())) {
            obj.put("location", location());
        }

        obj.put("tags", tags());
        obj.put("stats", stats);

        return obj;
    }
}
