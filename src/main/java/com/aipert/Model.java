package com.aipert;

import java.util.List;

enum TaskType {
    BOILERPLATE,
    LOGIC,
    INTEGRATION
}

enum AiLevel {
    HIGH,
    MEDIUM,
    NONE,
    AGENTIC
}

class Task {
    private final String name;
    private final TaskType type;
    private final AiLevel aiLevel;
    private final double optimistic;  // O
    private final double mostLikely;  // M
    private final double pessimistic; // P

    public Task(String name, TaskType type, AiLevel aiLevel, double optimistic, double mostLikely, double pessimistic) {
        this.name = name;
        this.type = type;
        this.aiLevel = aiLevel;
        this.optimistic = optimistic;
        this.mostLikely = mostLikely;
        this.pessimistic = pessimistic;
    }

    public String getName() { return name; }
    public TaskType getType() { return type; }
    public AiLevel getAiLevel() { return aiLevel; }
    public double getOptimistic() { return optimistic; }
    public double getMostLikely() { return mostLikely; }
    public double getPessimistic() { return pessimistic; }
}

class EstimationResult {
    private final double totalDurationHours;
    private final double standardDeviation;
    private final double aggressivePrice;
    private final double standardPrice;
    private final double safePrice;
    private final List<String> warnings;

    public EstimationResult(double totalDurationHours, double standardDeviation, double aggressivePrice,
                            double standardPrice, double safePrice, List<String> warnings) {
        this.totalDurationHours = totalDurationHours;
        this.standardDeviation = standardDeviation;
        this.aggressivePrice = aggressivePrice;
        this.standardPrice = standardPrice;
        this.safePrice = safePrice;
        this.warnings = warnings;
    }

    public double getTotalDurationHours() { return totalDurationHours; }
    public double getStandardDeviation() { return standardDeviation; }
    public double getAggressivePrice() { return aggressivePrice; }
    public double getStandardPrice() { return standardPrice; }
    public double getSafePrice() { return safePrice; }
    public List<String> getWarnings() { return warnings; }
}

class InvalidTimeEstimatesException extends RuntimeException {
    public InvalidTimeEstimatesException(String message) {
        super(message);
    }
}

class UnauthorizedTenantAccessException extends RuntimeException {
    public UnauthorizedTenantAccessException(String message) {
        super(message);
    }
}