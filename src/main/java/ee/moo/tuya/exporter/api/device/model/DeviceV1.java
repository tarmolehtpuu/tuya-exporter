package ee.moo.tuya.exporter.api.device.model;

import ee.moo.tiny.common.util.StringUtil;
import ee.moo.tuya.exporter.device.Device;
import ee.moo.tuya.exporter.device.DeviceType;
import ee.moo.tiny.json.JsonObject;

import java.util.List;


public record DeviceV1(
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
    List<String> tags
) {

    public DeviceV1(Device device) {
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
            device.tags()
        );
    }

    @SuppressWarnings("DuplicatedCode")
    public JsonObject toJson() {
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

        return obj;
    }
}
