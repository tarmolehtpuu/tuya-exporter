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
package ee.moo.tuya.exporter.api.metrics;

import com.sun.net.httpserver.HttpExchange;
import ee.moo.tiny.common.util.StringUtil;
import ee.moo.tiny.common.web.Controller;
import ee.moo.tiny.common.web.Route;
import ee.moo.tiny.prometheus.PrometheusExporter;
import ee.moo.tuya.exporter.device.DeviceRegistry;


public class MetricsController extends Controller {

    private final DeviceRegistry registry;

    public MetricsController(DeviceRegistry registry) {
        this.registry = registry;
    }

    @Override
    protected Route route(HttpExchange exchange) {
        if (!StringUtil.equalsIgnoreCase("GET", exchange.getRequestMethod())) {
            return Route.UNKNOWN;
        }
        return new Route("metrics", "index", 0L);
    }

    @Override
    protected Response handle(HttpExchange exchange, Route route) {
        return new PrometheusResponse(200, new PrometheusExporter(registry.getMetrics()).export());
    }
}

