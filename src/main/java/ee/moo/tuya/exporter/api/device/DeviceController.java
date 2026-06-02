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
package ee.moo.tuya.exporter.api.device;

import com.sun.net.httpserver.HttpExchange;
import ee.moo.tiny.common.util.StringUtil;
import ee.moo.tiny.common.web.Controller;
import ee.moo.tiny.common.web.Route;
import ee.moo.tiny.json.Json;
import ee.moo.tiny.json.JsonArray;
import ee.moo.tuya.exporter.api.device.model.DeviceStatsV1;
import ee.moo.tuya.exporter.api.device.model.DeviceStatusV1;
import ee.moo.tuya.exporter.api.device.model.DeviceV1;
import ee.moo.tuya.exporter.device.Device;

import java.util.*;

public class DeviceController extends Controller {

    private final String ns;
    private final List<Device> devices;

    public DeviceController(String ns, List<Device> devices) {
        var list = new ArrayList<Device>();
        if (devices != null && !devices.isEmpty()) {
            list.addAll(devices);
        }
        list.sort(Comparator.comparing(Device::id));

        this.ns = ns;
        this.devices = Collections.unmodifiableList(list);
    }

    @Override
    protected Route route(HttpExchange exchange) {
        var method = exchange.getRequestMethod();
        var path = exchange.getRequestURI().getPath();

        if (!Set.of("GET", "POST").contains(method)) {
            return Route.UNKNOWN;
        }

        var route = Route.parse(ns, method, path);

        if (!StringUtil.equals(ns, route.ns())) {
            return Route.UNKNOWN;
        }
        if (StringUtil.equals("GET", method)) {
            if (!Set.of("show", "status", "stats", "index").contains(route.action())) {
                return Route.UNKNOWN;
            }
        }
        if (StringUtil.equals("POST", method)) {
            if (!Set.of("on", "off", "toggle").contains(route.action())) {
                return Route.UNKNOWN;
            }
        }

        return route;
    }

    @Override
    protected Response handle(HttpExchange exchange, Route route) {
        return switch (route.action()) {
            case "show" -> show(exchange, route.id());
            case "status" -> status(exchange, route.id());
            case "stats" -> stats(exchange, route.id());
            case "index" -> index();
            case "on" -> on(exchange, route.id());
            case "off" -> off(exchange, route.id());
            case "toggle" -> toggle(exchange, route.id());
            default -> error404(exchange);
        };
    }

    private Response show(HttpExchange exchange, Long id) {
        var device = findDevice(id);
        if (device == null) {
            return error404(exchange);
        }

        return new JsonResponse(200, Json.write(new DeviceV1(device).toJson()));
    }

    private Response status(HttpExchange exchange, Long id) {
        var device = findDevice(id);
        if (device == null) {
            return error404(exchange);
        }

        var json = Json.write(
            new DeviceStatusV1(
                device.id(),
                device.getStatus()
            ).toJson()
        );

        return new JsonResponse(200, json);
    }

    private Response stats(HttpExchange exchange, Long id) {
        var device = findDevice(id);
        if (device == null) {
            return error404(exchange);
        }

        return new JsonResponse(200, Json.write(new DeviceStatsV1(device, device.getStats()).toJson()));
    }

    private Response index() {
        var json = new JsonArray();
        for (var device : devices) {
            json.add(new DeviceV1(device).toJson());
        }

        return new JsonResponse(200, Json.write(json));
    }

    private Response on(HttpExchange exchange, Long id) {
        var device = findDevice(id);
        if (device == null) {
            return error404(exchange);
        }

        device.turnOn();

        var json = Json.write(
            new DeviceStatusV1(
                device.id(),
                device.getStatus()
            ).toJson()
        );

        return new JsonResponse(200, json);
    }

    private Response off(HttpExchange exchange, Long id) {
        var device = findDevice(id);
        if (device == null) {
            return error404(exchange);
        }

        device.turnOff();

        var json = Json.write(
            new DeviceStatusV1(
                device.id(),
                device.getStatus()
            ).toJson()
        );

        return new JsonResponse(200, json);
    }

    private Response toggle(HttpExchange exchange, Long id) {
        var device = findDevice(id);
        if (device == null) {
            return error404(exchange);
        }

        device.toggle();

        var json = Json.write(
            new DeviceStatusV1(
                device.id(),
                device.getStatus()
            ).toJson()
        );

        return new JsonResponse(200, json);
    }

    private Device findDevice(Long id) {
        return devices.stream()
            .filter(d -> Long.valueOf(d.id()).equals(id))
            .findFirst()
            .orElse(null);
    }
}
