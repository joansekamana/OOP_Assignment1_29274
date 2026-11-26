package tams.interfaces;

import tams.exceptions.ValidationException;

public interface Validatable {
    void validate() throws ValidationException;
    void printDetails();
    String getSummary();
}