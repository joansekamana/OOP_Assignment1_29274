package tams.corporatetaxpayer;

import java.math.BigDecimal;
import java.time.LocalDate;
import tams.abstracts.RegisteredTaxpayer;
import tams.exceptions.ValidationException;

public class CorporateTaxpayer extends RegisteredTaxpayer {
    private String companyRegistrationNo;
    private String legalName;
    private LocalDate incorporationDate;
    private String businessSector;
    private String authorizedRepresentative;
    private BigDecimal annualTurnover;

    public CorporateTaxpayer(String partyId, String firstName, String lastName, String email, String phoneNumber, LocalDate dateOfBirth, String tin, LocalDate registrationDate, String taxpayerStatus, String district, String sector, String taxOffice, String companyRegistrationNo, String legalName, LocalDate incorporationDate, String businessSector, String authorizedRepresentative, BigDecimal annualTurnover) {
        super(partyId, firstName, lastName, email, phoneNumber, dateOfBirth, tin, registrationDate, taxpayerStatus, district, sector, taxOffice);
        this.companyRegistrationNo = companyRegistrationNo;
        this.legalName = legalName;
        this.incorporationDate = incorporationDate;
        this.businessSector = businessSector;
        this.authorizedRepresentative = authorizedRepresentative;
        this.annualTurnover = annualTurnover;
    }

    public String getCompanyRegistrationNo() {
        return companyRegistrationNo;
    }

    @Override
    public BigDecimal getAnnualTurnover() {
        return annualTurnover;
    }

    @Override
    public String getPartyType() {
        return "CORPORATE TAXPAYER";
    }

    @Override
    public String getDisplayName() {
        return legalName;
    }

    @Override
    public void validate() throws ValidationException {
        super.validate();
        if (companyRegistrationNo == null || companyRegistrationNo.length() < 5 || companyRegistrationNo.length() > 30) {
            throw new ValidationException("Company registration number must be 5-30 characters");
        }
        if (legalName == null || legalName.length() < 3 || legalName.length() > 120) {
            throw new ValidationException("Legal name must be 3-120 characters");
        }
        if (incorporationDate == null || !incorporationDate.isBefore(getRegistrationDate())) {
            throw new ValidationException("Incorporation date must precede registration date");
        }
        if (!getDateOfBirth().isBefore(getRegistrationDate())) {
            throw new ValidationException("Birth date must precede registration date");
        }
        if (businessSector == null || authorizedRepresentative == null) {
            throw new ValidationException("Business sector and representative are required");
        }
        if (annualTurnover == null || annualTurnover.signum() < 0) {
            throw new ValidationException("Turnover cannot be negative");
        }
    }

    @Override
    public void printDetails() {
        super.printDetails();
        System.out.println("Company no    : " + companyRegistrationNo);
        System.out.println("Legal name    : " + legalName);
        System.out.println("Incorporated  : " + incorporationDate);
        System.out.println("Sector        : " + businessSector);
        System.out.println("Representative: " + authorizedRepresentative);
        System.out.println("Turnover      : " + annualTurnover);
    }

    @Override
    public String getSummary() {
        return "CORPORATE | TIN " + getTin() + " | " + legalName + " | " + getTaxpayerStatus();
    }
}