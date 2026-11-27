package com.karthik.securebank360.dto;

import java.time.LocalDateTime;
import com.karthik.securebank360.entity.Loan;

public class LoanResponse {
    private Long id;
    private Double amount;
    private String purpose;
    private String status;
    private LocalDateTime appliedAt;
    private LocalDateTime approvedAt;
    private String applicantName;
    private String applicantEmail;

    public static LoanResponse from(Loan loan) {
        LoanResponse res = new LoanResponse();
        res.id = loan.getId();
        res.amount = loan.getAmount();
        res.purpose = loan.getPurpose();
        res.status = loan.getStatus().name();
        res.appliedAt = loan.getAppliedAt();
        res.approvedAt = loan.getApprovedAt();
        res.applicantName = loan.getUser().getFullName();
        res.applicantEmail = loan.getUser().getEmail();
        return res;
    }

    public Long getId() { return id; }
    public Double getAmount() { return amount; }
    public String getPurpose() { return purpose; }
    public String getStatus() { return status; }
    public LocalDateTime getAppliedAt() { return appliedAt; }
    public LocalDateTime getApprovedAt() { return approvedAt; }
    public String getApplicantName() { return applicantName; }
    public String getApplicantEmail() { return applicantEmail; }
}