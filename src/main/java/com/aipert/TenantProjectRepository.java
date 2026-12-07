package com.aipert;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

class TenantProjectRepository {
    private final TenantAccessGuard accessGuard;
    private final Map<String, List<Task>> tenantProjects = new ConcurrentHashMap<>();
    private final Map<String, Double> tenantRates = new ConcurrentHashMap<>();
    private final Map<String, TenantConfig> tenantConfigs = new ConcurrentHashMap<>();

    public TenantProjectRepository(TenantAccessGuard accessGuard, TenantConfig defaultConfig) {
        this.accessGuard = accessGuard;

        tenantProjects.put("AgenturaAlpha", List.of(
                new Task("UI Prisijungimo forma", TaskType.BOILERPLATE, AiLevel.HIGH, 2.0, 4.0, 6.0),
                new Task("Mokėjimų API integracija", TaskType.LOGIC, AiLevel.HIGH, 10.0, 20.0, 30.0)
        ));
        tenantRates.put("AgenturaAlpha", 40.0);
        tenantConfigs.put("AgenturaAlpha", defaultConfig);

        tenantProjects.put("FreelancerBeta", List.of(
                new Task("Duomenų bazės migracija", TaskType.INTEGRATION, AiLevel.NONE, 5.0, 8.0, 12.0)
        ));
        tenantRates.put("FreelancerBeta", 65.0);
        tenantConfigs.put("FreelancerBeta", new TenantConfig(1.10, 1.20));
    }

    public void saveProject(AuthContext auth, String targetTenantId, double hourlyRate, TenantConfig config, List<Task> tasks) {
        accessGuard.checkWrite(auth, targetTenantId);
        tenantProjects.put(targetTenantId, List.copyOf(tasks));
        tenantRates.put(targetTenantId, hourlyRate);
        tenantConfigs.put(targetTenantId, config);
    }

    public void updateConfig(AuthContext auth, String targetTenantId, TenantConfig config) {
        accessGuard.checkWrite(auth, targetTenantId);
        tenantConfigs.put(targetTenantId, config);
    }

    public List<Task> getTasksForTenant(AuthContext auth, String targetTenantId) {
        accessGuard.checkRead(auth, targetTenantId);
        return tenantProjects.getOrDefault(targetTenantId, List.of());
    }

    public double getRateForTenant(AuthContext auth, String targetTenantId) {
        accessGuard.checkRead(auth, targetTenantId);
        return tenantRates.getOrDefault(targetTenantId, 40.0);
    }

    public TenantConfig getConfigForTenant(AuthContext auth, String targetTenantId) {
        accessGuard.checkRead(auth, targetTenantId);
        return tenantConfigs.getOrDefault(targetTenantId, new TenantConfig(1.15, 1.30));
    }
}