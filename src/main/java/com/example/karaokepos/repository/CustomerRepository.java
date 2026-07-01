package com.example.karaokepos.repository;

import com.example.karaokepos.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    Optional<Customer> findByUserId(Long userId);
    boolean existsByPhone(String phone);
    boolean existsByEmail(String email);
}
