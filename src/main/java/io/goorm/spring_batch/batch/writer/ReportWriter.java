package io.goorm.spring_batch.batch.writer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;
import org.springframework.stereotype.Component;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class ReportWriter implements ItemWriter<String> {
    
    private static final String REPORT_HEADER = "거래ID,계좌번호,종목코드,거래유형,수량,단가,총거래금액,수수료,세금,거래일시,정산일시,거래상태,손익,거래카테고리,리스크레벨";
    
    @Override
    public void write(Chunk<? extends String> chunk) throws Exception {
        log.info("리포트 데이터 저장 시작: {} 건", chunk.size());
        
        try {
            // 리포트 파일 생성
            String reportFileName = generateReportFileName();
            writeReportToFile(reportFileName, chunk.getItems());
            
            log.info("리포트 파일 생성 완료: {}", reportFileName);
            
            // 리포트 통계 생성
            generateReportStatistics(chunk.getItems());
            
        } catch (Exception e) {
            log.error("리포트 데이터 저장 실패: {}", e.getMessage());
            throw e;
        }
    }
    
    private String generateReportFileName() {
        // 리포트 파일명 생성
        LocalDateTime now = LocalDateTime.now();
        String dateStr = now.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String timeStr = now.format(DateTimeFormatter.ofPattern("HHmmss"));
        
        return String.format("trade_report_%s_%s.csv", dateStr, timeStr);
    }
    
    private void writeReportToFile(String fileName, List<? extends String> reportData) throws IOException {
        // 리포트 파일에 데이터 쓰기
        String filePath = "/tmp/reports/" + fileName; // 실제 환경에서는 적절한 경로 사용
        
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            // 헤더 쓰기
            writer.write(REPORT_HEADER);
            writer.newLine();
            
            // 데이터 쓰기
            for (String data : reportData) {
                writer.write(data);
                writer.newLine();
            }
            
            writer.flush();
        }
        
        log.info("리포트 파일 저장 완료: {}", filePath);
    }
    
    private void generateReportStatistics(List<? extends String> reportData) {
        // 리포트 통계 생성
        log.info("=== 리포트 통계 ===");
        log.info("총 거래 건수: {} 건", reportData.size());
        
        // 거래 유형별 통계
        long buyCount = reportData.stream()
                .filter(data -> data.contains(",BUY,"))
                .count();
        long sellCount = reportData.stream()
                .filter(data -> data.contains(",SELL,"))
                .count();
        
        log.info("매수 거래: {} 건", buyCount);
        log.info("매도 거래: {} 건", sellCount);
        
        // 거래 카테고리별 통계
        long largeTradeCount = reportData.stream()
                .filter(data -> data.contains(",대형거래,"))
                .count();
        long mediumTradeCount = reportData.stream()
                .filter(data -> data.contains(",중형거래,"))
                .count();
        long smallTradeCount = reportData.stream()
                .filter(data -> data.contains(",소형거래,"))
                .count();
        
        log.info("대형거래: {} 건", largeTradeCount);
        log.info("중형거래: {} 건", mediumTradeCount);
        log.info("소형거래: {} 건", smallTradeCount);
        
        // 리스크 레벨별 통계
        long highRiskCount = reportData.stream()
                .filter(data -> data.contains(",고위험"))
                .count();
        long mediumRiskCount = reportData.stream()
                .filter(data -> data.contains(",중위험"))
                .count();
        long lowRiskCount = reportData.stream()
                .filter(data -> data.contains(",저위험"))
                .count();
        
        log.info("고위험 거래: {} 건", highRiskCount);
        log.info("중위험 거래: {} 건", mediumRiskCount);
        log.info("저위험 거래: {} 건", lowRiskCount);
        
        log.info("리포트 생성 시간: {}", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
    }
}
