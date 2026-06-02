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

import ee.moo.tiny.common.log.Logger;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public class DeviceRegistryWorker {

    private static final Logger log = new Logger(DeviceRegistryWorker.class);

    private final Device device;
    private final DeviceRegistry registry;
    private final ExecutorService executor;

    private Future<?> task;

    public DeviceRegistryWorker(DeviceRegistry registry, Device device, ExecutorService executor) {
        this.registry = registry;
        this.device = device;
        this.executor = executor;
    }

    public String getName() {
        return String.format("device-registry-worker-%d", device.id());
    }

    public synchronized void start() {
        if (task != null) {
            throw new DeviceException("Worker (%s) already started", getName());
        }

        log.info("Starting worker (%s)", getName());
        task = executor.submit(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                var originalName = Thread.currentThread().getName();
                try {
                    Thread.currentThread().setName(getName());
                    registry.update(device, device.getStats());
                } catch (Exception e) {
                    log.error("Error in worker (%s): %s", getName(), e.getMessage(), e);
                } finally {
                    Thread.currentThread().setName(originalName);
                }

                try {
                    TimeUnit.SECONDS.sleep(15);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        });
    }

    public synchronized void stop() {
        if (task == null) {
            return;
        }

        log.info("Stopping worker (%s)", getName());

        task.cancel(true);
        task = null;
    }
}
