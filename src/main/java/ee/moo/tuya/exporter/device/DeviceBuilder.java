package ee.moo.tuya.exporter.device;

import ee.moo.tiny.common.util.StringUtil;

import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("UnusedReturnValue")
public class DeviceBuilder {

    private final Integer id;

    private String tuyaId;
    private String name;
    private DeviceType type;
    private String version;
    private String ip;
    private String mac;
    private String uuid;
    private String key;
    private String note;
    private String location;
    private List<String> tags;

    public DeviceBuilder(Integer id) {
        this.id = id;
    }

    public Device build() {
        return new Device(
            id,
            tuyaId,
            name,
            type,
            version,
            ip,
            mac,
            uuid,
            key,
            note,
            location,
            tags
        );
    }

    public DeviceBuilder tuyaId(String tuyaId) {
        this.tuyaId = tuyaId;
        return this;
    }

    public DeviceBuilder name(String name) {
        this.name = name;
        return this;
    }

    public DeviceBuilder type(String type) {
        this.type = DeviceType.parse(type);
        return this;
    }

    public DeviceBuilder version(String version) {
        this.version = version;
        return this;
    }

    public DeviceBuilder ip(String ip) {
        this.ip = ip;
        return this;
    }

    public DeviceBuilder mac(String mac) {
        this.mac = mac;
        return this;
    }

    public DeviceBuilder uuid(String uuid) {
        this.uuid = uuid;
        return this;
    }

    public DeviceBuilder key(String key) {
        this.key = key;
        return this;
    }

    public DeviceBuilder note(String note) {
        this.note = note;
        return this;
    }

    public DeviceBuilder location(String location) {
        this.location = location;
        return this;
    }

    public DeviceBuilder tag(String tag) {
        if (this.tags == null) {
            this.tags = new ArrayList<>();
        }
        this.tags.add(tag);
        return this;
    }

    public DeviceBuilder set(String property, String value) {
        switch (property) {
            case "id":
            case "tuyaId":
                tuyaId(value);
                break;
            case "name":
                name(value);
                break;
            case "type":
                type(value);
                break;
            case "version":
                version(value);
                break;
            case "ip":
                ip(value);
                break;
            case "mac":
                mac(value);
                break;
            case "uuid":
                uuid(value);
                break;
            case "key":
                key(value);
                break;
            case "note":
                note(value);
                break;
            case "location":
                if (!StringUtil.isEmpty(value)) {
                    location(value);
                }
                break;
            case "tags":
                for (var tag : StringUtil.split(value, ",")) {
                    tag(tag);
                }
                break;
            default:
                throw new DeviceException("Unknown device property name=%s, value=%s", property, value);
        }

        return this;
    }
}
