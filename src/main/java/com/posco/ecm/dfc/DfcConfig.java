package com.posco.ecm.dfc;

import com.documentum.fc.client.IDfSessionManager;
import com.documentum.fc.common.DfException;
import com.posco.ecm.config.ConnectorProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * DFC SessionManager Spring 빈 구성.
 *
 * <p>생성 흐름 = 튜토리얼 Step 1~2:
 * {@code createSessionManager} → {@code addIdentity(ALL_DOCBASES)}.
 * 세션 사용은 {@link DfcSessions} (get / release / execute / clearIdentities).
 */
@Configuration
public class DfcConfig {

    private static final Logger log = LoggerFactory.getLogger(DfcConfig.class);

    private final ConnectorProperties props;
    private final DfcSessionFactory sessionFactory;

    public DfcConfig(ConnectorProperties props, DfcSessionFactory sessionFactory) {
        this.props = props;
        this.sessionFactory = sessionFactory;
    }

    @Bean
    public IDfSessionManager dfcSessionManager() {
        try {
            IDfSessionManager sm = sessionFactory.createSessionManager();

            if (props.getUser() != null) {
                sessionFactory.addIdentity(sm, props.getUser(), props.getPassword());
                log.info("DFC 세션 매니저 준비: user={}, identity=ALL_DOCBASES", props.getUser());
            } else {
                log.warn("DFC user 미설정 — identity 없이 매니저만 생성(로컬 골격 단계)");
            }

            if (props.isConnectOnStartup() && props.getDocbase() != null
                    && !props.getDocbase().isBlank()) {
                sessionFactory.execute(sm, props.getDocbase(), session -> {
                    log.info("DFC 시작 연결 테스트 성공: {}", session.getDocbaseName());
                    return null;
                });
            }
            return sm;
        } catch (DfException e) {
            throw new IllegalStateException("DFC 세션 매니저 초기화 실패", e);
        }
    }
}
