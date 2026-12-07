package com.aipert;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AiPertCalculationEngineTest {

    private AiPertCalculationEngine engine;
    private TenantProjectRepository repository;
    private TenantConfig defaultConfig;

    private AuthContext alphaViewer;
    private AuthContext alphaAdmin;
    private AuthContext betaAdmin;

    @BeforeEach
    void setUp() {
        defaultConfig = new TenantConfig(1.15, 1.30);
        engine = new AiPertCalculationEngine(new CoefficientConfig());
        repository = new TenantProjectRepository(new TenantAccessGuard(), defaultConfig);

        alphaViewer = new AuthContext("user-1", "AgenturaAlpha", Role.TENANT_VIEWER);
        alphaAdmin = new AuthContext("admin-1", "AgenturaAlpha", Role.TENANT_ADMIN);
        betaAdmin = new AuthContext("admin-2", "FreelancerBeta", Role.TENANT_ADMIN);
    }

    @Test
    void testNormalCase() {
        Task task = new Task("CRUD modulio kūrimas", TaskType.BOILERPLATE, AiLevel.HIGH, 2.0, 4.0, 6.0);
        EstimationResult result = engine.calculateEstimate(List.of(task), 40.0, defaultConfig);

        assertEquals(1.9, result.getTotalDurationHours(), 0.01);
        assertEquals(0.9, result.getStandardDeviation(), 0.01);
        assertEquals(76.0, result.getAggressivePrice(), 0.01);
        assertEquals(87.4, result.getStandardPrice(), 0.01);
        assertEquals(98.8, result.getSafePrice(), 0.01);
    }

    @Test
    void testEdgeCaseHighRiskLogic() {
        Task task = new Task("Algoritmo realizacija", TaskType.LOGIC, AiLevel.HIGH, 10.0, 20.0, 30.0);
        EstimationResult result = engine.calculateEstimate(List.of(task), 50.0, defaultConfig);

        assertEquals(19.5, result.getTotalDurationHours(), 0.01);
        assertEquals(5.33, result.getStandardDeviation(), 0.01);
        assertFalse(result.getWarnings().isEmpty());
        assertTrue(result.getWarnings().get(0).contains("High AI + Sudėtinga logika"));
    }

    @Test
    void testInvalidTimeEstimatesException() {
        Task task = new Task("Integracija", TaskType.INTEGRATION, AiLevel.MEDIUM, 10.0, 5.0, 20.0);

        Exception exception = assertThrows(InvalidTimeEstimatesException.class, () ->
                engine.calculateEstimate(List.of(task), 30.0, defaultConfig)
        );

        assertTrue(exception.getMessage().contains("negali būti mažesnis už optimistinį"));
    }

    @Test
    void testAgenticAiLevelEstimate() {
        Task task = new Task("Agentinė užduotis", TaskType.BOILERPLATE, AiLevel.AGENTIC, 10.0, 10.0, 10.0);
        EstimationResult result = engine.calculateEstimate(List.of(task), 40.0, defaultConfig);

        assertEquals(3.33, result.getTotalDurationHours(), 0.01);
        assertEquals(133.33, result.getAggressivePrice(), 0.05);
        assertEquals(153.33, result.getStandardPrice(), 0.05);
        assertEquals(173.33, result.getSafePrice(), 0.05);
    }

    @Test
    void testTenantDataIsolationAndRbac() {
        repository.saveProject(alphaAdmin, "AgenturaAlpha", 40.0, defaultConfig,
                List.of(new Task("Modulis A", TaskType.BOILERPLATE, AiLevel.HIGH, 2, 4, 6)));
        repository.saveProject(betaAdmin, "FreelancerBeta", 65.0, new TenantConfig(1.10, 1.20),
                List.of(new Task("Modulis B", TaskType.INTEGRATION, AiLevel.NONE, 5, 8, 12)));

        assertEquals(40.0, repository.getRateForTenant(alphaViewer, "AgenturaAlpha"));
        assertEquals(1, repository.getTasksForTenant(alphaViewer, "AgenturaAlpha").size());

        assertThrows(UnauthorizedTenantAccessException.class, () ->
                repository.updateConfig(alphaViewer, "AgenturaAlpha", new TenantConfig(1.25, 1.45))
        );

        assertThrows(UnauthorizedTenantAccessException.class, () ->
                repository.getTasksForTenant(alphaAdmin, "FreelancerBeta")
        );
        assertThrows(UnauthorizedTenantAccessException.class, () ->
                repository.getRateForTenant(alphaAdmin, "FreelancerBeta")
        );
    }

    @Test
    void testSingleTenantConfigChangeIsolatesBehavior() {
        Task task = new Task("Modulis A", TaskType.BOILERPLATE, AiLevel.HIGH, 2, 4, 6);
        repository.saveProject(alphaAdmin, "AgenturaAlpha", 40.0, new TenantConfig(1.15, 1.30), List.of(task));
        repository.saveProject(betaAdmin, "FreelancerBeta", 40.0, new TenantConfig(1.10, 1.20), List.of(task));
        repository.updateConfig(alphaAdmin, "AgenturaAlpha", new TenantConfig(1.50, 2.00));

        EstimationResult alphaResult = engine.calculateEstimate(
                repository.getTasksForTenant(alphaViewer, "AgenturaAlpha"),
                repository.getRateForTenant(alphaViewer, "AgenturaAlpha"),
                repository.getConfigForTenant(alphaViewer, "AgenturaAlpha")
        );

        EstimationResult betaResult = engine.calculateEstimate(
                repository.getTasksForTenant(betaAdmin, "FreelancerBeta"),
                repository.getRateForTenant(betaAdmin, "FreelancerBeta"),
                repository.getConfigForTenant(betaAdmin, "FreelancerBeta")
        );

        assertEquals(114.0, alphaResult.getStandardPrice(), 0.01);
        assertEquals(83.6, betaResult.getStandardPrice(), 0.01);
    }
}