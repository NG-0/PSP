package com.aipert;

import java.util.ArrayList;
import java.util.List;

class AiPertCalculationEngine {
    private final CoefficientProvider coefficientProvider;

    public AiPertCalculationEngine(CoefficientProvider coefficientProvider) {
        this.coefficientProvider = coefficientProvider;
    }

    public EstimationResult calculateEstimate(List<Task> tasks, double hourlyRate, TenantConfig config) {
        if (tasks == null || tasks.isEmpty()) {
            return new EstimationResult(0.0, 0.0, 0.0, 0.0, 0.0, new ArrayList<>());
        }

        double totalDuration = 0.0;
        double sumOfVariance = 0.0;
        List<String> warnings = new ArrayList<>();

        for (Task task : tasks) {
            validateTaskEstimates(task);

            CoefficientConfig.Coefficients coeffs = coefficientProvider.getCoefficients(task.getType(), task.getAiLevel());

            double oPrime = task.getOptimistic() * coeffs.getSpeedup();
            double mPrime = task.getMostLikely() * coeffs.getSpeedup();
            double pPrime = task.getPessimistic() * coeffs.getRisk();

            double taskDuration = (oPrime + (4.0 * mPrime) + pPrime) / 6.0;
            totalDuration += taskDuration;

            double taskSigma = (pPrime - oPrime) / 6.0;
            sumOfVariance += taskSigma * taskSigma;

            if (task.getType() == TaskType.LOGIC && task.getAiLevel() == AiLevel.HIGH) {
                warnings.add("[ĮSPĖJIMAS] Užduotis \"" + task.getName()
                        + "\": High AI + Sudėtinga logika padidina klaidų taisymo laiką.");
            }
        }

        double totalSigma = Math.sqrt(sumOfVariance);
        double aggressivePrice = totalDuration * hourlyRate;
        double standardPrice = totalDuration * (hourlyRate * config.getStandardBufferMultiplier());
        double safePrice = totalDuration * (hourlyRate * config.getSafeBufferMultiplier());

        return new EstimationResult(
                round2(totalDuration),
                round2(totalSigma),
                round2(aggressivePrice),
                round2(standardPrice),
                round2(safePrice),
                warnings
        );
    }

    private void validateTaskEstimates(Task task) {
        if (task.getOptimistic() <= 0) {
            throw new InvalidTimeEstimatesException("Optimistinis laikas (O) privalo būti didesnis už 0.");
        }
        if (task.getMostLikely() < task.getOptimistic()) {
            throw new InvalidTimeEstimatesException("Tikėtinas laikas (M) negali būti mažesnis už optimistinį (O).");
        }
        if (task.getPessimistic() < task.getMostLikely()) {
            throw new InvalidTimeEstimatesException("Pesimistinis laikas (P) negali būti mažesnis už tikėtiną (M).");
        }
    }

    private double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}