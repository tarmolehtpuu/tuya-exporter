package ee.moo.tuya.exporter.api.device.model;

import ee.moo.tiny.json.JsonObject;

public record DeviceStatusV1(Integer id, boolean on) {

    public JsonObject toJson() {
        var obj = new JsonObject();
        obj.put("id", id());
        obj.put("on", on());
        return obj;
    }
}