package io.goorm.spring_batch.batch.config;

import io.goorm.spring_batch.batch.processor.RiskMetricsProcessor;
import io.goorm.spring_batch.batch.reader.PortfolioReader;
import io.goorm.spring_batch.batch.writer.RiskMetricsWriter;
import io.goorm.spring_batch.domain.Portfolio;
import io.goorm.spring_batch.domain.RiskMetrics;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class RiskCalculationBatchConfig {
    
    private final JobRepository jobRepository;
    private final PlatformTransactionManager transactionManager;
    private final PortfolioReader portfolioReader;
    private final RiskMetricsProcessor riskMetricsProcessor;
    private final RiskMetricsWriter riskMetricsWriter;
    
    @Bean
    public Job riskCalculationJob() {
        return new JobBuilder("riskCalculationJob", jobRepository)
                .start(collectMarketDataStep())
                .next(calculateRiskMetricsStep())
                .next(riskMonitoringStep())
                .build();
    }
    
    @Bean
    public Step collectMarketDataStep() {
        return new StepBuilder("collectMarketDataStep", jobRepository)
                .tasklet(collectMarketDataTasklet(), transactionManager)
                .build();
    }
    
    @Bean
    public Step calculateRiskMetricsStep() {
        return new StepBuilder("calculateRiskMetricsStep", jobRepository)
                .<Portfolio, RiskMetrics>chunk(100, transactionManager)
                .reader(portfolioReader)
                .processor(riskMetricsProcessor)
                .writer(riskMetricsWriter)
                .build();
    }
    
    @Bean
    public Step riskMonitoringStep() {
        return new StepBuilder("riskMonitoringStep", jobRepository)
                .tasklet(riskMonitoringTasklet(), transactionManager)
                .build();
    }
    
    @Bean
    public Tasklet collectMarketDataTasklet() {
        return (contribution, chunkContext) -> {
            log.info("=== 시장 데이터 수집 시작 ===");
            
            // 시장 데이터 수집 로직
            // 1. 주식 가격 데이터 수집
            // 2. 환율 데이터 수집
            // 3. 금리 데이터 수집
            // 4. 변동성 지수 수집
            
            log.info("시장 데이터 수집 완료");
            return RepeatStatus.FINISHED;
        };
    }
    
    @Bean
    public Tasklet riskMonitoringTasklet() {
        return (contribution, chunkContext) -> {
            log.info("=== 리스크 모니터링 시작 ===");
            
            // 리스크 모니터링 로직
            // 1. 고위험 계좌 식별
            // 2. 리스크 임계값 초과 계좌 알림
            // 3. 리스크 리포트 생성
            
            log.info("리스크 모니터링 완료");
            return RepeatStatus.FINISHED;
        };
    }
}
