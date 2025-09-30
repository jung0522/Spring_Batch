package io.goorm.spring_batch.controller;

import io.goorm.spring_batch.service.TestDataService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/test")
@RequiredArgsConstructor
public class TestDataController {
    
    private final TestDataService testDataService;
    
    @PostMapping("/generate-data")
    public ResponseEntity<Map<String, Object>> generateTestData() {
        try {
            log.info("테스트 데이터 생성 요청");
            
            testDataService.generateTestData();
            
            Map<String, Object> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "테스트 데이터가 성공적으로 생성되었습니다.");
            response.put("timestamp", LocalDateTime.now());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("테스트 데이터 생성 실패", e);
            
            Map<String, Object> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", "테스트 데이터 생성 중 오류가 발생했습니다: " + e.getMessage());
            response.put("timestamp", LocalDateTime.now());
            
            return ResponseEntity.internalServerError().body(response);
        }
    }
}
