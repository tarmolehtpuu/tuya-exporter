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

import ee.moo.tiny.common.log.Logger;
import ee.moo.tiny.common.util.StringUtil;
import ee.moo.tuya.exporter.device.driver.Driver;
import ee.moo.tuya.exporter.device.driver.TestDriver;
import ee.moo.tuya.exporter.device.driver.TinytuyaDriver;

import java.util.*;
import java.util.regex.Pattern;

public record Device(
    Integer id,
    String tuyaId,
    String name,
    DeviceType type,
    String version,
    String ip,
    String mac,
    String uuid,
    String key,
    String note,
    String location,
    List<String> tags
) {

    private static final Logger log = new Logger(Device.class);

    private static Driver driver;

    public static Driver getDriver() {
        return Device.driver;
    }

    public static void setDriver(String driver) {
        log.info("Using '%s' as device driver", driver);
        switch (driver) {
            case "tinytuya":
                Device.driver = new TinytuyaDriver();
                break;
            case "test":
                Device.driver = new TestDriver();
                break;
            default:
                throw new DeviceException("Unsupported driver: %s", driver);
        }
    }

    public static void resetDriver() {
        log.info("Resetting device driver to null");
        Device.driver = null;
    }

    public static List<Device> load(Properties properties) {
        var builders = new HashMap<Integer, DeviceBuilder>();

        for (var entry : properties.entrySet()) {
            var pattern = Pattern.compile("^device(\\d+)\\.([a-z]+)$");
            var matcher = pattern.matcher(String.valueOf(entry.getKey()));

            if (matcher.matches()) {
                var id = Integer.parseInt(matcher.group(1));
                var key = matcher.group(2);
                var val = String.valueOf(entry.getValue());

                builders.computeIfAbsent(id, DeviceBuilder::new).set(key, val);
            }
        }

        var devices = new ArrayList<Device>();
        for (var id : builders.keySet()) {
            devices.add(builders.get(id).build().validate());
        }
        devices.sort(Comparator.comparing(Device::id));

        for (var device : devices) {
            log.info(device.toString());
        }

        return Collections.unmodifiableList(devices);
    }

    public boolean getStatus() {
        return driver.getStatus(this);
    }

    public void turnOn() {
        driver.turnOn(this);
    }

    public void turnOff() {
        driver.turnOff(this);
    }

    public void toggle() {
        if (!getStatus()) {
            driver.turnOn(this);
        } else {
            driver.turnOff(this);
        }
    }

    public DeviceStats getStats() {
        return driver.getStats(this);
    }

    @Override
    public List<String> tags() {
        if (this.tags == null) {
            return List.of();
        }
        return this.tags;
    }

    public Device validate() {
        if (id == null || id <= 0) {
            throw new DeviceException("Missing device ID");
        }
        if (StringUtil.isEmpty(tuyaId)) {
            throw new DeviceException("Missing tuya ID (device=%d)", id);
        }
        if (StringUtil.isEmpty(name)) {
            throw new DeviceException("Missing name (device=%d)", id);
        }
        if (type == null) {
            throw new DeviceException("Missing type (device=%d)", id);
        }
        if (StringUtil.isEmpty(key)) {
            throw new DeviceException("Missing key (device=%d)", id);
        }
        if (StringUtil.isEmpty(version)) {
            throw new DeviceException("Missing version (device=%d)", id);
        }
        if (tags != null && tags.size() > 5) {
            throw new DeviceException("Too many tags (device=%d): %s", id, String.join(",", tags));
        }

        return this;
    }

    public boolean canMonitor() {
        return !StringUtil.isEmpty(this.ip);
    }
}
