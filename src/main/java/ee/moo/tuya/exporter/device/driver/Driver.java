package ee.moo.tuya.exporter.device.driver;

import ee.moo.tuya.exporter.device.Device;
import ee.moo.tuya.exporter.device.DeviceStats;

public interface Driver {

    boolean getStatus(Device device);

    void turnOn(Device device);

    void turnOff(Device device);

    DeviceStats getStats(Device device);
}
