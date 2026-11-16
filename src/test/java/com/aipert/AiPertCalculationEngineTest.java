package com.aipert;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AiPertCalculationEngineTest {

    private AiPertCalculationEngine engine;
    private TenantProjectRepository repository;

    @BeforeEach
    void setUp() {
        engine = new AiPertCalculationEngine(new CoefficientConfig());
        repository = new TenantProjectRepository();
    }

    @Test
    void testNormalCase() {
        // Įkainis: 40 EUR/val., Boilerplate + High AI (S=0.30, R=1.00), O=2, M=4, P=6 -> E=1.9 val.
        Task task = new Task("CRUD modulio kūrimas", TaskType.BOILERPLATE, AiLevel.HIGH, 2.0, 4.0, 6.0);
        EstimationResult result = engine.calculateEstimate(List.of(task), 40.0);

        assertEquals(1.9, result.getTotalDurationHours(), 0.01);
        assertEquals(0.9, result.getStandardDeviation(), 0.01);
        assertEquals(76.0, result.getAggressivePrice(), 0.01);
        assertEquals(87.4, result.getStandardPrice(), 0.01);
        assertEquals(98.8, result.getSafePrice(), 0.01);
    }

    @Test
    void testEdgeCaseHighRiskLogic() {
        // Įkainis: 50 EUR/val., Logic + High AI (S=0.85, R=1.35), O=10, M=20, P=30 -> E=19.5 val.
        Task task = new Task("Algoritmo realizacija", TaskType.LOGIC, AiLevel.HIGH, 10.0, 20.0, 30.0);
        EstimationResult result = engine.calculateEstimate(List.of(task), 50.0);

        assertEquals(19.5, result.getTotalDurationHours(), 0.01);
        assertEquals(5.33, result.getStandardDeviation(), 0.01);
        assertFalse(result.getWarnings().isEmpty());
        assertTrue(result.getWarnings().get(0).contains("High AI + Sudėtinga logika"));
    }

    @Test
    void testInvalidTimeEstimatesException() {
        // Konfliktinis atvejis: M (5.0) < O (10.0)
        Task task = new Task("Integracija", TaskType.INTEGRATION, AiLevel.MEDIUM, 10.0, 5.0, 20.0);

        Exception exception = assertThrows(InvalidTimeEstimatesException.class, () ->
                engine.calculateEstimate(List.of(task), 30.0)
        );

        assertTrue(exception.getMessage().contains("negali būti mažesnis už optimistinį"));
    }

    @Test
    void testTenantDataIsolation() {
        repository.saveProject("AgenturaAlpha", 40.0, List.of(new Task("Modulis A", TaskType.BOILERPLATE, AiLevel.HIGH, 2, 4, 6)));
        repository.saveProject("FreelancerBeta", 65.0, List.of(new Task("Modulis B", TaskType.INTEGRATION, AiLevel.NONE, 5, 8, 12)));

        assertEquals(40.0, repository.getRateForTenant("AgenturaAlpha", "AgenturaAlpha"));
        assertEquals(1, repository.getTasksForTenant("AgenturaAlpha", "AgenturaAlpha").size());

        assertThrows(UnauthorizedTenantAccessException.class, () ->
                repository.getTasksForTenant("AgenturaAlpha", "FreelancerBeta")
        );
        assertThrows(UnauthorizedTenantAccessException.class, () ->
                repository.getRateForTenant("AgenturaAlpha", "FreelancerBeta")
        );
    }
}