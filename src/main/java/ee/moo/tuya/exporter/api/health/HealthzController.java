package ee.moo.tuya.exporter.api.health;

import com.sun.net.httpserver.HttpExchange;
import ee.moo.tiny.common.util.StringUtil;
import ee.moo.tiny.common.web.Controller;
import ee.moo.tiny.common.web.Route;

public class HealthzController extends Controller {

    @Override
    protected Route route(HttpExchange exchange) {
        if (!StringUtil.equals(exchange.getRequestMethod(), "GET")) {
            return Route.UNKNOWN;
        }
        return new Route("healthz", "index", 0L);
    }

    @Override
    protected Response handle(HttpExchange exchange, Route route) {
        return new TextResponse(200, "Healthy!");
    }
}
