package co.kits.posco.gemini.etl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

/**
 * ETL 본체(골격). Documentum 에서 대상 문서를 조회·추출(Extract)하고
 * 변환(Transform) 후 Gemini 관리형 RAG 로 적재(Load)한다.
 *
 * 지금은 뼈대만 — 실제 DQL 조회/콘텐츠 export/Gemini 적재는 후속 구현.
 */
@Slf4j
@Service
public class EtlService {

    /** 스케줄 실행: 기본 10분마다(운영 값은 추후 확정). */
    @Scheduled(fixedDelayString = "${connector.etl.fixed-delay-ms:600000}")
    public void scheduled() {
        log.debug("스케줄 ETL 기동");
        runOnce();
    }

    /**
     * ETL 1회 실행. 처리 건수 반환.
     * TODO: DfcSessionManager 로 session 획득 → DQL 조회 → 변환 → Gemini 적재.
     */
    public int runOnce() {
        log.info("ETL 실행(골격) — 실제 추출/적재 로직은 후속 구현 예정");
        return 0;
    }
}
