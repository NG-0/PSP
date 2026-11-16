package com.aipert;

import java.util.ArrayList;
import java.util.List;

class AiPertCalculationEngine {
    private final CoefficientConfig coefficientConfig;

    public AiPertCalculationEngine(CoefficientConfig coefficientConfig) {
        this.coefficientConfig = coefficientConfig;
    }

    public EstimationResult calculateEstimate(List<Task> tasks, double hourlyRate) {
        if (tasks == null || tasks.isEmpty()) {
            return new EstimationResult(0.0, 0.0, 0.0, 0.0, 0.0, new ArrayList<>());
        }

        double totalDuration = 0.0;
        double sumOfVariance = 0.0;
        List<String> warnings = new ArrayList<>();

        for (Task task : tasks) {
            if (task.getOptimistic() <= 0) {
                throw new InvalidTimeEstimatesException("Optimistinis laikas (O) privalo būti didesnis už 0.");
            }
            if (task.getMostLikely() < 0) {
                throw new InvalidTimeEstimatesException("Tikėtinas laikas (M) negali būti neigiamas.");
            }
            if (task.getMostLikely() < task.getOptimistic()) {
                throw new InvalidTimeEstimatesException("Tikėtinas laikas (M) negali būti mažesnis už optimistinį (O).");
            }
            if (task.getPessimistic() < task.getMostLikely()) {
                throw new InvalidTimeEstimatesException("Pesimistinis laikas (P) negali būti mažesnis už tikėtiną (M).");
            }

            CoefficientConfig.Coefficients coeffs = coefficientConfig.getCoefficients(task.getType(), task.getAiLevel());

            double oPrime = task.getOptimistic() * coeffs.getSpeedup();
            double mPrime = task.getMostLikely() * coeffs.getSpeedup();
            double pPrime = task.getPessimistic() * coeffs.getRisk();

            double taskDuration = (oPrime + (4 * mPrime) + pPrime) / 6.0;
            totalDuration += taskDuration;

            double taskSigma = (pPrime - oPrime) / 6.0;
            sumOfVariance += (taskSigma * taskSigma);

            if (task.getType() == TaskType.LOGIC && task.getAiLevel() == AiLevel.HIGH) {
                warnings.add("[ĮSPĖJIMAS] Užduotis \"" + task.getName() + "\": High AI + Sudėtinga logika padidina klaidų taisymo laiką.");
            }
        }

        double totalSigma = Math.sqrt(sumOfVariance);
        double aggressivePrice = totalDuration * hourlyRate;
        double standardPrice = totalDuration * (hourlyRate * 1.15);
        double safePrice = totalDuration * (hourlyRate * 1.30);

        return new EstimationResult(
                Math.round(totalDuration * 100.0) / 100.0,
                Math.round(totalSigma * 100.0) / 100.0,
                Math.round(aggressivePrice * 100.0) / 100.0,
                Math.round(standardPrice * 100.0) / 100.0,
                Math.round(safePrice * 100.0) / 100.0,
                warnings
        );
    }
}