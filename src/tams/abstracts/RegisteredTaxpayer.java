package tams.abstracts;

import java.math.BigDecimal;
import java.time.LocalDate;
import tams.exceptions.ValidationException;

public abstract class RegisteredTaxpayer extends TaxParty {
    private String tin;
    private LocalDate registrationDate;
    private String taxpayerStatus;
    private String district;
    private String sector;
    private String taxOffice;

    public RegisteredTaxpayer(String partyId, String firstName, String lastName, String email, String phoneNumber, LocalDate dateOfBirth, String tin, LocalDate registrationDate, String taxpayerStatus, String district, String sector, String taxOffice) {
        super(partyId, firstName, lastName, email, phoneNumber, dateOfBirth);
        this.tin = tin;
        this.registrationDate = registrationDate;
        this.taxpayerStatus = taxpayerStatus;
        this.district = district;
        this.sector = sector;
        this.taxOffice = taxOffice;
    }

    public String getTin() {
        return tin;
    }

    public LocalDate getRegistrationDate() {
        return registrationDate;
    }

    public String getTaxpayerStatus() {
        return taxpayerStatus;
    }

    public void setTaxpayerStatus(String taxpayerStatus) {
        this.taxpayerStatus = taxpayerStatus;
    }

    public void setDistrict(String district) {
        this.district = district;
    }

    public abstract BigDecimal getAnnualTurnover();

    @Override
    public boolean isActive() {
        return "ACTIVE".equals(taxpayerStatus);
    }

    @Override
    public void validate() throws ValidationException {
        super.validate();
        if (!digits(tin, 9)) {
            throw new ValidationException("TIN must be exactly 9 digits");
        }
        if (registrationDate == null || registrationDate.isAfter(LocalDate.now())) {
            throw new ValidationException("Invalid registration date");
        }
        if (!"ACTIVE".equals(taxpayerStatus) && !"SUSPENDED".equals(taxpayerStatus) && !"CLOSED".equals(taxpayerStatus)) {
            throw new ValidationException("Status must be ACTIVE, SUSPENDED or CLOSED");
        }
        if (district == null || sector == null || taxOffice == null) {
            throw new ValidationException("District, sector and tax office are required");
        }
    }

    @Override
    public void printDetails() {
        super.printDetails();
        System.out.println("TIN           : " + tin);
        System.out.println("Registered    : " + registrationDate);
        System.out.println("Status        : " + taxpayerStatus);
        System.out.println("District      : " + district);
        System.out.println("Sector        : " + sector);
        System.out.println("Tax office    : " + taxOffice);
    }
}