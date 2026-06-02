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
