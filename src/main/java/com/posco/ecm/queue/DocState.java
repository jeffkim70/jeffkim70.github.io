package com.posco.ecm.queue;

/**
 * 큐 테이블의 문서 상태. 신규 문서(NEW)만 인제스트 대상.
 * PROCESSING/DONE 플래그로 재인제스트 방지(중복 색인 차단).
 */
public enum DocState {
    NEW,         // 신규 등록 — 처리 대상
    PROCESSING,  // 처리 중 (재진입 방지)
    DONE,        // 색인 완료
    FAILED       // 실패 (재시도 대상)
}
