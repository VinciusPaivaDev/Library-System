package br.com.librarysystem.exceptions;

public class SearchFailedException extends RuntimeException {

    public SearchFailedException(String message) {
        super(message);
    }

    public SearchFailedException(String message, Throwable cause) {
        super(message, cause);
    }
}
