package tams.taxpayment;

import java.math.BigDecimal;
import java.time.LocalDate;
import tams.exceptions.PrerequisiteMissingException;
import tams.exceptions.ValidationException;
import tams.interfaces.Identifiable;
import tams.interfaces.Validatable;
import tams.taxassessment.TaxAssessment;

public class TaxPayment implements Identifiable, Validatable {
    private String paymentId;
    private TaxAssessment assessment;
    private String paymentReference;
    private BigDecimal amount;
    private LocalDate paymentDate;
    private String paymentMethod;

    public TaxPayment(String paymentId, TaxAssessment assessment, String paymentReference, BigDecimal amount, LocalDate paymentDate, String paymentMethod) {
        this.paymentId = paymentId;
        this.assessment = assessment;
        this.paymentReference = paymentReference;
        this.amount = amount;
        this.paymentDate = paymentDate;
        this.paymentMethod = paymentMethod;
    }

    public TaxAssessment getAssessment() {
        return assessment;
    }

    public String getPaymentReference() {
        return paymentReference;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    @Override
    public String getId() {
        return paymentId;
    }

    @Override
    public String getDisplayName() {
        return "Payment " + paymentReference;
    }

    @Override
    public boolean isActive() {
        return true;
    }

    @Override
    public void validate() throws ValidationException {
        if (paymentId == null || paymentId.length() < 3 || paymentReference == null || paymentReference.length() < 3) {
            throw new ValidationException("Payment ID and reference must be at least 3 characters");
        }
        if (assessment == null || !"CONFIRMED".equals(assessment.getStatus())) {
            throw new PrerequisiteMissingException("Payment requires a CONFIRMED assessment");
        }
        if (amount.signum() <= 0) {
            throw new ValidationException("Payment amount must be greater than zero");
        }
        if (paymentDate.isAfter(LocalDate.now())) {
            throw new ValidationException("Payment date cannot be in the future");
        }
    }

    @Override
    public void printDetails() {
        System.out.println("Payment ID    : " + paymentId);
        System.out.println("Assessment    : " + assessment.getId());
        System.out.println("Reference     : " + paymentReference);
        System.out.println("Amount        : " + amount);
        System.out.println("Date          : " + paymentDate);
        System.out.println("Method        : " + paymentMethod);
    }

    @Override
    public String getSummary() {
        return "PAYMENT | " + paymentId + " | " + paymentReference + " | " + assessment.getId() + " | " + amount + " | " + paymentDate;
    }
}