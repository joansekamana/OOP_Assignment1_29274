package tams.penalty;

import java.math.BigDecimal;
import java.math.RoundingMode;
import tams.exceptions.InvalidTaxCalculationException;
import tams.exceptions.ValidationException;
import tams.interfaces.Identifiable;
import tams.interfaces.Validatable;
import tams.taxobligation.TaxObligation;

public class Penalty implements Identifiable, Validatable {
    private String penaltyId;
    private TaxObligation obligation;
    private String penaltyType;
    private BigDecimal baseAmount;
    private BigDecimal penaltyRate;
    private BigDecimal penaltyAmount;

    public Penalty(String penaltyId, TaxObligation obligation, String penaltyType, BigDecimal baseAmount, BigDecimal penaltyRate, BigDecimal penaltyAmount) {
        this.penaltyId = penaltyId;
        this.obligation = obligation;
        this.penaltyType = penaltyType;
        this.baseAmount = baseAmount;
        this.penaltyRate = penaltyRate;
        this.penaltyAmount = penaltyAmount;
    }

    public TaxObligation getObligation() {
        return obligation;
    }

    public String getPenaltyType() {
        return penaltyType;
    }

    public BigDecimal getPenaltyAmount() {
        return penaltyAmount;
    }

    @Override
    public String getId() {
        return penaltyId;
    }

    @Override
    public String getDisplayName() {
        return "Penalty " + penaltyId;
    }

    @Override
    public boolean isActive() {
        return true;
    }

    @Override
    public void validate() throws ValidationException {
        if (penaltyId == null || penaltyId.length() < 3) {
            throw new ValidationException("Penalty ID must be at least 3 characters");
        }
        if (obligation == null) {
            throw new ValidationException("Obligation is required");
        }
        if (baseAmount.signum() < 0) {
            throw new ValidationException("Base amount cannot be negative");
        }
        BigDecimal expected = baseAmount.multiply(penaltyRate).divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
        if (expected.compareTo(penaltyAmount) != 0) {
            throw new InvalidTaxCalculationException("Penalty amount should be " + expected);
        }
    }

    @Override
    public void printDetails() {
        System.out.println("Penalty ID    : " + penaltyId);
        System.out.println("Obligation    : " + obligation.getId());
        System.out.println("Type          : " + penaltyType);
        System.out.println("Base amount   : " + baseAmount);
        System.out.println("Rate (%)      : " + penaltyRate);
        System.out.println("Penalty amount: " + penaltyAmount);
    }

    @Override
    public String getSummary() {
        return "PENALTY | " + penaltyId + " | " + obligation.getId() + " | " + penaltyType + " | " + penaltyAmount;
    }
}