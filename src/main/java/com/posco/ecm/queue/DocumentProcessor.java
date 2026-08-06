package com.posco.ecm.queue;

/**
 * 큐가 클레임한 문서 1건을 처리하는 seam(접합점).
 *
 * <p>큐(폴러)와 실제 ETL 처리 로직을 분리한다. 폴러는 이 인터페이스에만 의존하고,
 * 구현체는 {@code com.posco.ecm.etl.EtlService}(ECM 추출 → 복호화 → ACL 매핑 → 스테이징 기록)다.
 */
public interface DocumentProcessor {

    /** objectId 문서 1건을 end-to-end 처리. */
    void process(String objectId);
}
