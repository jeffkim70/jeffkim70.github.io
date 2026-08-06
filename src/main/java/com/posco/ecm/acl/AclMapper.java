package com.posco.ecm.acl;

import com.posco.ecm.ecm.EcmDocument;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Documentum dm_acl → Vertex AI Search aclInfo 매핑.
 * 규칙 근거: [[상세설계 - ACL 매핑 (Documentum→aclInfo)]] §2~§6.
 *
 * <p>기본 골격만 구현(READ=3 임계 + user/group 분기 + 거부 제외 + 3000 상한).
 * 미확정 정책(dm_world/보안등급/폴더상속/dm_owner/role)은 협의항목 C 확정 후 채운다.
 */
@Component
public class AclMapper {

    private static final Logger log = LoggerFactory.getLogger(AclMapper.class);

    /** content 읽기 임계 (NONE=1 BROWSE=2 READ=3). READ 이상만 reader. */
    private static final int READ = 3;

    public AclInfo map(EcmDocument doc) {
        List<Principal> readers = new ArrayList<>();
        for (EcmDocument.Accessor a : doc.accessors()) {
            if (a.permit() < READ) {
                continue;                       // §2 BROWSE 이하 제외
            }
            if (isDeny(a)) {
                continue;                       // §4 명시적 거부 → 보수적 제외
            }
            // TODO(협의항목 C): dm_world / dm_owner / role·동적그룹 특수 처리
            if (a.isGroup()) {
                readers.add(Principal.group(mapGroup(a.name())));   // §3 그룹참조
            } else {
                readers.add(Principal.user(mapUserEmail(a.name()))); // §3 user→이메일
            }
        }
        List<Principal> deduped = readers.stream().distinct().toList();
        if (deduped.size() > AclInfo.MAX_READERS) {
            log.warn("reader {}건 > 상한 {} — 개인 과다, 그룹화 필요 objectId={}",
                    deduped.size(), AclInfo.MAX_READERS, doc.objectId());
        }
        return new AclInfo(deduped);
    }

    /** §4 xpermit 기반 거부 여부. TODO: 실제 restriction 규칙 반영(협의항목 C-3). */
    private boolean isDeny(EcmDocument.Accessor a) {
        return a.xpermit() != null && a.xpermit().toLowerCase().contains("deny");
    }

    /** user 이름 → 이메일(조인키). TODO: 신원연동 §3 매핑테이블 연결(협의항목 A). */
    private String mapUserEmail(String userName) {
        return userName;   // placeholder
    }

    /** dm_group 이름 → google.groups 값. TODO: 표기 규칙 통일(협의항목 A-3). */
    private String mapGroup(String groupName) {
        return groupName;  // placeholder
    }
}
