package ca.hautlesbas.exception;

class ValidationException extends RuntimeException {
    public ValidationException(String message) {
        super(message);
    }
}
