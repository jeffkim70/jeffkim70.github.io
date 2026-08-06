package com.posco.ecm.queue;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 큐를 주기적으로 폴링해 신규 문서를 {@link DocumentProcessor} 로 태운다.
 * 주기 = {@code connector.queue.poll-interval-ms}.
 *
 * <p>초기 배포는 <b>1노드</b>. 다노드 확장 시에도 {@link QueueRepository#claimBatch()} 의
 * 원자적 클레임(SKIP LOCKED)으로 노드 간 문서 중복 처리가 없다.
 *
 * <p>{@code connector.queue.enabled=true} 일 때만 빈 생성.
 */
@Component
@ConditionalOnProperty(prefix = "connector.queue", name = "enabled", havingValue = "true")
public class QueuePoller {

    private static final Logger log = LoggerFactory.getLogger(QueuePoller.class);

    private final QueueRepository queue;
    private final DocumentProcessor processor;

    public QueuePoller(QueueRepository queue, DocumentProcessor processor) {
        this.queue = queue;
        this.processor = processor;
    }

    /** 스케줄 폴링. */
    @Scheduled(fixedDelayString = "${connector.queue.poll-interval-ms:30000}")
    public void poll() {
        pollOnce();
    }

    /**
     * 큐 1회 폴링 — NEW 배치를 원자적으로 클레임해 처리. 처리 건수 반환(수동 트리거·테스트용).
     */
    public int pollOnce() {
        // 원자적 클레임 → 이 배치는 이 노드가 독점(다른 노드는 SKIP LOCKED로 건너뜀)
        List<QueueItem> batch = queue.claimBatch();
        if (batch.isEmpty()) {
            return 0;
        }
        log.info("큐 신규 문서 {}건 클레임·처리 시작", batch.size());
        for (QueueItem item : batch) {
            try {
                processor.process(item.objectId());
                queue.updateState(item.objectId(), DocState.DONE);
            } catch (Exception e) {
                log.error("문서 처리 실패 objectId={}", item.objectId(), e);
                queue.updateState(item.objectId(), DocState.FAILED);
            }
        }
        return batch.size();
    }
}
