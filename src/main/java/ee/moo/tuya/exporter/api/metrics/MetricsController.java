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

