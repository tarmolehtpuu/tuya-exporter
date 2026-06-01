package ee.moo.tuya.exporter.device;

import ee.moo.tuya.exporter.device.driver.Driver;
import ee.moo.tuya.exporter.device.driver.TinytuyaDriver;
import ee.moo.tiny.common.log.Logger;
import ee.moo.tiny.common.util.StringUtil;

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

    public boolean canMonitor() {
        return !StringUtil.isEmpty(this.ip);
    }

    @SuppressWarnings("SwitchStatementWithTooFewBranches")
    public static void setDriver(String driver) {
        log.info("Using '%s' as device driver", driver);
        switch (driver) {
            case "tinytuya":
                Device.driver = new TinytuyaDriver();
                break;
            default:
                throw new DeviceException("Unsupported driver: %s", driver);
        }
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
            devices.add(builders.get(id).build());
        }
        devices.sort(Comparator.comparing(Device::id));

        for (var device : devices) {
            log.info(device.toString());
        }

        return Collections.unmodifiableList(devices);
    }
}
