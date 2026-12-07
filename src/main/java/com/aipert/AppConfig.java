package com.aipert;

record AppConfig(
        int serverPort,
        double defaultStandardBuffer,
        double defaultSafeBuffer
) {
    public static AppConfig fromEnv() {
        int port = parseIntOrDefault(System.getenv("SERVER_PORT"), 8080);
        double stdBuffer = parseDoubleOrDefault(System.getenv("DEFAULT_STANDARD_BUFFER"), 1.15);
        double safeBuffer = parseDoubleOrDefault(System.getenv("DEFAULT_SAFE_BUFFER"), 1.30);
        return new AppConfig(port, stdBuffer, safeBuffer);
    }

    private static int parseIntOrDefault(String val, int fallback) {
        if (val == null || val.isBlank()) return fallback;
        try {
            return Integer.parseInt(val.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private static double parseDoubleOrDefault(String val, double fallback) {
        if (val == null || val.isBlank()) return fallback;
        try {
            return Double.parseDouble(val.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}