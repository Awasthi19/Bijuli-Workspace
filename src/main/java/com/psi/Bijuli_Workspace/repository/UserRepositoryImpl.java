package com.psi.Bijuli_Workspace.repository;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.psi.Bijuli_Workspace.config.TenantProperties;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;

@Repository
public class UserRepositoryImpl implements UserRepositoryCustom {

    @PersistenceContext
    private EntityManager entityManager;

    @Autowired
    private TenantProperties tenantProperties;

    @Override
    public Optional<Object[]> findByUsernameAcrossAllTenants(String username) {
        if (tenantProperties.getSchemas().isEmpty()) {
            return Optional.empty();
        }

        StringBuilder sql = new StringBuilder();
        for (int i = 0; i < tenantProperties.getSchemas().size(); i++) {
            String schema = tenantProperties.getSchemas().get(i);
            if (i > 0) {
                sql.append(" UNION ALL ");
            }
            sql.append("SELECT username, password, title, photo, branch_id FROM ")
                    .append(schema)
                    .append(".users WHERE username = :username");
        }

        sql.append(" LIMIT 1");

        Query query = entityManager.createNativeQuery(sql.toString());
        query.setParameter("username", username);

        @SuppressWarnings("unchecked")
        java.util.List<Object[]> result = query.getResultList();
        return result.isEmpty() ? Optional.empty() : Optional.ofNullable(result.get(0));
    }
}
