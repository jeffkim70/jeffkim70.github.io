package com.posco.ecm.ecm;

import com.documentum.com.DfClientX;
import com.documentum.fc.client.IDfACL;
import com.documentum.fc.client.IDfSysObject;
import com.documentum.fc.common.DfException;
import com.documentum.fc.common.IDfId;
import com.posco.ecm.dfc.DfcSessions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Documentum DFC 문서 추출기.
 * 세션은 {@link DfcSessions#execute} 로 획득·반환한다(Factory 라이프사이클).
 */
@Component
public class EcmClient {

    private static final Logger log = LoggerFactory.getLogger(EcmClient.class);

    private final DfcSessions sessions;

    public EcmClient(DfcSessions sessions) {
        this.sessions = sessions;
    }

    /**
     * objectId 로 콘텐츠·ACL·기본 메타를 추출한다.
     * 세션: getSession → 추출 → finally releaseSession.
     */
    public EcmDocument fetch(String objectId) throws DfException {
        return sessions.execute(session -> {
            IDfId id = new DfClientX().getId(objectId);
            IDfSysObject sys = (IDfSysObject) session.getObject(id);

            String fileName = sys.getObjectName();
            String contentType = sys.getContentType();
            byte[] content = readContent(sys);
            List<EcmDocument.Accessor> accessors = readAccessors(sys);
            Map<String, Object> metadata = readMetadata(sys);

            log.debug("ECM 문서 추출 objectId={}, name={}, accessors={}",
                    objectId, fileName, accessors.size());
            return new EcmDocument(objectId, fileName, contentType, content, accessors, metadata);
        });
    }

    private static byte[] readContent(IDfSysObject sys) throws DfException {
        try (ByteArrayInputStream in = sys.getContent()) {
            if (in == null) {
                return new byte[0];
            }
            return in.readAllBytes();
        } catch (IOException e) {
            throw new DfException("콘텐츠 읽기 실패: " + sys.getObjectId(), e);
        }
    }

    private static List<EcmDocument.Accessor> readAccessors(IDfSysObject sys) throws DfException {
        IDfACL acl = sys.getACL();
        List<EcmDocument.Accessor> list = new ArrayList<>();
        if (acl == null) {
            return list;
        }
        int count = acl.getAccessorCount();
        for (int i = 0; i < count; i++) {
            list.add(new EcmDocument.Accessor(
                    acl.getAccessorName(i),
                    acl.getAccessorPermit(i),
                    acl.getAccessorXPermitNames(i),
                    acl.isGroup(i)
            ));
        }
        return list;
    }

    private static Map<String, Object> readMetadata(IDfSysObject sys) throws DfException {
        Map<String, Object> meta = new LinkedHashMap<>();
        meta.put("r_object_id", sys.getObjectId().getId());
        meta.put("object_name", sys.getObjectName());
        meta.put("r_object_type", sys.getTypeName());
        meta.put("a_content_type", sys.getContentType());
        return meta;
    }
}
