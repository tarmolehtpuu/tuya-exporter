package ee.moo.tuya.exporter.device.driver;

import ee.moo.tuya.exporter.device.Device;
import ee.moo.tuya.exporter.device.DeviceStats;

import java.util.HashMap;
import java.util.Map;

public class TestDriver implements Driver {

    private final Map<Integer, Boolean> status = new HashMap<>();
    private final Map<Integer, DeviceStats> stats = new HashMap<>();

    public void addStatus(Integer id, boolean status) {
        this.status.put(id, status);
    }

    public void addStats(Integer id, DeviceStats stats) {
        this.stats.put(id, stats);
    }

    @Override
    public boolean getStatus(Device device) {
        return status.get(device.id());
    }

    @Override
    public void turnOn(Device device) {
        status.put(device.id(), true);
    }

    @Override
    public void turnOff(Device device) {
        status.put(device.id(), false);
    }

    @Override
    public DeviceStats getStats(Device device) {
        return stats.get(device.id());
    }
}
