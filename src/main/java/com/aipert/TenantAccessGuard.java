package com.aipert;

enum Role {
    TENANT_VIEWER,
    TENANT_ADMIN
}

record AuthContext(String userId, String tenantId, Role role) {}

class TenantAccessGuard {
    public void checkRead(AuthContext auth, String targetTenantId) {
        if (auth == null || auth.tenantId() == null || !auth.tenantId().equals(targetTenantId)) {
            throw new UnauthorizedTenantAccessException(
                    "Prieiga uždrausta: naudotojas negali skaityti kliento '" + targetTenantId + "' duomenų."
            );
        }
    }

    public void checkWrite(AuthContext auth, String targetTenantId) {
        checkRead(auth, targetTenantId);
        if (auth.role() != Role.TENANT_ADMIN) {
            throw new UnauthorizedTenantAccessException(
                    "Prieiga uždrausta: rolė '" + auth.role() + "' neturi teisės keisti kliento '" + targetTenantId + "' duomenų."
            );
        }
    }
}