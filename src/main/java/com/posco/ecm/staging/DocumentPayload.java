package com.posco.ecm.staging;

import com.posco.ecm.acl.AclInfo;
import com.posco.ecm.acl.Principal;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 스테이징 디스크에 콘텐츠 파일과 함께 쓰는 <b>메타 사이드카</b> 1건.
 * Google이 콘텐츠와 이 사이드카를 함께 수거해 색인·ACL 필터에 사용한다.
 *
 * <p>사이드카 구조(잠정):
 * <pre>
 * { "id", "structData":{메타}, "content":{mimeType, fileName},
 *   "aclInfo":{ "readers":[ { "principals":[ {"userId"|"groupId"} ] } ] } }
 * </pre>
 * TODO(확정 대기): 정확한 사이드카 스키마는 Google 수거 스펙 확정 후 조정.
 *
 * @param id       문서 ID(= objectId)
 * @param fileName 스테이징된 콘텐츠 파일명(같은 디렉터리)
 * @param mimeType 콘텐츠 MIME
 * @param aclInfo  허용자 목록
 * @param metadata structData 메타 (협의항목 H)
 */
public record DocumentPayload(
        String id,
        String fileName,
        String mimeType,
        AclInfo aclInfo,
        Map<String, Object> metadata
) {

    /** 메타 사이드카 JSON 구조로 변환. */
    public Map<String, Object> toSidecar() {
        Map<String, Object> doc = new LinkedHashMap<>();
        doc.put("id", id);
        doc.put("structData", metadata == null ? Map.of() : metadata);
        doc.put("content", Map.of("mimeType", mimeType, "fileName", fileName));
        doc.put("aclInfo", Map.of("readers", List.of(Map.of("principals", principals()))));
        return doc;
    }

    private List<Map<String, String>> principals() {
        return aclInfo.readers().stream()
                .map(p -> p.type() == Principal.Type.USER
                        ? Map.of("userId", p.id())
                        : Map.of("groupId", p.id()))
                .toList();
    }
}
