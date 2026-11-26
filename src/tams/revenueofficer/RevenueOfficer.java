package tams.revenueofficer;

import java.math.BigDecimal;
import java.time.LocalDate;
import tams.abstracts.TaxParty;
import tams.exceptions.ValidationException;

public class RevenueOfficer extends TaxParty {
    private String staffNumber;
    private String department;
    private String role;
    private LocalDate hireDate;
    private BigDecimal approvalLimit;
    private boolean active;

    public RevenueOfficer(String partyId, String firstName, String lastName, String email, String phoneNumber, LocalDate dateOfBirth, String staffNumber, String department, String role, LocalDate hireDate, BigDecimal approvalLimit, boolean active) {
        super(partyId, firstName, lastName, email, phoneNumber, dateOfBirth);
        this.staffNumber = staffNumber;
        this.department = department;
        this.role = role;
        this.hireDate = hireDate;
        this.approvalLimit = approvalLimit;
        this.active = active;
    }

    public String getStaffNumber() {
        return staffNumber;
    }

    public BigDecimal getApprovalLimit() {
        return approvalLimit;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    public String getPartyType() {
        return "REVENUE OFFICER";
    }

    @Override
    public String getDisplayName() {
        return super.getDisplayName() + " [" + role + "]";
    }

    @Override
    public boolean isActive() {
        return active;
    }

    @Override
    public void validate() throws ValidationException {
        super.validate();
        if (staffNumber == null || staffNumber.length() < 3) {
            throw new ValidationException("Staff number must be at least 3 characters");
        }
        if (department == null || role == null) {
            throw new ValidationException("Department and role are required");
        }
        if (hireDate == null || hireDate.isAfter(LocalDate.now()) || !getDateOfBirth().isBefore(hireDate)) {
            throw new ValidationException("Invalid hire date");
        }
        if (approvalLimit == null || approvalLimit.signum() < 0) {
            throw new ValidationException("Approval limit cannot be negative");
        }
    }

    @Override
    public void printDetails() {
        super.printDetails();
        System.out.println("Staff number  : " + staffNumber);
        System.out.println("Department    : " + department);
        System.out.println("Role          : " + role);
        System.out.println("Hire date     : " + hireDate);
        System.out.println("Approval limit: " + approvalLimit);
        System.out.println("Active        : " + active);
    }

    @Override
    public String getSummary() {
        return "OFFICER | " + staffNumber + " | " + getDisplayName() + " | limit " + approvalLimit + " | active " + active;
    }
}