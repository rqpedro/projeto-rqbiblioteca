package com.rafaelqueiroz.rqbiblioteca.exceptions;

public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
