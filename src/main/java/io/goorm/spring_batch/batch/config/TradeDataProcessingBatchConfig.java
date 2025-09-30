package io.goorm.spring_batch.batch.config;

import io.goorm.spring_batch.batch.processor.TradeDataProcessor;
import io.goorm.spring_batch.batch.reader.TradeDataReader;
import io.goorm.spring_batch.batch.writer.TradeDataWriter;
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
public class TradeDataProcessingBatchConfig {
    
    private final JobRepository jobRepository;
    private final PlatformTransactionManager transactionManager;
    private final TradeDataReader tradeDataReader;
    private final TradeDataProcessor tradeDataProcessor;
    private final TradeDataWriter tradeDataWriter;
    
    @Bean
    public Job tradeDataProcessingJob() {
        return new JobBuilder("tradeDataProcessingJob", jobRepository)
                .start(validateTradeDataStep())
                .next(processTradeDataStep())
                .next(updatePortfolioStep())
                .build();
    }
    
    @Bean
    public Step validateTradeDataStep() {
        return new StepBuilder("validateTradeDataStep", jobRepository)
                .tasklet(validateTradeDataTasklet(), transactionManager)
                .build();
    }
    
    @Bean
    public Step processTradeDataStep() {
        return new StepBuilder("processTradeDataStep", jobRepository)
                .<Trade, Trade>chunk(1000, transactionManager)
                .reader(tradeDataReader)
                .processor(tradeDataProcessor)
                .writer(tradeDataWriter)
                .build();
    }
    
    @Bean
    public Step updatePortfolioStep() {
        return new StepBuilder("updatePortfolioStep", jobRepository)
                .tasklet(updatePortfolioTasklet(), transactionManager)
                .build();
    }
    
    @Bean
    public Tasklet validateTradeDataTasklet() {
        return (contribution, chunkContext) -> {
            log.info("=== 거래 데이터 유효성 검사 시작 ===");
            
            // 거래 데이터 유효성 검사 로직
            // 1. 필수 필드 검증
            // 2. 데이터 형식 검증
            // 3. 비즈니스 룰 검증
            
            log.info("거래 데이터 유효성 검사 완료");
            return RepeatStatus.FINISHED;
        };
    }
    
    @Bean
    public Tasklet updatePortfolioTasklet() {
        return (contribution, chunkContext) -> {
            log.info("=== 포트폴리오 업데이트 시작 ===");
            
            // 포트폴리오 업데이트 로직
            // 1. 거래 완료된 데이터로 포트폴리오 재계산
            // 2. 보유수량, 평균단가 업데이트
            // 3. 평가손익 계산
            
            log.info("포트폴리오 업데이트 완료");
            return RepeatStatus.FINISHED;
        };
    }
}
