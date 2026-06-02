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
