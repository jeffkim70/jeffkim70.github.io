package com.posco.ecm.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 색인 큐 폴링 설정({@code connector.queue.*}).
 *
 * <p>{@code enabled=false}(기본)이면 큐 서브시스템(레포지토리·폴러)이 비활성화되어
 * Oracle 연결 없이도 앱이 기동한다(로컬 골격). 실환경에서 큐를 붙일 때 true + Oracle 설정.
 */
@Component
@ConfigurationProperties(prefix = "connector.queue")
public class QueueProperties {

    /** 큐 서브시스템 활성화 여부. false 면 폴링/DB 미사용(로컬 골격 부팅). */
    private boolean enabled = false;

    /** 색인 큐 테이블명(Oracle). 실제 스키마 확정 후 교체(협의항목). */
    private String table = "ECM_INDEX_QUEUE";

    /** 폴링 주기(ms). */
    private long pollIntervalMs = 30000;

    /** 한 번에 클레임할 배치 크기. */
    private int batchSize = 50;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getTable() {
        return table;
    }

    public void setTable(String table) {
        this.table = table;
    }

    public long getPollIntervalMs() {
        return pollIntervalMs;
    }

    public void setPollIntervalMs(long pollIntervalMs) {
        this.pollIntervalMs = pollIntervalMs;
    }

    public int getBatchSize() {
        return batchSize;
    }

    public void setBatchSize(int batchSize) {
        this.batchSize = batchSize;
    }
}
