package tams.exceptions;

public class InvalidTaxPeriodException extends RuntimeException {
    public InvalidTaxPeriodException(String message) {
        super(message);
    }
}