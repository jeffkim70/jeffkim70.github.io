package com.posco.ecm.dfc;

import com.documentum.fc.client.IDfSession;
import com.documentum.fc.common.DfException;

/**
 * DFC 세션 안에서 수행할 업무 콜백.
 * {@link DfcSessionFactory#execute} / {@link DfcSessions#execute} 가
 * getSession → 콜백 → releaseSession 을 보장한다.
 */
@FunctionalInterface
public interface DfcSessionCallback<T> {

    T doInSession(IDfSession session) throws DfException;
}
