package com.aipert;

class TenantConfig {
    private final double standardBufferMultiplier; // pvz., 1.15 (+15%)
    private final double safeBufferMultiplier;     // pvz., 1.30 (+30%)

    public TenantConfig(double standardBufferMultiplier, double safeBufferMultiplier) {
        this.standardBufferMultiplier = standardBufferMultiplier;
        this.safeBufferMultiplier = safeBufferMultiplier;
    }

    public double getStandardBufferMultiplier() { return standardBufferMultiplier; }
    public double getSafeBufferMultiplier() { return safeBufferMultiplier; }
}
