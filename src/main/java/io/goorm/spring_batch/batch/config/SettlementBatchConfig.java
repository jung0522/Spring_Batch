package io.goorm.spring_batch.batch.config;

import io.goorm.spring_batch.batch.processor.SettlementProcessor;
import io.goorm.spring_batch.batch.reader.SettlementReader;
import io.goorm.spring_batch.batch.writer.SettlementWriter;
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
public class SettlementBatchConfig {
    
    private final JobRepository jobRepository;
    private final PlatformTransactionManager transactionManager;
    private final SettlementReader settlementReader;
    private final SettlementProcessor settlementProcessor;
    private final SettlementWriter settlementWriter;
    
    @Bean
    public Job settlementJob() {
        return new JobBuilder("settlementJob", jobRepository)
                .start(prepareSettlementStep())
                .next(processSettlementStep())
                .next(finalizeSettlementStep())
                .build();
    }
    
    @Bean
    public Step prepareSettlementStep() {
        return new StepBuilder("prepareSettlementStep", jobRepository)
                .tasklet(prepareSettlementTasklet(), transactionManager)
                .build();
    }
    
    @Bean
    public Step processSettlementStep() {
        return new StepBuilder("processSettlementStep", jobRepository)
                .<Trade, Trade>chunk(500, transactionManager)
                .reader(settlementReader)
                .processor(settlementProcessor)
                .writer(settlementWriter)
                .build();
    }
    
    @Bean
    public Step finalizeSettlementStep() {
        return new StepBuilder("finalizeSettlementStep", jobRepository)
                .tasklet(finalizeSettlementTasklet(), transactionManager)
                .build();
    }
    
    @Bean
    public Tasklet prepareSettlementTasklet() {
        return (contribution, chunkContext) -> {
            log.info("=== 정산 준비 시작 ===");
            
            // 정산 준비 로직
            // 1. 정산 대상 거래 데이터 검증
            // 2. 정산 일정 확인
            // 3. 정산 시스템 연결 상태 확인
            // 4. 정산 파일 생성 준비
            
            log.info("정산 준비 완료");
            return RepeatStatus.FINISHED;
        };
    }
    
    @Bean
    public Tasklet finalizeSettlementTasklet() {
        return (contribution, chunkContext) -> {
            log.info("=== 정산 마무리 시작 ===");
            
            // 정산 마무리 로직
            // 1. 정산 결과 검증
            // 2. 정산 완료 알림 발송
            // 3. 정산 리포트 생성
            // 4. 다음 정산 일정 설정
            
            log.info("정산 마무리 완료");
            return RepeatStatus.FINISHED;
        };
    }
}
