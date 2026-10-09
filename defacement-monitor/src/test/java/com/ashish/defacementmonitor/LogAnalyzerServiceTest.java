package com.ashish.defacementmonitor;

import com.ashish.defacementmonitor.repository.AttackLogRepository;
import com.ashish.defacementmonitor.service.LogAnalyzerService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class LogAnalyzerServiceTest {

    @Mock
    private AttackLogRepository attackLogRepository;

    @InjectMocks
    private LogAnalyzerService logAnalyzerService;

    @Test
    void shouldDetectSqlInjectionAndSaveLog() {
        String sqliLog = "192.168.1.1 - - [01/Jan/2026:10:00:00 +0530] \"GET /login?user=admin' OR '1'='1 HTTP/1.1\" 200 1234";

        logAnalyzerService.analyzeLine(sqliLog);

        verify(attackLogRepository, times(1)).save(any());
    }

    @Test
    void shouldDetectXssAndSaveLog() {
        String xssLog = "10.0.0.1 - - [01/Jan/2026:10:00:00 +0530] \"GET /search?q=<script>alert(1)</script> HTTP/1.1\" 200 512";

        logAnalyzerService.analyzeLine(xssLog);

        verify(attackLogRepository, times(1)).save(any());
    }

    @Test
    void shouldNotSaveLogForCleanRequest() {
        String cleanLog = "10.0.0.2 - - [01/Jan/2026:10:00:00 +0530] \"GET /home HTTP/1.1\" 200 512";

        logAnalyzerService.analyzeLine(cleanLog);

        verify(attackLogRepository, times(0)).save(any());
    }
}