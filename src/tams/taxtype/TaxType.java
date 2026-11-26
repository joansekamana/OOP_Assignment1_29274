package tams.taxtype;

import java.math.BigDecimal;
import tams.exceptions.ValidationException;
import tams.interfaces.Identifiable;
import tams.interfaces.Validatable;

public class TaxType implements Identifiable, Validatable {
    private String taxTypeId;
    private String taxCode;
    private String taxName;
    private BigDecimal rate;
    private String filingFrequency;
    private boolean active;

    public TaxType(String taxTypeId, String taxCode, String taxName, BigDecimal rate, String filingFrequency, boolean active) {
        this.taxTypeId = taxTypeId;
        this.taxCode = taxCode;
        this.taxName = taxName;
        this.rate = rate;
        this.filingFrequency = filingFrequency;
        this.active = active;
    }

    public String getTaxCode() {
        return taxCode;
    }

    public BigDecimal getRate() {
        return rate;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    public String getId() {
        return taxTypeId;
    }

    @Override
    public String getDisplayName() {
        return taxName;
    }

    @Override
    public boolean isActive() {
        return active;
    }

    @Override
    public void validate() throws ValidationException {
        if (taxTypeId == null || taxTypeId.length() < 3 || taxCode == null || taxCode.length() < 2) {
            throw new ValidationException("Tax type ID and tax code are required");
        }
        if (taxName == null || taxName.length() < 3) {
            throw new ValidationException("Tax name must be at least 3 characters");
        }
        if (rate == null || rate.signum() < 0 || rate.compareTo(new BigDecimal("100")) > 0) {
            throw new ValidationException("Rate must be between 0 and 100");
        }
        if (!"MONTHLY".equals(filingFrequency) && !"QUARTERLY".equals(filingFrequency) && !"ANNUAL".equals(filingFrequency)) {
            throw new ValidationException("Filing frequency must be MONTHLY, QUARTERLY or ANNUAL");
        }
    }

    @Override
    public void printDetails() {
        System.out.println("Tax type ID   : " + taxTypeId);
        System.out.println("Tax code      : " + taxCode);
        System.out.println("Tax name      : " + taxName);
        System.out.println("Rate (%)      : " + rate);
        System.out.println("Frequency     : " + filingFrequency);
        System.out.println("Active        : " + active);
    }

    @Override
    public String getSummary() {
        return "TAXTYPE | " + taxTypeId + " | " + taxCode + " | " + taxName + " | " + rate + "% | " + filingFrequency;
    }
}