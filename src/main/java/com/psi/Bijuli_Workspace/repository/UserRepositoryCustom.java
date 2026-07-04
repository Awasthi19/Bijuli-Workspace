package com.psi.Bijuli_Workspace.repository;

import java.util.Optional;

public interface UserRepositoryCustom {
    Optional<Object[]> findByUsernameAcrossAllTenants(String username);
}
