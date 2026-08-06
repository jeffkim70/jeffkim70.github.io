package co.kits.posco.gemini.dfc;

import co.kits.posco.gemini.config.ConnectorProperties;
import com.documentum.com.DfClientX;
import com.documentum.com.IDfClientX;
import com.documentum.fc.client.IDfClient;
import com.documentum.fc.client.IDfSessionManager;
import com.documentum.fc.common.IDfLoginInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * DFC 세션 매니저 구성.
 *
 * dfc.jar 는 컴파일(provided) 의존성이며, 런타임엔 dfc-lib/ 전체를
 * loader.path 로 클래스패스에 올려야 실제 접속이 동작한다.
 * (docbroker 설정은 클래스패스 루트의 dfc.properties 를 DFC 가 자동으로 읽음)
 */
@Slf4j
@Configuration
public class DfcConfig {

    private final ConnectorProperties props;

    public DfcConfig(ConnectorProperties props) {
        this.props = props;
    }

    /**
     * 리포지토리 identity 가 설정된 세션 매니저. 실제 session 획득은
     * 사용 시점에 {@code sm.getSession(docbase)} 로 지연 획득한다.
     */
    @Bean
    public IDfSessionManager dfcSessionManager() {
        try {
            IDfClientX clientX = new DfClientX();
            IDfClient client = clientX.getLocalClient();
            IDfSessionManager sm = client.newSessionManager();

            if (props.getDocbase() != null && props.getUser() != null) {
                IDfLoginInfo login = clientX.getLoginInfo();
                login.setUser(props.getUser());
                login.setPassword(props.getPassword()); // 환경변수 DA_PASS 주입값
                sm.setIdentity(props.getDocbase(), login);
                log.info("DFC 세션 매니저 준비: docbase={}, user={}", props.getDocbase(), props.getUser());
            } else {
                log.warn("DFC docbase/user 미설정 — identity 없이 매니저만 생성(로컬 골격 단계)");
            }

            if (props.isConnectOnStartup() && props.getDocbase() != null) {
                sm.getSession(props.getDocbase()).disconnect();
                log.info("DFC 시작 연결 테스트 성공: {}", props.getDocbase());
            }
            return sm;
        } catch (Exception e) {
            throw new IllegalStateException("DFC 세션 매니저 초기화 실패", e);
        }
    }
}
