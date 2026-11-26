package tams.taxdeclaration;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import tams.exceptions.InvalidTaxCalculationException;
import tams.exceptions.ValidationException;
import tams.interfaces.Identifiable;
import tams.interfaces.Validatable;
import tams.taxobligation.TaxObligation;

public class TaxDeclaration implements Identifiable, Validatable {
    private String declarationId;
    private TaxObligation obligation;
    private LocalDate filingDate;
    private BigDecimal taxableAmount;
    private BigDecimal declaredTax;
    private String status;

    public TaxDeclaration(String declarationId, TaxObligation obligation, LocalDate filingDate, BigDecimal taxableAmount, BigDecimal declaredTax, String status) {
        this.declarationId = declarationId;
        this.obligation = obligation;
        this.filingDate = filingDate;
        this.taxableAmount = taxableAmount;
        this.declaredTax = declaredTax;
        this.status = status;
    }

    public TaxObligation getObligation() {
        return obligation;
    }

    public LocalDate getFilingDate() {
        return filingDate;
    }

    public BigDecimal getDeclaredTax() {
        return declaredTax;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public BigDecimal getExpectedTax() {
        return taxableAmount.multiply(obligation.getTaxType().getRate()).divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
    }

    @Override
    public String getId() {
        return declarationId;
    }

    @Override
    public String getDisplayName() {
        return "Declaration " + declarationId;
    }

    @Override
    public boolean isActive() {
        return !"REJECTED".equals(status);
    }

    @Override
    public void validate() throws ValidationException {
        if (declarationId == null || declarationId.length() < 3) {
            throw new ValidationException("Declaration ID must be at least 3 characters");
        }
        if (obligation == null) {
            throw new ValidationException("Obligation is required");
        }
        if (filingDate.isAfter(LocalDate.now())) {
            throw new ValidationException("Filing date cannot be in the future");
        }
        if (taxableAmount.signum() < 0 || declaredTax.signum() < 0) {
            throw new ValidationException("Amounts cannot be negative");
        }
        if (declaredTax.subtract(getExpectedTax()).abs().compareTo(new BigDecimal("0.01")) > 0) {
            throw new InvalidTaxCalculationException("Declared tax is wrong. Expected tax is " + getExpectedTax());
        }
    }

    @Override
    public void printDetails() {
        System.out.println("Declaration ID: " + declarationId);
        System.out.println("Obligation    : " + obligation.getId());
        System.out.println("Filing date   : " + filingDate);
        System.out.println("Taxable amount: " + taxableAmount);
        System.out.println("Declared tax  : " + declaredTax);
        System.out.println("Status        : " + status);
    }

    @Override
    public String getSummary() {
        return "DECLARATION | " + declarationId + " | " + obligation.getId() + " | filed " + filingDate + " | tax " + declaredTax + " | " + status;
    }
}