package com.posco.ecm.etl;

import com.documentum.fc.common.DfException;
import com.posco.ecm.acl.AclInfo;
import com.posco.ecm.acl.AclMapper;
import com.posco.ecm.ecm.EcmClient;
import com.posco.ecm.ecm.EcmDocument;
import com.posco.ecm.queue.DocumentProcessor;
import com.posco.ecm.staging.StagingWriter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * ETL 본체 — 큐가 클레임한 문서 1건을 처리하는 {@link DocumentProcessor} 구현체.
 *
 * <pre>
 *   EcmClient.fetch(objectId)     // DFC 세션 get→추출→release
 *   → (FasooDecryptor — 후속)
 *   → AclMapper.map(doc)
 *   → StagingWriter.write(...)
 * </pre>
 */
@Service
public class EtlService implements DocumentProcessor {

    private static final Logger log = LoggerFactory.getLogger(EtlService.class);

    private final EcmClient ecmClient;
    private final AclMapper aclMapper;
    private final StagingWriter stagingWriter;

    public EtlService(EcmClient ecmClient, AclMapper aclMapper, StagingWriter stagingWriter) {
        this.ecmClient = ecmClient;
        this.aclMapper = aclMapper;
        this.stagingWriter = stagingWriter;
    }

    @Override
    public void process(String objectId) {
        try {
            EcmDocument doc = ecmClient.fetch(objectId);
            // TODO(착수): FasooDecryptor.decrypt(doc.content(), objectId) 후 평문으로 교체
            byte[] content = doc.content();
            AclInfo acl = aclMapper.map(doc);
            stagingWriter.write(objectId, content, doc.contentType(), acl, doc.metadata());
            log.info("ETL 문서 처리 완료 objectId={}, contentBytes={}, readers={}",
                    objectId, content.length, acl.readers().size());
        } catch (DfException e) {
            throw new IllegalStateException("ETL 문서 처리 실패 objectId=" + objectId, e);
        }
    }
}
