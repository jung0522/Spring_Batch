package io.goorm.spring_batch.repository;

import io.goorm.spring_batch.domain.RiskMetrics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface RiskMetricsRepository extends JpaRepository<RiskMetrics, Long> {
    
    List<RiskMetrics> findByAccountNumber(String accountNumber);
    
    Optional<RiskMetrics> findByAccountNumberAndCalculationDate(String accountNumber, LocalDate calculationDate);
    
    List<RiskMetrics> findByCalculationDate(LocalDate calculationDate);
    
    List<RiskMetrics> findByRiskLevel(RiskMetrics.RiskLevel riskLevel);
    
    @Query("SELECT r FROM RiskMetrics r WHERE r.calculationDate = :date AND r.riskLevel IN ('HIGH', 'CRITICAL')")
    List<RiskMetrics> findHighRiskAccounts(@Param("date") LocalDate date);
    
    @Query("SELECT r FROM RiskMetrics r WHERE r.calculationDate = :date AND r.var1d > :threshold")
    List<RiskMetrics> findAccountsExceedingVarThreshold(@Param("date") LocalDate date, 
                                                       @Param("threshold") Long threshold);
}
