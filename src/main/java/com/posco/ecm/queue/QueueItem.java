package com.posco.ecm.queue;

import java.time.Instant;

/**
 * 색인 큐 한 건. ECM 문서 1건의 처리 대상 식별자.
 *
 * @param objectId Documentum r_object_id
 * @param docState 현재 상태
 * @param enqueuedAt 큐 등록 시각
 */
public record QueueItem(
        String objectId,
        DocState docState,
        Instant enqueuedAt
) {}
