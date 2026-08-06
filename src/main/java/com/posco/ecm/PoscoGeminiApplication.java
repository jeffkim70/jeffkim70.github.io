package com.posco.ecm;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * POSCO ECM(Documentum) -> Gemini ETL 커넥터.
 *
 * 백엔드 실행형(standalone executable jar). 내장 서버로 상시 기동하며
 * 헬스체크(/actuator/health)와 수동 트리거(REST)를 제공하고,
 * 큐 폴링 기반 ETL(연동서버 1노드, 다노드 확장 안전)을 수행한다.
 *
 * <p>패키지 표준: {@code com.posco.ecm.<기능명>}.
 */
@SpringBootApplication
@EnableScheduling
public class PoscoGeminiApplication {

    public static void main(String[] args) {
        SpringApplication.run(PoscoGeminiApplication.class, args);
    }
}
