package org.delcom.ifs25045proyekpbo2026springboot.domain.repository;

import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.User;

import java.util.Optional;

/**
 * Port penyimpanan pengguna.
 */
public interface IUserRepository extends IRepository<User, Integer> {
    Optional<User> findByUsername(String username);

    User saveNew(String username, String passwordHash, String fullName, org.delcom.ifs25045proyekpbo2026springboot.domain.entity.Role role);
}
