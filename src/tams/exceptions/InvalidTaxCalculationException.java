package tams.exceptions;

public class InvalidTaxCalculationException extends RuntimeException {
    public InvalidTaxCalculationException(String message) {
        super(message);
    }
}