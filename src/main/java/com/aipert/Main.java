package com.aipert;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        AiPertCalculationEngine engine = new AiPertCalculationEngine(new CoefficientConfig());
        TenantProjectRepository repository = new TenantProjectRepository();

        repository.saveProject("AgenturaAlpha", 40.0, List.of(
                new Task("UI Prisijungimo forma", TaskType.BOILERPLATE, AiLevel.HIGH, 2.0, 4.0, 6.0),
                new Task("Vartotojų teisių valdiklis", TaskType.LOGIC, AiLevel.MEDIUM, 4.0, 6.0, 10.0),
                new Task("Mokėjimų API integracija", TaskType.LOGIC, AiLevel.HIGH, 10.0, 20.0, 30.0)
        ));

        repository.saveProject("FreelancerBeta", 65.0, List.of(
                new Task("Duomenų bazės migracija", TaskType.INTEGRATION, AiLevel.NONE, 5.0, 8.0, 12.0)
        ));

        String activeTenant = "AgenturaAlpha";
        List<Task> tasks = repository.getTasksForTenant(activeTenant, activeTenant);
        double rate = repository.getRateForTenant(activeTenant, activeTenant);

        EstimationResult result = engine.calculateEstimate(tasks, rate);

        System.out.println("=== AI-PERT SĄMATA (" + activeTenant + ") ===");
        System.out.println("Bendra tikėtina trukmė: " + result.getTotalDurationHours() + " val. (Standartinis nuokrypis σ: " + result.getStandardDeviation() + " val.)");
        System.out.println("Agresyvi kaina:  " + result.getAggressivePrice() + " EUR");
        System.out.println("Standartinė kaina (+15%): " + result.getStandardPrice() + " EUR");
        System.out.println("Saugi kaina (+30%):       " + result.getSafePrice() + " EUR");

        if (!result.getWarnings().isEmpty()) {
            System.out.println("\nRizikos įspėjimai:");
            result.getWarnings().forEach(w -> System.out.println("- " + w));
        }

        System.out.println("\n=== DUOMENŲ IR TARIFAIZOLIAVIMO PATIKRA ===");
        try {
            repository.getRateForTenant("AgenturaAlpha", "FreelancerBeta");
        } catch (UnauthorizedTenantAccessException e) {
            System.out.println("Užblokuota neleistina prieiga prie tarifų: " + e.getMessage());
        }
    }
}