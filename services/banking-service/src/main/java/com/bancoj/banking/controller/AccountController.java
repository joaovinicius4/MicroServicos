package com.bancoj.banking.controller;

import java.util.List;
import java.util.UUID;

import com.bancoj.banking.domain.LedgerEntry;
import com.bancoj.banking.dto.DepositRequest;
import com.bancoj.banking.dto.LedgerEntryResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bancoj.banking.domain.Account;
import com.bancoj.banking.dto.AccountResponse;
import com.bancoj.banking.dto.CreateAccountRequest;
import com.bancoj.banking.service.AccountService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/accounts")
public class AccountController {
	private final AccountService accountService;

	public AccountController(AccountService accountService) {
		this.accountService = accountService;
	}

	@PostMapping
	public ResponseEntity<AccountResponse> openAccount(@Valid @RequestBody CreateAccountRequest request) {
		Account account = accountService.openAccount(request.holderName());
		AccountResponse response = AccountResponse.from(account);
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}
	
	@GetMapping("/{id}")
	public ResponseEntity<AccountResponse> getAccount(@PathVariable("id") UUID id) {
		Account account = accountService.getAccount(id);
		AccountResponse response = AccountResponse.from(account);
		return ResponseEntity.ok(response);
	}

	@PostMapping("/{id}/deposits")
	public ResponseEntity<LedgerEntryResponse> deposit(@PathVariable("id") UUID id, @Valid @RequestBody DepositRequest request) {
		LedgerEntry entry = accountService.deposit(id, request.amount(), request.description());
		LedgerEntryResponse response = LedgerEntryResponse.from(id, entry);
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	@GetMapping("/{id}/statement")
	public ResponseEntity<List<LedgerEntryResponse>>  getStatement(@PathVariable("id") UUID id){
		List<LedgerEntry> entries = accountService.getStatement(id);
		List<LedgerEntryResponse> response = entries.stream()
				.map(entry -> LedgerEntryResponse.from(id, entry))
				.toList();
		return ResponseEntity.status(HttpStatus.OK).body(response);
	}
}
