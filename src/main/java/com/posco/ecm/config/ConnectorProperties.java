package com.posco.ecm.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 커넥터 DFC 접속 설정. 접속 대상(docbase/user)은 application.yml 에서,
 * 비밀값(password)은 <b>환경변수로만</b> 읽는다. (설계서 5-2 보안 규약)
 *
 * 예) DA_PASS 환경변수 → connector.dfc.password 로 바인딩
 */
@Component
@ConfigurationProperties(prefix = "connector.dfc")
public class ConnectorProperties {

    /** Documentum 리포지토리(docbase) 이름 */
    private String docbase;

    /** 접속 계정 */
    private String user;

    /** 비밀번호 — 환경변수(DA_PASS)에서만 주입. yml 에 평문 저장 금지. */
    private String password;

    /** 시작 시 즉시 세션 연결을 시도할지 여부(로컬 개발 편의용, 기본 false) */
    private boolean connectOnStartup = false;

    public String getDocbase() {
        return docbase;
    }

    public void setDocbase(String docbase) {
        this.docbase = docbase;
    }

    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public boolean isConnectOnStartup() {
        return connectOnStartup;
    }

    public void setConnectOnStartup(boolean connectOnStartup) {
        this.connectOnStartup = connectOnStartup;
    }
}
