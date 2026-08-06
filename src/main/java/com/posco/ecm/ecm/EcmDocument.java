package com.posco.ecm.ecm;

import java.util.List;
import java.util.Map;

/**
 * ECM에서 추출한 문서 1건 (복호화 전 원문 + ACL accessor 목록 + 메타).
 *
 * <p>DFC 추출은 {@link EcmClient#fetch(String)} 가 담당한다.
 *
 * @param objectId     Documentum r_object_id
 * @param fileName     원본 파일명
 * @param contentType  MIME 타입
 * @param content      콘텐츠 바이트 (Fasoo 암호화 상태 — decrypt 단계에서 평문화)
 * @param accessors    dm_acl accessor 목록 (ACL 매핑 입력)
 * @param metadata     검색 노출용 메타 (협의항목 H — 필드 목록/50개 한도)
 */
public record EcmDocument(
        String objectId,
        String fileName,
        String contentType,
        byte[] content,
        List<Accessor> accessors,
        Map<String, Object> metadata
) {

    /**
     * dm_acl 한 행. permit 정수(READ=3 임계), 그룹 여부, xpermit(거부) 포함.
     */
    public record Accessor(
            String name,
            int permit,
            String xpermit,
            boolean isGroup
    ) {}
}
