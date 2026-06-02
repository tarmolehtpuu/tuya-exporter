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

import java.util.Objects;

public record DeviceStats(
    Integer deviceId,
    Long timestamp,
    Boolean online,
    Double energy,
    Double power,
    Double current,
    Double voltage,
    Double temperature,
    Boolean on,
    Boolean fault
) {

    public DeviceStats(Integer deviceId, Long timestamp, Double energy) {
        this(
            deviceId,
            timestamp,
            false,
            energy,
            null,
            null,
            null,
            null,
            null,
            null
        );
    }

    public static long sampleInterval(DeviceStats prev, DeviceStats next) {
        if (prev == null || prev.timestamp() == null || prev.timestamp() <= 0L) {
            return 0L;
        }
        if (next == null || next.timestamp() == null || next.timestamp() <= 0L) {
            return 0L;
        }

        return (next.timestamp() - prev.timestamp()) / 1000;
    }

    public static Double energySample(DeviceStats prev, DeviceStats next) {
        var interval = sampleInterval(prev, next);
        if (interval <= 0 || interval > 300) {
            return 0.0;
        }

        return (next.power() * (interval / 3600.0)) / 1000.0;
    }

    public static Double energyTotal(DeviceStats prev, DeviceStats next) {
        var interval = sampleInterval(prev, next);
        if (interval <= 0 || interval > 300) {
            if (prev == null) {
                return 0.0;
            }
            return prev.energy();
        }

        return prev.energy() + energySample(prev, next);
    }

    public static DeviceStats next(Integer id, Long ts, DeviceStats prev, DeviceStats next) {
        if (next == null) {
            return new DeviceStats(id, ts, prev != null ? prev.energy() : 0.0);
        }

        return new DeviceStats(
            id,
            ts,
            next.online(),
            energyTotal(prev, next),
            next.power(),
            next.current(),
            next.voltage(),
            next.temperature(),
            next.on(),
            next.fault()
        );
    }

    public boolean isOnline() {
        if (this.timestamp == null || this.timestamp <= 0L) {
            return false;
        }
        return Objects.equals(Boolean.TRUE, this.online);
    }

    @Override
    public Double power() {
        if (this.power == null && this.current != null && this.voltage != null) {
            return current * voltage;
        }
        if (this.power == null) {
            return 0.0;
        }
        return this.power;
    }

    @Override
    public Double energy() {
        if (this.energy == null) {
            return 0.0;
        }
        return this.energy;
    }
}
