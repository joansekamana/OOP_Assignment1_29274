package tams.taxrefund;

import java.math.BigDecimal;
import java.time.LocalDate;
import tams.abstracts.RegisteredTaxpayer;
import tams.exceptions.ValidationException;
import tams.interfaces.Identifiable;
import tams.interfaces.Validatable;
import tams.taxassessment.TaxAssessment;

public class TaxRefund implements Identifiable, Validatable {
    private String refundId;
    private RegisteredTaxpayer taxpayer;
    private TaxAssessment assessment;
    private BigDecimal requestedAmount;
    private LocalDate requestDate;
    private String status;

    public TaxRefund(String refundId, RegisteredTaxpayer taxpayer, TaxAssessment assessment, BigDecimal requestedAmount, LocalDate requestDate, String status) {
        this.refundId = refundId;
        this.taxpayer = taxpayer;
        this.assessment = assessment;
        this.requestedAmount = requestedAmount;
        this.requestDate = requestDate;
        this.status = status;
    }

    public TaxAssessment getAssessment() {
        return assessment;
    }

    public BigDecimal getRequestedAmount() {
        return requestedAmount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String getId() {
        return refundId;
    }

    @Override
    public String getDisplayName() {
        return "Refund " + refundId;
    }

    @Override
    public boolean isActive() {
        return "PENDING".equals(status);
    }

    @Override
    public void validate() throws ValidationException {
        if (refundId == null || refundId.length() < 3) {
            throw new ValidationException("Refund ID must be at least 3 characters");
        }
        if (taxpayer == null || assessment == null) {
            throw new ValidationException("Taxpayer and assessment are required");
        }
        if (requestedAmount.signum() <= 0) {
            throw new ValidationException("Requested amount must be greater than zero");
        }
        if (requestDate.isAfter(LocalDate.now())) {
            throw new ValidationException("Request date cannot be in the future");
        }
    }

    @Override
    public void printDetails() {
        System.out.println("Refund ID     : " + refundId);
        System.out.println("Taxpayer      : " + taxpayer.getDisplayName());
        System.out.println("Assessment    : " + assessment.getId());
        System.out.println("Requested     : " + requestedAmount);
        System.out.println("Request date  : " + requestDate);
        System.out.println("Status        : " + status);
    }

    @Override
    public String getSummary() {
        return "REFUND | " + refundId + " | " + assessment.getId() + " | " + requestedAmount + " | " + status;
    }
}