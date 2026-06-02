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
import ee.moo.tiny.common.util.StringUtil;
import ee.moo.tiny.prometheus.Label;
import ee.moo.tiny.prometheus.Metric;
import ee.moo.tiny.prometheus.MetricWithSamples;
import ee.moo.tiny.prometheus.Sample;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static ee.moo.tiny.prometheus.Metric.counter;
import static ee.moo.tiny.prometheus.Metric.gauge;

public class DeviceRegistry {

    public static final Metric DEVICE_ONLINE = gauge(
        "tuya_device_online",
        "If device is online (powered on and network connected) (on = 1.0 / off = 0.0)"
    );

    public static final Metric DEVICE_ENERGY_TOTAL = counter(
        "tuya_device_energy_total",
        "Total energy consumed by device in kw/h"
    );

    public static final Metric DEVICE_POWER = gauge(
        "tuya_device_power",
        "Current device power in W"
    );

    public static final Metric DEVICE_CURRENT = gauge(
        "tuya_device_current",
        "Current device current in A"
    );

    public static final Metric DEVICE_VOLTAGE = gauge(
        "tuya_device_voltage",
        "Current device voltage in V"
    );

    public static final Metric DEVICE_TEMPERATURE = gauge(
        "tuya_device_temperature",
        "Current device temperature in C"
    );

    public static final Metric DEVICE_ON = gauge(
        "tuya_device_on",
        "If device is allowing power through (on = 1.0 / off = 0.0)"
    );

    public static final Metric DEVICE_FAULT = gauge(
        "tuya_device_fault",
        "If device has a fault (fault = 1.0 / no fault = 0.0)"
    );

    private static final Logger log = new Logger(DeviceRegistry.class);

    private final List<Device> devices;

    private final List<DeviceRegistryWorker> workers;

    private final Map<Integer, DeviceStats> cache = new ConcurrentHashMap<>();

    private ExecutorService executor;

    public DeviceRegistry(List<Device> devices) {
        var list = new ArrayList<Device>();
        if (devices != null) {
            list.addAll(devices);
        }
        list.sort(Comparator.comparing(Device::id));

        this.devices = Collections.unmodifiableList(list);
        this.workers = new ArrayList<>();
    }

    public synchronized void start() {
        if (executor != null) {
            throw new DeviceException("DeviceRegistry already started");
        }

        executor = Executors.newVirtualThreadPerTaskExecutor();

        for (var device : devices) {
            if (device.canMonitor()) {
                workers.add(new DeviceRegistryWorker(this, device, executor));
            }
        }

        for (var worker : workers) {
            worker.start();
        }
    }

    public synchronized void stop() {
        for (var worker : workers) {
            try {
                worker.stop();
            } catch (Exception e) {
                log.debug("Error during worker shutdown (%s), ignoring: %s", worker.getName(), e.getMessage(), e);
            }
        }
        workers.clear();

        if (executor != null) {
            executor.shutdown();
            try {
                if (!executor.awaitTermination(3, TimeUnit.SECONDS)) {
                    executor.shutdownNow();
                }
            } catch (InterruptedException e) {
                executor.shutdownNow();
                Thread.currentThread().interrupt();
            }
            executor = null;
        }
    }

    public void update(Device device, DeviceStats stats) {
        cache.compute(device.id(), (_, prev) -> DeviceStats
            .next(device.id(), stats.timestamp(), prev, stats));
    }

    public Device getDevice(Integer id) {
        return devices.stream()
            .filter(d -> d.id().equals(id))
            .findFirst()
            .orElse(null);
    }

    public List<MetricWithSamples> getMetrics() {
        var metrics = new ArrayList<MetricWithSamples>();

        var online = new ArrayList<Sample>();
        var energy = new ArrayList<Sample>();
        var power = new ArrayList<Sample>();
        var current = new ArrayList<Sample>();
        var voltage = new ArrayList<Sample>();
        var temp = new ArrayList<Sample>();
        var on = new ArrayList<Sample>();
        var fault = new ArrayList<Sample>();

        for (var device : devices) {
            var labels = labels(device);

            var stats = cache.get(device.id());
            if (stats == null) {
                online.add(new Sample(labels, false));
                continue;
            }

            online.add(new Sample(labels, stats.online()));
            energy.add(new Sample(labels, stats.energy()));

            if (!stats.isOnline()) {
                continue;
            }

            if (stats.power() != null) {
                power.add(new Sample(labels, stats.power()));
            }

            if (stats.current() != null) {
                current.add(new Sample(labels, stats.current()));
            }

            if (stats.voltage() != null) {
                voltage.add(new Sample(labels, stats.voltage()));
            }

            if (stats.temperature() != null) {
                temp.add(new Sample(labels, stats.temperature()));
            }

            if (stats.on() != null) {
                on.add(new Sample(labels, stats.on()));
            }

            if (stats.fault() != null) {
                fault.add(new Sample(labels, stats.fault()));
            }
        }

        metrics.add(new MetricWithSamples(DEVICE_ONLINE, online));
        metrics.add(new MetricWithSamples(DEVICE_ENERGY_TOTAL, energy));
        metrics.add(new MetricWithSamples(DEVICE_POWER, power));
        metrics.add(new MetricWithSamples(DEVICE_CURRENT, current));
        metrics.add(new MetricWithSamples(DEVICE_VOLTAGE, voltage));
        metrics.add(new MetricWithSamples(DEVICE_TEMPERATURE, temp));
        metrics.add(new MetricWithSamples(DEVICE_ON, on));
        metrics.add(new MetricWithSamples(DEVICE_FAULT, fault));

        return metrics;
    }

    private List<Label> labels(Device device) {
        var labels = new ArrayList<Label>();
        labels.add(new Label("device", device.id()));
        labels.add(new Label("tuya_id", device.tuyaId()));
        labels.add(new Label("name", device.name()));
        labels.add(new Label("type", device.type()));

        if (!StringUtil.isEmpty(device.ip())) {
            labels.add(new Label("ip", device.ip()));
        }
        if (!StringUtil.isEmpty(device.location())) {
            labels.add(new Label("location", device.location()));
        }

        for (var tag : device.tags()) {
            labels.add(new Label(tag, true));
        }

        return labels;
    }
}
