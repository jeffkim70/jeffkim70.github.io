package com.posco.ecm.queue;

import com.posco.ecm.config.QueueProperties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

/**
 * 색인 큐 테이블(Oracle) 접근. 신규(NEW) 문서 원자적 클레임 + 상태 갱신.
 *
 * <p><b>수평 확장 안전성</b>: 연계서버는 초기 <b>1노드</b>로 배포되지만, 향후 N노드로 확장해도
 * 여러 노드가 같은 문서를 중복 처리하지 않도록 <b>원자적 클레임</b>으로 설계한다
 * (`FOR UPDATE SKIP LOCKED` — 다른 노드가 잠근 행은 건너뜀). 단일 노드 배포에서도 그대로 동작.
 *
 * <p>{@code connector.queue.enabled=true} 일 때만 빈 생성(Oracle DataSource 필요).
 *
 * <p>TODO(착수): 실제 큐 테이블 스키마 확정 후 컬럼명 매핑 (포스코 ECM 큐 설계).
 * 컬럼 가정: OBJECT_ID, DOC_STATE, ENQUEUED_AT, UPDATED_AT.
 * 행 제한 형태(setMaxRows vs FETCH FIRST)와 SKIP LOCKED는 확정 스키마/Oracle 버전에서 검증.
 */
@Repository
@ConditionalOnProperty(prefix = "connector.queue", name = "enabled", havingValue = "true")
public class QueueRepository {

    private final JdbcTemplate jdbc;
    private final String table;
    private final int batchSize;

    public QueueRepository(JdbcTemplate jdbc, QueueProperties props) {
        this.jdbc = Objects.requireNonNull(jdbc, "jdbc");
        this.table = Objects.requireNonNull(props.getTable(), "connector.queue.table");
        this.batchSize = props.getBatchSize();
    }

    /**
     * NEW 배치를 <b>원자적으로 클레임</b>해 PROCESSING으로 전이하고 반환.
     * 같은 트랜잭션에서 잠금→표시→커밋하므로, 동시에 도는 다른 노드는 이 행들을 건너뛴다.
     */
    @Transactional
    public List<QueueItem> claimBatch() {
        String select = """
                SELECT object_id, doc_state, enqueued_at
                FROM %s
                WHERE doc_state = 'NEW'
                ORDER BY enqueued_at
                FOR UPDATE SKIP LOCKED
                """.formatted(table);

        // FETCH FIRST 와 FOR UPDATE 는 Oracle에서 병용 불가 → 드라이버 maxRows 로 배치 제한
        List<QueueItem> claimed = jdbc.query(
                con -> {
                    PreparedStatement ps = con.prepareStatement(select);
                    ps.setMaxRows(batchSize);
                    ps.setFetchSize(batchSize);
                    return ps;
                },
                (rs, i) -> new QueueItem(
                        rs.getString("object_id"),
                        DocState.valueOf(rs.getString("doc_state")),
                        rs.getTimestamp("enqueued_at").toInstant()
                ));

        if (!claimed.isEmpty()) {
            Timestamp now = Timestamp.from(Instant.now());
            String updateSql = Objects.requireNonNull(
                    "UPDATE %s SET doc_state = 'PROCESSING', updated_at = ? WHERE object_id = ?"
                            .formatted(table));
            List<Object[]> args = Objects.requireNonNull(
                    claimed.stream()
                            .map(it -> new Object[]{now, it.objectId()})
                            .toList());
            jdbc.batchUpdate(updateSql, args);
        }
        return claimed;
    }

    /** 처리 종료 상태 전이 (PROCESSING→DONE/FAILED). 재인제스트 방지 플래그. */
    public void updateState(String objectId, DocState state) {
        String sql = Objects.requireNonNull(
                "UPDATE %s SET doc_state = ?, updated_at = ? WHERE object_id = ?".formatted(table));
        jdbc.update(sql, state.name(), Timestamp.from(Instant.now()), objectId);
    }
}
