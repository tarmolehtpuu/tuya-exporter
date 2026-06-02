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
        tuyaId = StringUtil.trim(tuyaId);
        if (!StringUtil.isEmpty(tuyaId)) {
            this.tuyaId = tuyaId;
        }
        return this;
    }

    public DeviceBuilder name(String name) {
        name = StringUtil.trim(name);
        if (!StringUtil.isEmpty(name)) {
            this.name = name;
        }
        return this;
    }

    public DeviceBuilder type(String type) {
        type = StringUtil.trim(type);
        if (!StringUtil.isEmpty(type)) {
            this.type = DeviceType.parse(type);
        }
        return this;
    }

    public DeviceBuilder version(String version) {
        version = StringUtil.trim(version);
        if (!StringUtil.isEmpty(version)) {
            this.version = version;
        }
        return this;
    }

    public DeviceBuilder ip(String ip) {
        ip = StringUtil.trim(ip);
        if (!StringUtil.isEmpty(ip)) {
            this.ip = ip;
        }
        return this;
    }

    public DeviceBuilder mac(String mac) {
        mac = StringUtil.trim(mac);
        if (!StringUtil.isEmpty(mac)) {
            this.mac = mac;
        }
        return this;
    }

    public DeviceBuilder uuid(String uuid) {
        uuid = StringUtil.trim(uuid);
        if (!StringUtil.isEmpty(uuid)) {
            this.uuid = uuid;
        }
        return this;
    }

    public DeviceBuilder key(String key) {
        key = StringUtil.trim(key);
        if (!StringUtil.isEmpty(key)) {
            this.key = key;
        }
        return this;
    }

    public DeviceBuilder note(String note) {
        note = StringUtil.trim(note);
        if (!StringUtil.isEmpty(note)) {
            this.note = note;
        }
        return this;
    }

    public DeviceBuilder location(String location) {
        location = StringUtil.trim(location);
        if (!StringUtil.isEmpty(location)) {
            this.location = location;
        }
        return this;
    }

    public DeviceBuilder tag(String tag) {
        if (this.tags == null) {
            this.tags = new ArrayList<>();
        }
        tag = StringUtil.trim(tag);
        if (!StringUtil.isEmpty(tag)) {
            this.tags.add(tag);
        }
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
                location(value);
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
