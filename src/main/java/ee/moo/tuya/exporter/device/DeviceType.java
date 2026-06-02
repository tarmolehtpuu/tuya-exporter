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

public enum DeviceType {
    CIRCUIT_BREAKER,
    SOCKET,
    WATER_LEAK_DETECTOR,
    SMOKE_DETECTOR;

    public static DeviceType parse(String type) {
        return switch (type) {
            case "cz", "SOCKET" -> SOCKET;
            case "dlq", "CIRCUIT_BREAKER" -> CIRCUIT_BREAKER;
            case "sj", "WATER_LEAK_DETECTOR" -> WATER_LEAK_DETECTOR;
            case "ywbj", "SMOKE_DETECTOR" -> SMOKE_DETECTOR;
            default -> throw new DeviceException("Unknown device type: %s", type);
        };
    }
}
