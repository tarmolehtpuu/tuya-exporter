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
package ee.moo.tuya.exporter.api.auth;

import com.sun.net.httpserver.Filter;
import com.sun.net.httpserver.HttpExchange;
import ee.moo.tiny.common.util.StringUtil;

import java.io.IOException;

import static java.nio.charset.StandardCharsets.UTF_8;

public class AuthenticationFilter extends Filter {

    private final String token;

    public AuthenticationFilter(String token) {
        this.token = token;
    }

    @Override
    public void doFilter(HttpExchange exchange, Chain chain) throws IOException {
        var bearer = getBearerToken(exchange);

        if (bearer == null) {
            error(exchange, 401, "ERROR 401: Unauthorized");
            return;
        }

        if (!StringUtil.equals(token, bearer)) {
            error(exchange, 403, "ERROR 403: Forbidden");
            return;
        }

        chain.doFilter(exchange);
    }

    private String getBearerToken(HttpExchange exchange) {
        var headers = exchange.getRequestHeaders().get("Authorization");
        if (headers == null || headers.isEmpty()) {
            return null;
        }

        var auth = headers.getFirst();
        if (!auth.startsWith("Bearer ")) {
            return null;
        }

        return auth.substring(7).trim();
    }

    private void error(HttpExchange exchange, int code, String message) throws IOException {
        var bytes = message.getBytes(UTF_8);

        exchange.getResponseHeaders().set("Content-Type", "text/plain");
        exchange.sendResponseHeaders(code, bytes.length);

        try (var os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    @Override
    public String description() {
        return "Intercepts http requests and requires valid Bearer token";
    }
}
