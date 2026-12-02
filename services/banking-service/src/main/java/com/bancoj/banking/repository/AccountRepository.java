package com.bancoj.banking.repository;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import com.bancoj.banking.domain.Account;

public interface AccountRepository extends JpaRepository<Account, UUID> {
	Optional<Account> findByAccountNumber(String accountNumber);
	boolean existsByAccountNumber(String accountNumber);
}
