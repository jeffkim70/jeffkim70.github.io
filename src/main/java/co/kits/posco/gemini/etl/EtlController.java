package co.kits.posco.gemini.etl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * ETL 수동 트리거. 스케줄 외에 운영자가 직접 1회 실행할 때 사용.
 * 예) curl -X POST http://localhost:8080/api/etl/run
 */
@Slf4j
@RestController
@RequestMapping("/api/etl")
public class EtlController {

    private final EtlService etlService;

    public EtlController(EtlService etlService) {
        this.etlService = etlService;
    }

    @PostMapping("/run")
    public Map<String, Object> run() {
        log.info("ETL 수동 트리거 수신");
        int count = etlService.runOnce();
        return Map.of("status", "ok", "processed", count);
    }
}
