package com.btg.domain.exception;

public class FundAlreadySubscribedException extends RuntimeException {
    public FundAlreadySubscribedException(String message) {
        super(message);
    }
}
