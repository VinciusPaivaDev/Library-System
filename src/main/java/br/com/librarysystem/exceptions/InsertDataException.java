package br.com.librarysystem.exceptions;

public class InsertDataException extends RuntimeException {

    public InsertDataException(String message) {
        super(message);
    }

    public InsertDataException(String message, Throwable cause) {
        super(message, cause);
    }
}
