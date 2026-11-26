package tams.abstracts;

import java.time.LocalDate;
import tams.exceptions.ValidationException;
import tams.interfaces.Identifiable;
import tams.interfaces.Validatable;

public abstract class TaxParty implements Identifiable, Validatable {
    private String partyId;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private LocalDate dateOfBirth;

    public TaxParty(String partyId, String firstName, String lastName, String email, String phoneNumber, LocalDate dateOfBirth) {
        this.partyId = partyId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.dateOfBirth = dateOfBirth;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public abstract String getPartyType();

    protected static boolean digits(String s, int len) {
        if (s == null || s.length() != len) {
            return false;
        }
        for (int i = 0; i < s.length(); i++) {
            if (s.charAt(i) < '0' || s.charAt(i) > '9') {
                return false;
            }
        }
        return true;
    }

    @Override
    public String getId() {
        return partyId;
    }

    @Override
    public String getDisplayName() {
        return firstName + " " + lastName;
    }

    @Override
    public boolean isActive() {
        return true;
    }

    @Override
    public void validate() throws ValidationException {
        if (partyId == null || partyId.length() < 4 || partyId.length() > 30) {
            throw new ValidationException("Party ID must be 4-30 characters");
        }
        if (firstName == null || firstName.length() < 2 || firstName.length() > 60) {
            throw new ValidationException("First name must be 2-60 characters");
        }
        if (lastName == null || lastName.length() < 2 || lastName.length() > 60) {
            throw new ValidationException("Last name must be 2-60 characters");
        }
        if (email == null || email.indexOf('@') < 1 || email.length() > 120) {
            throw new ValidationException("Invalid email");
        }
        if (phoneNumber == null || phoneNumber.length() < 10) {
            throw new ValidationException("Invalid phone number");
        }
        if (dateOfBirth == null || dateOfBirth.isAfter(LocalDate.now())) {
            throw new ValidationException("Invalid date of birth");
        }
    }

    @Override
    public void printDetails() {
        System.out.println("Party ID      : " + partyId);
        System.out.println("First name    : " + firstName);
        System.out.println("Last name     : " + lastName);
        System.out.println("Email         : " + email);
        System.out.println("Phone         : " + phoneNumber);
        System.out.println("Date of birth : " + dateOfBirth);
    }

    @Override
    public String getSummary() {
        return partyId + " | " + getDisplayName() + " | " + email;
    }
}