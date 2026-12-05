package com.bancoj.banking.exception;

import java.util.UUID;

public class AccountBlockedException extends RuntimeException {
	public AccountBlockedException(UUID accountId) {
		super("Account is blocked and cannot be transacted: " + accountId);
	}
}
