package tams.taxassessment;

import java.math.BigDecimal;
import java.time.LocalDate;
import tams.exceptions.ValidationException;
import tams.interfaces.Identifiable;
import tams.interfaces.Validatable;
import tams.taxdeclaration.TaxDeclaration;

public class TaxAssessment implements Identifiable, Validatable {
    private String assessmentId;
    private TaxDeclaration declaration;
    private BigDecimal assessedTax;
    private BigDecimal adjustmentAmount;
    private LocalDate assessmentDate;
    private String status;

    public TaxAssessment(String assessmentId, TaxDeclaration declaration, BigDecimal assessedTax, BigDecimal adjustmentAmount, LocalDate assessmentDate, String status) {
        this.assessmentId = assessmentId;
        this.declaration = declaration;
        this.assessedTax = assessedTax;
        this.adjustmentAmount = adjustmentAmount;
        this.assessmentDate = assessmentDate;
        this.status = status;
    }

    public TaxDeclaration getDeclaration() {
        return declaration;
    }

    public BigDecimal getAssessedTax() {
        return assessedTax;
    }

    public void setAdjustmentAmount(BigDecimal adjustmentAmount) {
        this.adjustmentAmount = adjustmentAmount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public BigDecimal getTotal() {
        return assessedTax.add(adjustmentAmount);
    }

    @Override
    public String getId() {
        return assessmentId;
    }

    @Override
    public String getDisplayName() {
        return "Assessment " + assessmentId;
    }

    @Override
    public boolean isActive() {
        return !"CANCELLED".equals(status);
    }

    @Override
    public void validate() throws ValidationException {
        if (assessmentId == null || assessmentId.length() < 3) {
            throw new ValidationException("Assessment ID must be at least 3 characters");
        }
        if (declaration == null || "REJECTED".equals(declaration.getStatus())) {
            throw new ValidationException("A valid, non-rejected declaration is required");
        }
        if (assessedTax.signum() < 0) {
            throw new ValidationException("Assessed tax cannot be negative");
        }
        if (getTotal().signum() < 0) {
            throw new ValidationException("Assessment total cannot be negative");
        }
        if (assessmentDate.isAfter(LocalDate.now())) {
            throw new ValidationException("Assessment date cannot be in the future");
        }
        if (!"DRAFT".equals(status) && !"CONFIRMED".equals(status) && !"CANCELLED".equals(status)) {
            throw new ValidationException("Status must be DRAFT, CONFIRMED or CANCELLED");
        }
    }

    @Override
    public void printDetails() {
        System.out.println("Assessment ID : " + assessmentId);
        System.out.println("Declaration   : " + declaration.getId());
        System.out.println("Assessed tax  : " + assessedTax);
        System.out.println("Adjustment    : " + adjustmentAmount);
        System.out.println("Date          : " + assessmentDate);
        System.out.println("Status        : " + status);
    }

    @Override
    public String getSummary() {
        return "ASSESSMENT | " + assessmentId + " | " + declaration.getId() + " | total " + getTotal() + " | " + status;
    }
}