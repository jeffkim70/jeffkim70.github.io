package com.posco.ecm.etl;

import com.posco.ecm.queue.QueuePoller;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * ETL 수동 트리거. 스케줄 폴링 외에 운영자가 직접 큐 1회 처리를 돌릴 때 사용.
 * 예) curl -X POST http://localhost:8080/api/etl/run
 *
 * <p>큐가 비활성({@code connector.queue.enabled=false})이면 폴러 빈이 없으므로 skip 응답.
 */
@RestController
@RequestMapping("/api/etl")
public class EtlController {

    private static final Logger log = LoggerFactory.getLogger(EtlController.class);

    private final ObjectProvider<QueuePoller> pollerProvider;

    public EtlController(ObjectProvider<QueuePoller> pollerProvider) {
        this.pollerProvider = pollerProvider;
    }

    @PostMapping("/run")
    public Map<String, Object> run() {
        QueuePoller poller = pollerProvider.getIfAvailable();
        if (poller == null) {
            log.warn("ETL 수동 트리거 수신 — 큐 비활성(connector.queue.enabled=false)");
            return Map.of("status", "skipped", "reason", "connector.queue.enabled=false");
        }
        log.info("ETL 수동 트리거 수신 — 큐 1회 폴링");
        int processed = poller.pollOnce();
        return Map.of("status", "ok", "processed", processed);
    }
}
