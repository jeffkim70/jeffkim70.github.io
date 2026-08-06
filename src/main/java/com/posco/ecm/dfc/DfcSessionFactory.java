package com.posco.ecm.dfc;

import com.documentum.com.DfClientX;
import com.documentum.com.IDfClientX;
import com.documentum.fc.client.IDfClient;
import com.documentum.fc.client.IDfSession;
import com.documentum.fc.client.IDfSessionManager;
import com.documentum.fc.common.DfException;
import com.documentum.fc.common.IDfLoginInfo;
import org.springframework.stereotype.Component;

/**
 * DFC 세션 라이프사이클 Factory (EMC 튜토리얼 패턴).
 *
 * <pre>
 *   createSessionManager
 *     → addIdentity
 *     → getSession
 *     → (업무)
 *     → releaseSession   // disconnect 금지 — 풀에 반환
 *     → clearIdentities  // 선택(종료 시)
 * </pre>
 */
@Component
public class DfcSessionFactory {

    /** SessionManager 생성. identity 는 {@link #addIdentity} 로 등록. */
    public IDfSessionManager createSessionManager() throws DfException {
        IDfClientX clientX = new DfClientX();
        IDfClient client = clientX.getLocalClient();
        return client.newSessionManager();
    }

    /**
     * 자격증명 등록. {@link IDfSessionManager#ALL_DOCBASES} 로
     * 모든 리포지토리에 동일 계정 적용.
     */
    public void addIdentity(IDfSessionManager sessionMgr, String userName, String password)
            throws DfException {
        IDfClientX clientX = new DfClientX();
        IDfLoginInfo loginInfo = clientX.getLoginInfo();
        loginInfo.setUser(userName);
        loginInfo.setPassword(password);
        sessionMgr.setIdentity(IDfSessionManager.ALL_DOCBASES, loginInfo);
    }

    /** 공유 세션 풀에서 세션 획득(없으면 생성·인증). */
    public IDfSession getSession(IDfSessionManager sessionMgr, String repositoryName)
            throws DfException {
        return sessionMgr.getSession(repositoryName);
    }

    /** 세션을 풀에 반환. {@code getSession} 후 반드시 호출. */
    public void releaseSession(IDfSessionManager sessionMgr, IDfSession session) {
        if (sessionMgr != null && session != null) {
            sessionMgr.release(session);
        }
    }

    /** 등록된 identity 제거(앱 종료·재로그인 시). */
    public void clearIdentities(IDfSessionManager sessionMgr) {
        if (sessionMgr != null) {
            sessionMgr.clearIdentities();
        }
    }

    /**
     * 전체 세션 라이프사이클: getSession → 콜백 → finally releaseSession.
     */
    public <T> T execute(IDfSessionManager sessionMgr, String repositoryName,
                         DfcSessionCallback<T> callback) throws DfException {
        IDfSession session = null;
        try {
            session = getSession(sessionMgr, repositoryName);
            return callback.doInSession(session);
        } finally {
            releaseSession(sessionMgr, session);
        }
    }
}
