package ee.moo.tuya.exporter.device;

public class DeviceException extends RuntimeException {

    public DeviceException(String message, Object... args) {
        super(String.format(message, args));
    }

    public DeviceException(String message, Throwable cause) {
        super(message, cause);
    }

    public DeviceException(String message, Throwable cause, Object... args) {
        super(String.format(message, args), cause);
    }
}
