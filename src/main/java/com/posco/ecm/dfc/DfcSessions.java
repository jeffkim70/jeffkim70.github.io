package com.posco.ecm.dfc;

import com.documentum.fc.client.IDfSession;
import com.documentum.fc.client.IDfSessionManager;
import com.documentum.fc.common.DfException;
import com.posco.ecm.config.ConnectorProperties;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * 애플리케이션용 DFC 세션 게이트웨이.
 * Spring 빈 {@link IDfSessionManager} + 설정 docbase 에 대해
 * 튜토리얼 main() 과 동일한 라이프사이클을 제공한다.
 *
 * <pre>
 *   IDfSession session = null;
 *   try {
 *       session = sessions.getSession();
 *       // 업무
 *   } finally {
 *       sessions.releaseSession(session);
 *   }
 *   // 또는: sessions.execute(session -> { ... });
 * </pre>
 */
@Component
public class DfcSessions {

    private static final Logger log = LoggerFactory.getLogger(DfcSessions.class);

    private final IDfSessionManager sessionMgr;
    private final DfcSessionFactory factory;
    private final ConnectorProperties props;

    public DfcSessions(IDfSessionManager sessionMgr,
                       DfcSessionFactory factory,
                       ConnectorProperties props) {
        this.sessionMgr = sessionMgr;
        this.factory = factory;
        this.props = props;
    }

    /** 설정 docbase 로 세션 획득. */
    public IDfSession getSession() throws DfException {
        return factory.getSession(sessionMgr, requireDocbase());
    }

    /** 지정 리포지토리로 세션 획득. */
    public IDfSession getSession(String repositoryName) throws DfException {
        return factory.getSession(sessionMgr, repositoryName);
    }

    /** 세션 풀 반환(필수). */
    public void releaseSession(IDfSession session) {
        factory.releaseSession(sessionMgr, session);
    }

    /** identity 전체 제거. */
    public void clearIdentities() {
        factory.clearIdentities(sessionMgr);
    }

    /**
     * getSession → 콜백 → releaseSession 일괄 수행.
     */
    public <T> T execute(DfcSessionCallback<T> callback) throws DfException {
        return factory.execute(sessionMgr, requireDocbase(), callback);
    }

    /** 앱 종료 시 identity 정리(튜토리얼 Step 6). */
    @PreDestroy
    public void destroy() {
        log.info("DFC identity 정리(clearIdentities)");
        clearIdentities();
    }

    private String requireDocbase() {
        String docbase = props.getDocbase();
        if (docbase == null || docbase.isBlank()) {
            throw new IllegalStateException("connector.dfc.docbase 미설정");
        }
        return docbase;
    }
}
