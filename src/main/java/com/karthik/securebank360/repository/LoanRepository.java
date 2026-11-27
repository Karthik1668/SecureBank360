package com.karthik.securebank360.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.karthik.securebank360.entity.Loan;
import com.karthik.securebank360.entity.LoanStatus;

public interface LoanRepository extends JpaRepository<Loan, Long> {
    List<Loan> findByStatus(LoanStatus status);
    List<Loan> findByUserIdOrderByAppliedAtDesc(Long userId);
    long countByUserIdAndStatus(Long userId, LoanStatus status);
}