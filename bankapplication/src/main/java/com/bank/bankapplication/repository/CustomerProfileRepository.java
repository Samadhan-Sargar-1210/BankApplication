
package com.bank.bankapplication.repository;

import com.bank.bankapplication.entity.CustomerProfile;
import com.bank.bankapplication.entity.UserRegistration;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CustomerProfileRepository
        extends JpaRepository<CustomerProfile, Long> {

    Optional<CustomerProfile> findByUser(UserRegistration user);

    boolean existsByUser(UserRegistration user);
}
