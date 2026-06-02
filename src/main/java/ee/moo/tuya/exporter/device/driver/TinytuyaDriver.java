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

import ee.moo.tiny.common.log.Logger;
import ee.moo.tiny.common.util.StringUtil;
import ee.moo.tiny.json.Json;
import ee.moo.tiny.json.JsonObject;
import ee.moo.tuya.exporter.device.Device;
import ee.moo.tuya.exporter.device.DeviceException;
import ee.moo.tuya.exporter.device.DeviceStats;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

import static java.nio.charset.StandardCharsets.UTF_8;

public class TinytuyaDriver implements Driver {

    private static final Logger log = new Logger(TinytuyaDriver.class);

    private static final String SCRIPT_STATUS = """
        import tinytuya
        import os
        d = tinytuya.OutletDevice(os.environ['TUYA_ID'], os.environ['TUYA_IP'], os.environ['TUYA_KEY'])
        d.set_version(float(os.environ['TUYA_VERSION']))
        s = d.status().get('dps', {}).get('1')
        print(str(s).lower())
        """;

    private static final String SCRIPT_TURN_ON = """
        import tinytuya
        import os
        d = tinytuya.OutletDevice(os.environ['TUYA_ID'], os.environ['TUYA_IP'], os.environ['TUYA_KEY'])
        d.set_version(float(os.environ['TUYA_VERSION']))
        d.turn_on()
        """;

    private static final String SCRIPT_TURN_OFF = """
        import tinytuya
        import os
        d = tinytuya.OutletDevice(os.environ['TUYA_ID'], os.environ['TUYA_IP'], os.environ['TUYA_KEY'])
        d.set_version(float(os.environ['TUYA_VERSION']))
        d.turn_off()
        """;

    private static final String SCRIPT_STATS = """
        import tinytuya
        import os
        import json
        d = tinytuya.OutletDevice(os.environ['TUYA_ID'], os.environ['TUYA_IP'], os.environ['TUYA_KEY'])
        d.set_version(float(os.environ['TUYA_VERSION']))
        print(json.dumps(d.status()))
        """;

    private static String readToString(InputStream is) {
        try (is) {
            return new String(is.readAllBytes(), UTF_8);
        } catch (IOException e) {
            throw new DeviceException("Tinytuya Error: %s", e.getMessage(), e);
        }
    }

    private static Double readPower(JsonObject obj) {
        return obj.contains("19") ? obj.getInt("19") / 10.0 : null;
    }

    private static Double readCurrent(JsonObject obj) {
        return obj.contains("18") ? obj.getInt("18") / 1000.0 : null;
    }

    private static Double readVoltage(JsonObject obj) {
        return obj.contains("20") ? obj.getInt("20") / 10.0 : null;
    }

    private static Double readTemperature(JsonObject obj) {
        return obj.contains("47") ? obj.getDouble("47") : null;
    }

    private static Boolean readOn(JsonObject obj) {
        return obj.contains("1") ? obj.getBoolean("1") : null;
    }

    private static Boolean readOnline(JsonObject obj) {
        return true;
    }

    private static Boolean readFault(JsonObject obj) {
        return obj.contains("26") ? obj.getInt("26") != 0 : null;
    }

    @Override
    public boolean getStatus(Device device) {
        try {
            return StringUtil.equals("true", python(device, SCRIPT_STATUS));
        } catch (Exception e) {
            throw new DeviceException("Status check failed for device: %d", device.id());
        }
    }

    @Override
    public void turnOn(Device device) {
        try {
            python(device, SCRIPT_TURN_ON);
        } catch (IOException | InterruptedException | ExecutionException e) {
            throw new DeviceException(
                "Turn on failed for device (%d): %s",
                device.id(),
                e.getMessage(),
                e
            );
        }
    }

    @Override
    public void turnOff(Device device) {
        try {
            python(device, SCRIPT_TURN_OFF);
        } catch (IOException | ExecutionException | InterruptedException e) {
            throw new DeviceException(
                "Turn off failed for device (%d): %s",
                device.id(),
                e.getMessage(),
                e
            );
        }
    }

    @Override
    public DeviceStats getStats(Device device) {
        var now = System.currentTimeMillis();

        try {
            var root = Json.read(python(device, SCRIPT_STATS)).asObject();
            if (root.contains("error")) {
                return new DeviceStats(device.id(), now, null);
            }

            var json = root.getObject("dps");
            return new DeviceStats(
                device.id(),
                now,
                readOnline(json),
                null,
                readPower(json),
                readCurrent(json),
                readVoltage(json),
                readTemperature(json),
                readOn(json),
                readFault(json)
            );
        } catch (IOException | ExecutionException | InterruptedException e) {
            log.error(e.getMessage(), e);

            return new DeviceStats(
                device.id(),
                now,
                null
            );
        }
    }

    protected String python(Device device, String script) throws IOException, InterruptedException, ExecutionException {
        var cmd = List.of("python3", "-c", script);

        var builder = new ProcessBuilder(cmd);
        var env = builder.environment();

        env.put("TUYA_ID", device.tuyaId());
        env.put("TUYA_KEY", device.key());
        env.put("TUYA_IP", device.ip());
        env.put("TUYA_VERSION", device.version());

        var process = builder.start();

        var stdoutFuture = CompletableFuture.supplyAsync(() -> readToString(process.getInputStream()));
        var stderrFuture = CompletableFuture.supplyAsync(() -> readToString(process.getErrorStream()));

        boolean done = process.waitFor(12, TimeUnit.SECONDS);
        if (!done) {
            process.destroyForcibly();
            throw new DeviceException(
                "Tinytuya execution timed out after 12 seconds for device: %d",
                device.id()
            );
        }

        var stdout = stdoutFuture.get().lines().toList();
        var stderr = stderrFuture.get().lines().toList();

        if (process.exitValue() != 0) {
            log.error("Tinytuya Python driver error (code=%d)", process.exitValue());
            for (var line : stdout) {
                log.info(line);
            }
            for (var line : stderr) {
                log.error(line);
            }
            throw new DeviceException("Tinytuya Python driver error (code=%d)", process.exitValue());
        }

        return stdout.stream()
            .map(StringUtil::trim)
            .filter(s -> !StringUtil.isEmpty(s))
            .findFirst()
            .orElse("");
    }
}
