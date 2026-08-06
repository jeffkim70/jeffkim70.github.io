package com.posco.ecm.staging;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.posco.ecm.acl.AclInfo;
import com.posco.ecm.config.StagingProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

/**
 * 복호화·변환된 평문 콘텐츠와 메타(ACL 포함) 사이드카를
 * <b>연계서버의 온프렘 스테이징 디스크</b>에 파일로 쓴다.
 *
 * <p>Load 모델(07-20 회의 확정): KITS는 지정 디스크에 파일을 쓰기만 하고,
 * <b>Google이 이 디스크에서 수거해 GCP로 업로드·색인</b>한다(Pull). KITS는 GCS·Vertex API를
 * 직접 다루지 않는다.
 *
 * <p>산출물(문서 1건):
 * <ul>
 *   <li>{@code <dir>/<objectId>}          — 평문(변환본) 콘텐츠</li>
 *   <li>{@code <dir>/<objectId>.meta.json} — 메타 + aclInfo 사이드카</li>
 * </ul>
 * TODO(확정 대기): 사이드카 포맷·수거 완료 신호는 Google 수거 스펙 확정 후 조정.
 */
@Component
public class StagingWriter {

    private static final Logger log = LoggerFactory.getLogger(StagingWriter.class);
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final Path stagingDir;

    public StagingWriter(StagingProperties props) {
        this.stagingDir = Path.of(props.getDir());
    }

    /**
     * 콘텐츠 + 메타 사이드카를 스테이징 디스크에 기록.
     *
     * @return 기록된 콘텐츠 파일 경로
     */
    public String write(String objectId, byte[] content, String contentType,
                        AclInfo acl, Map<String, Object> metadata) {
        try {
            Files.createDirectories(stagingDir);

            Path contentFile = stagingDir.resolve(objectId);
            Files.write(contentFile, content);

            DocumentPayload payload = new DocumentPayload(
                    objectId, contentFile.getFileName().toString(), contentType, acl, metadata);
            Path metaFile = stagingDir.resolve(objectId + ".meta.json");
            MAPPER.writeValue(metaFile.toFile(), payload.toSidecar());

            log.debug("스테이징 기록 {} (+{}.meta.json)", contentFile, objectId);
            return contentFile.toString();
        } catch (IOException e) {
            throw new IllegalStateException("스테이징 쓰기 실패 id=" + objectId, e);
        }
    }
}
