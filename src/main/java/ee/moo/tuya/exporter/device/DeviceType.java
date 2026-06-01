package ee.moo.tuya.exporter.device;

public enum DeviceType {
    CIRCUIT_BREAKER,
    SOCKET,
    WATER_LEAK_DETECTOR,
    SMOKE_DETECTOR;

    @SuppressWarnings("EnhancedSwitchMigration")
    public static DeviceType parse(String type) {
        switch (type) {
            case "cz":
                return SOCKET;
            case "dlq":
                return CIRCUIT_BREAKER;
            case "sj":
                return WATER_LEAK_DETECTOR;
            case "ywbj":
                return SMOKE_DETECTOR;
            default:
                throw new DeviceException("Unknown device type: %s", type);
        }
    }
}
