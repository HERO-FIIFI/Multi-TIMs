package com.multitim.config;

import org.hibernate.EmptyInterceptor;
import org.hibernate.type.StringType;
import org.springframework.stereotype.Component;

import java.io.Serializable;

/**
 * Hibernate interceptor that automatically filters data by tenant_id.
 * Implements row-level security for multi-tenancy.
 */
@Component
public class TenantInterceptor extends EmptyInterceptor {

    @Override
    public String onPrepareStatement(String sql) {
        String tenantId = TenantContext.getCurrentTenant();
        if (tenantId != null && sql.toLowerCase().startsWith("select")) {
            // Inject tenant filter into WHERE clause
            if (sql.toLowerCase().contains(" where ")) {
                sql = sql.replaceFirst("(?i)\\sWHERE\\s", " WHERE " + getTenantCondition(tenantId) + " AND ");
            } else {
                // Find the last table reference and add WHERE clause
                sql = injectTenantCondition(sql, tenantId);
            }
        }
        return sql;
    }

    private String getTenantCondition(String tenantId) {
        return "tenant_id = '" + tenantId + "'";
    }

    private String injectTenantCondition(String sql, String tenantId) {
        // Simple injection for queries without WHERE clause
        int lastFromIndex = sql.toLowerCase().lastIndexOf("from");
        if (lastFromIndex != -1) {
            int afterFrom = sql.indexOf(" ", lastFromIndex + 5);
            if (afterFrom != -1) {
                String tableName = sql.substring(lastFromIndex + 5, afterFrom).trim();
                int wherePos = sql.toLowerCase().indexOf(" where");
                if (wherePos == -1) {
                    return sql + " WHERE " + tableName + ".tenant_id = '" + tenantId + "'";
                }
            }
        }
        return sql;
    }
}
