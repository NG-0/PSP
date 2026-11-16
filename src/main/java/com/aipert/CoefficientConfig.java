package com.aipert;

/**
 * PROJEKTO PRIELAIDA:
 * DI įrankių greitinimo (S) ir klaidų taisymo rizikos (R) koeficientai bei 15%/30% buferiai
 * yra empirinės prielaidos, užtikrinančios statistiškai pagrįstą PERT modelio pritaikymą.
 */
class CoefficientConfig {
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

    public Coefficients getCoefficients(TaskType type, AiLevel aiLevel) {
        switch (type) {
            case BOILERPLATE:
                if (aiLevel == AiLevel.HIGH) return new Coefficients(0.30, 1.00);
                if (aiLevel == AiLevel.MEDIUM) return new Coefficients(0.50, 1.00);
                return new Coefficients(1.00, 1.00);
            case LOGIC:
                if (aiLevel == AiLevel.HIGH) return new Coefficients(0.85, 1.35);
                if (aiLevel == AiLevel.MEDIUM) return new Coefficients(0.90, 1.15);
                return new Coefficients(1.00, 1.00);
            case INTEGRATION:
                if (aiLevel == AiLevel.HIGH) return new Coefficients(0.70, 1.40);
                if (aiLevel == AiLevel.MEDIUM) return new Coefficients(0.85, 1.20);
                return new Coefficients(1.00, 1.00);
            default:
                return new Coefficients(1.00, 1.00);
        }
    }
}