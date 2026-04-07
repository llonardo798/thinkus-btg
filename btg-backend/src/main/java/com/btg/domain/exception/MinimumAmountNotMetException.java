package com.btg.domain.exception;

public class MinimumAmountNotMetException extends RuntimeException {
    public MinimumAmountNotMetException(String message) {
        super(message);
    }
}
