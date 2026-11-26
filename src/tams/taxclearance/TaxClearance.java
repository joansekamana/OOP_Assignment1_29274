package tams.taxclearance;

import java.time.LocalDate;
import tams.abstracts.RegisteredTaxpayer;
import tams.exceptions.UnauthorizedApprovalException;
import tams.exceptions.ValidationException;
import tams.interfaces.Identifiable;
import tams.interfaces.Validatable;
import tams.revenueofficer.RevenueOfficer;

public class TaxClearance implements Identifiable, Validatable {
    private String clearanceId;
    private RegisteredTaxpayer taxpayer;
    private LocalDate requestDate;
    private LocalDate expiryDate;
    private String status;
    private RevenueOfficer approvedBy;

    public TaxClearance(String clearanceId, RegisteredTaxpayer taxpayer, LocalDate requestDate, LocalDate expiryDate, String status, RevenueOfficer approvedBy) {
        this.clearanceId = clearanceId;
        this.taxpayer = taxpayer;
        this.requestDate = requestDate;
        this.expiryDate = expiryDate;
        this.status = status;
        this.approvedBy = approvedBy;
    }

    @Override
    public String getId() {
        return clearanceId;
    }

    @Override
    public String getDisplayName() {
        return "Clearance " + clearanceId;
    }

    @Override
    public boolean isActive() {
        return "APPROVED".equals(status) && expiryDate.isAfter(LocalDate.now());
    }

    @Override
    public void validate() throws ValidationException {
        if (clearanceId == null || clearanceId.length() < 3) {
            throw new ValidationException("Clearance ID must be at least 3 characters");
        }
        if (taxpayer == null || !taxpayer.isActive()) {
            throw new ValidationException("Taxpayer must be active");
        }
        if (!expiryDate.isAfter(requestDate)) {
            throw new ValidationException("Expiry date must be after request date");
        }
        if (requestDate.isAfter(LocalDate.now())) {
            throw new ValidationException("Request date cannot be in the future");
        }
        if (approvedBy == null || !approvedBy.isActive()) {
            throw new UnauthorizedApprovalException("An active officer must approve the clearance");
        }
    }

    @Override
    public void printDetails() {
        System.out.println("Clearance ID  : " + clearanceId);
        System.out.println("Taxpayer      : " + taxpayer.getDisplayName());
        System.out.println("Request date  : " + requestDate);
        System.out.println("Expiry date   : " + expiryDate);
        System.out.println("Status        : " + status);
        System.out.println("Approved by   : " + approvedBy.getDisplayName());
    }

    @Override
    public String getSummary() {
        return "CLEARANCE | " + clearanceId + " | " + taxpayer.getDisplayName() + " | " + status + " | expires " + expiryDate;
    }
}