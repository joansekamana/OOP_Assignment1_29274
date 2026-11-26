package tams.individualtaxpayer;

import java.math.BigDecimal;
import java.time.LocalDate;
import tams.abstracts.RegisteredTaxpayer;
import tams.exceptions.ValidationException;

public class IndividualTaxpayer extends RegisteredTaxpayer {
    private String nationalId;
    private String occupation;
    private String businessName;
    private LocalDate businessStartDate;
    private BigDecimal annualTurnover;
    private boolean resident;

    public IndividualTaxpayer(String partyId, String firstName, String lastName, String email, String phoneNumber, LocalDate dateOfBirth, String tin, LocalDate registrationDate, String taxpayerStatus, String district, String sector, String taxOffice, String nationalId, String occupation, String businessName, LocalDate businessStartDate, BigDecimal annualTurnover, boolean resident) {
        super(partyId, firstName, lastName, email, phoneNumber, dateOfBirth, tin, registrationDate, taxpayerStatus, district, sector, taxOffice);
        this.nationalId = nationalId;
        this.occupation = occupation;
        this.businessName = businessName;
        this.businessStartDate = businessStartDate;
        this.annualTurnover = annualTurnover;
        this.resident = resident;
    }

    public String getNationalId() {
        return nationalId;
    }

    @Override
    public BigDecimal getAnnualTurnover() {
        return annualTurnover;
    }

    @Override
    public String getPartyType() {
        return "INDIVIDUAL TAXPAYER";
    }

    @Override
    public String getDisplayName() {
        return super.getDisplayName() + " (" + businessName + ")";
    }

    @Override
    public void validate() throws ValidationException {
        super.validate();
        if (!digits(nationalId, 16)) {
            throw new ValidationException("National ID must be exactly 16 digits");
        }
        if (occupation == null || businessName == null) {
            throw new ValidationException("Occupation and business name are required");
        }
        if (!getDateOfBirth().isBefore(getRegistrationDate())) {
            throw new ValidationException("Birth date must precede registration date");
        }
        if (businessStartDate == null || !businessStartDate.isBefore(getRegistrationDate())) {
            throw new ValidationException("Business start date must precede registration date");
        }
        if (annualTurnover == null || annualTurnover.signum() < 0) {
            throw new ValidationException("Turnover cannot be negative");
        }
    }

    @Override
    public void printDetails() {
        super.printDetails();
        System.out.println("National ID   : " + nationalId);
        System.out.println("Occupation    : " + occupation);
        System.out.println("Business name : " + businessName);
        System.out.println("Business start: " + businessStartDate);
        System.out.println("Turnover      : " + annualTurnover);
        System.out.println("Resident      : " + resident);
    }

    @Override
    public String getSummary() {
        return "INDIVIDUAL | TIN " + getTin() + " | " + getDisplayName() + " | " + getTaxpayerStatus();
    }
}