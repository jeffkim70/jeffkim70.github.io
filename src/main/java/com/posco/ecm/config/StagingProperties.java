package com.posco.ecm.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 온프렘 스테이징 디스크 설정({@code connector.staging.*}).
 *
 * <p>Load 모델(07-20 회의 확정): 이 경로에 콘텐츠 + 메타 사이드카를 쓰면
 * <b>Google이 여기서 수거(Pull)</b>해 GCP로 업로드·색인한다. KITS는 GCS/Vertex API를
 * 직접 다루지 않는다.
 */
@Component
@ConfigurationProperties(prefix = "connector.staging")
public class StagingProperties {

    /** 스테이징 디스크 경로. Docker 마운트 예: {@code /app/staging}(포스코 운영은 2TB 디스크). */
    private String dir = "./staging";

    public String getDir() {
        return dir;
    }

    public void setDir(String dir) {
        this.dir = dir;
    }
}
