package io.goorm.spring_batch.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/batch")
@RequiredArgsConstructor
public class BatchController {
    
    private final JobLauncher jobLauncher;
    private final Job tradeDataProcessingJob;
    private final Job riskCalculationJob;
    private final Job settlementJob;
    private final Job dailyReportJob;
    private final Job monthlyReportJob;
    
    @PostMapping("/trade-processing")
    public ResponseEntity<Map<String, Object>> runTradeDataProcessingJob() {
        try {
            log.info("거래 데이터 처리 배치 시작");
            
            JobParameters jobParameters = new JobParametersBuilder()
                    .addString("jobName", "tradeDataProcessingJob")
                    .addString("startTime", LocalDateTime.now().toString())
                    .toJobParameters();
            
            jobLauncher.run(tradeDataProcessingJob, jobParameters);
            
            Map<String, Object> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "거래 데이터 처리 배치가 성공적으로 실행되었습니다.");
            response.put("timestamp", LocalDateTime.now());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("거래 데이터 처리 배치 실행 실패", e);
            
            Map<String, Object> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", "거래 데이터 처리 배치 실행 중 오류가 발생했습니다: " + e.getMessage());
            response.put("timestamp", LocalDateTime.now());
            
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    @PostMapping("/risk-calculation")
    public ResponseEntity<Map<String, Object>> runRiskCalculationJob() {
        try {
            log.info("리스크 계산 배치 시작");
            
            JobParameters jobParameters = new JobParametersBuilder()
                    .addString("jobName", "riskCalculationJob")
                    .addString("startTime", LocalDateTime.now().toString())
                    .toJobParameters();
            
            jobLauncher.run(riskCalculationJob, jobParameters);
            
            Map<String, Object> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "리스크 계산 배치가 성공적으로 실행되었습니다.");
            response.put("timestamp", LocalDateTime.now());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("리스크 계산 배치 실행 실패", e);
            
            Map<String, Object> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", "리스크 계산 배치 실행 중 오류가 발생했습니다: " + e.getMessage());
            response.put("timestamp", LocalDateTime.now());
            
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    @PostMapping("/settlement")
    public ResponseEntity<Map<String, Object>> runSettlementJob() {
        try {
            log.info("정산 처리 배치 시작");
            
            JobParameters jobParameters = new JobParametersBuilder()
                    .addString("jobName", "settlementJob")
                    .addString("startTime", LocalDateTime.now().toString())
                    .toJobParameters();
            
            jobLauncher.run(settlementJob, jobParameters);
            
            Map<String, Object> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "정산 처리 배치가 성공적으로 실행되었습니다.");
            response.put("timestamp", LocalDateTime.now());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("정산 처리 배치 실행 실패", e);
            
            Map<String, Object> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", "정산 처리 배치 실행 중 오류가 발생했습니다: " + e.getMessage());
            response.put("timestamp", LocalDateTime.now());
            
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    @PostMapping("/daily-report")
    public ResponseEntity<Map<String, Object>> runDailyReportJob() {
        try {
            log.info("일일 리포트 생성 배치 시작");
            
            JobParameters jobParameters = new JobParametersBuilder()
                    .addString("jobName", "dailyReportJob")
                    .addString("startTime", LocalDateTime.now().toString())
                    .toJobParameters();
            
            jobLauncher.run(dailyReportJob, jobParameters);
            
            Map<String, Object> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "일일 리포트 생성 배치가 성공적으로 실행되었습니다.");
            response.put("timestamp", LocalDateTime.now());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("일일 리포트 생성 배치 실행 실패", e);
            
            Map<String, Object> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", "일일 리포트 생성 배치 실행 중 오류가 발생했습니다: " + e.getMessage());
            response.put("timestamp", LocalDateTime.now());
            
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    @PostMapping("/monthly-report")
    public ResponseEntity<Map<String, Object>> runMonthlyReportJob() {
        try {
            log.info("월간 리포트 생성 배치 시작");
            
            JobParameters jobParameters = new JobParametersBuilder()
                    .addString("jobName", "monthlyReportJob")
                    .addString("startTime", LocalDateTime.now().toString())
                    .toJobParameters();
            
            jobLauncher.run(monthlyReportJob, jobParameters);
            
            Map<String, Object> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "월간 리포트 생성 배치가 성공적으로 실행되었습니다.");
            response.put("timestamp", LocalDateTime.now());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("월간 리포트 생성 배치 실행 실패", e);
            
            Map<String, Object> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", "월간 리포트 생성 배치 실행 중 오류가 발생했습니다: " + e.getMessage());
            response.put("timestamp", LocalDateTime.now());
            
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getBatchStatus() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "running");
        response.put("availableJobs", new String[]{
            "tradeDataProcessingJob",
            "riskCalculationJob", 
            "settlementJob",
            "dailyReportJob",
            "monthlyReportJob"
        });
        response.put("timestamp", LocalDateTime.now());
        
        return ResponseEntity.ok(response);
    }
}
