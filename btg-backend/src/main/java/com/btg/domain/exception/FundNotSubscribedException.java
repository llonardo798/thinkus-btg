package com.btg.domain.exception;

public class FundNotSubscribedException extends RuntimeException {
    public FundNotSubscribedException(String message) {
        super(message);
    }
}
