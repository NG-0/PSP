package com.aipert;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

class TenantProjectRepository {
    private final Map<String, List<Task>> tenantProjects = new HashMap<>();
    private final Map<String, Double> tenantRates = new HashMap<>();

    public void saveProject(String tenantId, double hourlyRate, List<Task> tasks) {
        tenantProjects.put(tenantId, tasks);
        tenantRates.put(tenantId, hourlyRate);
    }

    public List<Task> getTasksForTenant(String requesterTenantId, String targetTenantId) {
        if (!requesterTenantId.equals(targetTenantId)) {
            throw new UnauthorizedTenantAccessException("Klaida: Klientas '" + requesterTenantId + "' neturi teisių pasiekti kliento '" + targetTenantId + "' duomenų!");
        }
        return tenantProjects.get(targetTenantId);
    }

    public double getRateForTenant(String requesterTenantId, String targetTenantId) {
        if (!requesterTenantId.equals(targetTenantId)) {
            throw new UnauthorizedTenantAccessException("Klaida: Prieiga nesankcionuota tarp skirtingų klientų.");
        }
        return tenantRates.getOrDefault(targetTenantId, 40.0);
    }
}