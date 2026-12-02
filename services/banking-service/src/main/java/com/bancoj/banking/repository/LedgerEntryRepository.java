package com.bancoj.banking.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.repository.Repository;
import com.bancoj.banking.domain.LedgerEntry;

public interface LedgerEntryRepository extends Repository<LedgerEntry, UUID> {
	LedgerEntry save(LedgerEntry entry);
	LedgerEntry saveAndFlush(LedgerEntry entry);
	Optional<LedgerEntry> findById(UUID id);
	List<LedgerEntry> findByAccountIdOrderByCreatedAtDescIdDesc(UUID accountId);
	long countByAccountId(UUID accountId);
}
