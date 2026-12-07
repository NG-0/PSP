package com.aipert;

interface CoefficientProvider {
    CoefficientConfig.Coefficients getCoefficients(TaskType type, AiLevel aiLevel);
}

class CoefficientConfig implements CoefficientProvider {
    public static class Coefficients {
        private final double speedup;
        private final double risk;

        public Coefficients(double speedup, double risk) {
            this.speedup = speedup;
            this.risk = risk;
        }

        public double getSpeedup() { return speedup; }
        public double getRisk() { return risk; }
    }

    @Override
    public Coefficients getCoefficients(TaskType type, AiLevel aiLevel) {
        return switch (type) {
            case BOILERPLATE -> switch (aiLevel) {
                case AGENTIC -> new Coefficients(0.10, 1.50);
                case HIGH -> new Coefficients(0.30, 1.00);
                case MEDIUM -> new Coefficients(0.50, 1.00);
                case NONE -> new Coefficients(1.00, 1.00);
            };
            case LOGIC -> switch (aiLevel) {
                case AGENTIC -> new Coefficients(0.10, 1.50);
                case HIGH -> new Coefficients(0.85, 1.35);
                case MEDIUM -> new Coefficients(0.90, 1.15);
                case NONE -> new Coefficients(1.00, 1.00);
            };
            case INTEGRATION -> switch (aiLevel) {
                case AGENTIC -> new Coefficients(0.10, 1.50);
                case HIGH -> new Coefficients(0.70, 1.40);
                case MEDIUM -> new Coefficients(0.85, 1.20);
                case NONE -> new Coefficients(1.00, 1.00);
            };
        };
    }
}