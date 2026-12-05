package com.bancoj.banking.exception;

public class InvalidMonetaryAmountException extends RuntimeException {
	public InvalidMonetaryAmountException(String message) {
		super(message);
	}
}
