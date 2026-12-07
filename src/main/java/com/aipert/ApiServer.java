package com.aipert;

import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

class ApiServer {
    private final HttpServer server;
    private final AiPertCalculationEngine engine;
    private final TenantProjectRepository repository;

    public ApiServer(AppConfig appConfig, AiPertCalculationEngine engine, TenantProjectRepository repository) throws IOException {
        this.server = HttpServer.create(new InetSocketAddress(appConfig.serverPort()), 0);
        this.engine = engine;
        this.repository = repository;

        this.server.createContext("/health", this::handleHealth);
        this.server.createContext("/api/tenants/", this::handleTenantRoutes);
    }

    public void start() {
        server.start();
    }

    private void handleHealth(HttpExchange exchange) throws IOException {
        sendJson(exchange, 200, "{\"status\":\"ok\"}");
    }

    private void handleTenantRoutes(HttpExchange exchange) throws IOException {
        try {
            AuthContext auth = parseAuth(exchange.getRequestHeaders());
            String path = exchange.getRequestURI().getPath(); // pvz. /api/tenants/AgenturaAlpha/estimate
            String withoutPrefix = path.substring("/api/tenants/".length());
            String[] parts = withoutPrefix.split("/");

            if (parts.length < 2) {
                sendJson(exchange, 400, "{\"error\":\"Neteisingas kelias\"}");
                return;
            }

            String targetTenantId = parts[0];
            String action = parts[1];
            String method = exchange.getRequestMethod();

            if ("GET".equalsIgnoreCase(method) && "estimate".equals(action)) {
                List<Task> tasks = repository.getTasksForTenant(auth, targetTenantId);
                double rate = repository.getRateForTenant(auth, targetTenantId);
                TenantConfig config = repository.getConfigForTenant(auth, targetTenantId);
                EstimationResult result = engine.calculateEstimate(tasks, rate, config);

                String json = String.format(
                        "{\"tenantId\":\"%s\",\"totalDurationHours\":%.2f,\"standardDeviation\":%.2f,\"aggressivePrice\":%.2f,\"standardPrice\":%.2f,\"safePrice\":%.2f,\"standardBuffer\":%.2f,\"safeBuffer\":%.2f,\"warningsCount\":%d}",
                        targetTenantId,
                        result.getTotalDurationHours(),
                        result.getStandardDeviation(),
                        result.getAggressivePrice(),
                        result.getStandardPrice(),
                        result.getSafePrice(),
                        config.getStandardBufferMultiplier(),
                        config.getSafeBufferMultiplier(),
                        result.getWarnings().size()
                );
                sendJson(exchange, 200, json);
                return;
            }

            if ("PUT".equalsIgnoreCase(method) && "config".equals(action)) {
                Map<String, String> query = parseQuery(exchange.getRequestURI());
                double std = Double.parseDouble(query.getOrDefault("standard", "1.15"));
                double safe = Double.parseDouble(query.getOrDefault("safe", "1.30"));

                repository.updateConfig(auth, targetTenantId, new TenantConfig(std, safe));
                sendJson(exchange, 200, String.format(
                        "{\"tenantId\":\"%s\",\"standardBuffer\":%.2f,\"safeBuffer\":%.2f}",
                        targetTenantId, std, safe
                ));
                return;
            }

            sendJson(exchange, 404, "{\"error\":\"Nerasta\"}");
        } catch (UnauthorizedTenantAccessException e) {
            sendJson(exchange, 403, "{\"error\":\"" + escape(e.getMessage()) + "\"}");
        } catch (IllegalArgumentException e) {
            sendJson(exchange, 400, "{\"error\":\"" + escape(e.getMessage()) + "\"}");
        } catch (Exception e) {
            sendJson(exchange, 500, "{\"error\":\"" + escape(e.getMessage()) + "\"}");
        }
    }

    private AuthContext parseAuth(Headers headers) {
        String userId = headers.getFirst("X-User-Id");
        String tenantId = headers.getFirst("X-Tenant-Id");
        String roleStr = headers.getFirst("X-Role");

        if (userId == null || tenantId == null || roleStr == null) {
            throw new UnauthorizedTenantAccessException("Trūksta autentifikacijos antraščių (X-User-Id, X-Tenant-Id, X-Role).");
        }

        Role role = Role.valueOf(roleStr.trim().toUpperCase());
        return new AuthContext(userId.trim(), tenantId.trim(), role);
    }

    private Map<String, String> parseQuery(URI uri) {
        Map<String, String> map = new HashMap<>();
        String raw = uri.getRawQuery();
        if (raw == null || raw.isBlank()) return map;
        for (String pair : raw.split("&")) {
            String[] kv = pair.split("=", 2);
            if (kv.length == 2) {
                map.put(kv[0], kv[1]);
            }
        }
        return map;
    }

    private void sendJson(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private String escape(String s) {
        return s == null ? "" : s.replace("\"", "\\\"");
    }
}