package tams.taxobligation;

import java.time.LocalDate;
import tams.abstracts.RegisteredTaxpayer;
import tams.exceptions.InvalidTaxPeriodException;
import tams.exceptions.ValidationException;
import tams.interfaces.Identifiable;
import tams.interfaces.Validatable;
import tams.taxtype.TaxType;

public class TaxObligation implements Identifiable, Validatable {
    private String obligationId;
    private RegisteredTaxpayer taxpayer;
    private TaxType taxType;
    private LocalDate periodStart;
    private LocalDate periodEnd;
    private LocalDate dueDate;

    public TaxObligation(String obligationId, RegisteredTaxpayer taxpayer, TaxType taxType, LocalDate periodStart, LocalDate periodEnd, LocalDate dueDate) {
        this.obligationId = obligationId;
        this.taxpayer = taxpayer;
        this.taxType = taxType;
        this.periodStart = periodStart;
        this.periodEnd = periodEnd;
        this.dueDate = dueDate;
    }

    public RegisteredTaxpayer getTaxpayer() {
        return taxpayer;
    }

    public TaxType getTaxType() {
        return taxType;
    }

    public LocalDate getPeriodStart() {
        return periodStart;
    }

    public LocalDate getPeriodEnd() {
        return periodEnd;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    @Override
    public String getId() {
        return obligationId;
    }

    @Override
    public String getDisplayName() {
        return taxpayer.getDisplayName() + " / " + taxType.getDisplayName();
    }

    @Override
    public boolean isActive() {
        return true;
    }

    @Override
    public void validate() throws ValidationException {
        if (obligationId == null || obligationId.length() < 3) {
            throw new ValidationException("Obligation ID must be at least 3 characters");
        }
        if (taxpayer == null || !taxpayer.isActive()) {
            throw new ValidationException("Taxpayer must be registered and active");
        }
        if (taxType == null || !taxType.isActive()) {
            throw new ValidationException("Tax type must be active");
        }
        if (periodStart.isAfter(periodEnd)) {
            throw new InvalidTaxPeriodException("Period start must be on or before period end");
        }
        if (dueDate.isBefore(periodEnd)) {
            throw new InvalidTaxPeriodException("Due date cannot precede period end");
        }
    }

    @Override
    public void printDetails() {
        System.out.println("Obligation ID : " + obligationId);
        System.out.println("Taxpayer      : " + taxpayer.getDisplayName());
        System.out.println("Tax type      : " + taxType.getDisplayName());
        System.out.println("Period start  : " + periodStart);
        System.out.println("Period end    : " + periodEnd);
        System.out.println("Due date      : " + dueDate);
    }

    @Override
    public String getSummary() {
        return "OBLIGATION | " + obligationId + " | " + getDisplayName() + " | " + periodStart + " to " + periodEnd + " | due " + dueDate;
    }
}