package io.goorm.spring_batch.batch.config;

import io.goorm.spring_batch.batch.processor.ReportDataProcessor;
import io.goorm.spring_batch.batch.reader.ReportDataReader;
import io.goorm.spring_batch.batch.writer.ReportWriter;
import io.goorm.spring_batch.domain.Trade;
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
public class ReportingBatchConfig {
    
    private final JobRepository jobRepository;
    private final PlatformTransactionManager transactionManager;
    private final ReportDataReader reportDataReader;
    private final ReportDataProcessor reportDataProcessor;
    private final ReportWriter reportWriter;
    
    @Bean
    public Job dailyReportJob() {
        return new JobBuilder("dailyReportJob", jobRepository)
                .start(prepareReportDataStep())
                .next(generateDailyReportStep())
                .next(distributeReportStep())
                .build();
    }
    
    @Bean
    public Job monthlyReportJob() {
        return new JobBuilder("monthlyReportJob", jobRepository)
                .start(prepareMonthlyReportDataStep())
                .next(generateMonthlyReportStep())
                .next(distributeMonthlyReportStep())
                .build();
    }
    
    @Bean
    public Step prepareReportDataStep() {
        return new StepBuilder("prepareReportDataStep", jobRepository)
                .tasklet(prepareReportDataTasklet(), transactionManager)
                .build();
    }
    
    @Bean
    public Step generateDailyReportStep() {
        return new StepBuilder("generateDailyReportStep", jobRepository)
                .<Trade, String>chunk(1000, transactionManager)
                .reader(reportDataReader)
                .processor(reportDataProcessor)
                .writer(reportWriter)
                .build();
    }
    
    @Bean
    public Step distributeReportStep() {
        return new StepBuilder("distributeReportStep", jobRepository)
                .tasklet(distributeReportTasklet(), transactionManager)
                .build();
    }
    
    @Bean
    public Step prepareMonthlyReportDataStep() {
        return new StepBuilder("prepareMonthlyReportDataStep", jobRepository)
                .tasklet(prepareMonthlyReportDataTasklet(), transactionManager)
                .build();
    }
    
    @Bean
    public Step generateMonthlyReportStep() {
        return new StepBuilder("generateMonthlyReportStep", jobRepository)
                .<Trade, String>chunk(1000, transactionManager)
                .reader(reportDataReader)
                .processor(reportDataProcessor)
                .writer(reportWriter)
                .build();
    }
    
    @Bean
    public Step distributeMonthlyReportStep() {
        return new StepBuilder("distributeMonthlyReportStep", jobRepository)
                .tasklet(distributeMonthlyReportTasklet(), transactionManager)
                .build();
    }
    
    @Bean
    public Tasklet prepareReportDataTasklet() {
        return (contribution, chunkContext) -> {
            log.info("=== 일일 리포트 데이터 준비 시작 ===");
            
            // 일일 리포트 데이터 준비 로직
            // 1. 전일 거래 데이터 수집
            // 2. 포트폴리오 데이터 수집
            // 3. 리스크 메트릭 데이터 수집
            // 4. 리포트 템플릿 준비
            
            log.info("일일 리포트 데이터 준비 완료");
            return RepeatStatus.FINISHED;
        };
    }
    
    @Bean
    public Tasklet distributeReportTasklet() {
        return (contribution, chunkContext) -> {
            log.info("=== 일일 리포트 배포 시작 ===");
            
            // 일일 리포트 배포 로직
            // 1. 고객별 리포트 생성
            // 2. 이메일 발송
            // 3. 고객 포털 업로드
            // 4. 리포트 아카이브
            
            log.info("일일 리포트 배포 완료");
            return RepeatStatus.FINISHED;
        };
    }
    
    @Bean
    public Tasklet prepareMonthlyReportDataTasklet() {
        return (contribution, chunkContext) -> {
            log.info("=== 월간 리포트 데이터 준비 시작 ===");
            
            // 월간 리포트 데이터 준비 로직
            // 1. 월간 거래 데이터 수집
            // 2. 월간 포트폴리오 성과 분석
            // 3. 월간 리스크 분석
            // 4. 월간 리포트 템플릿 준비
            
            log.info("월간 리포트 데이터 준비 완료");
            return RepeatStatus.FINISHED;
        };
    }
    
    @Bean
    public Tasklet distributeMonthlyReportTasklet() {
        return (contribution, chunkContext) -> {
            log.info("=== 월간 리포트 배포 시작 ===");
            
            // 월간 리포트 배포 로직
            // 1. 고객별 월간 리포트 생성
            // 2. 이메일 발송
            // 3. 고객 포털 업로드
            // 4. 월간 리포트 아카이브
            
            log.info("월간 리포트 배포 완료");
            return RepeatStatus.FINISHED;
        };
    }
}
