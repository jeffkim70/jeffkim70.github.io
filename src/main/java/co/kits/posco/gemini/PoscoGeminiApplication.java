package co.kits.posco.gemini;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * POSCO ECM(Documentum) -> Gemini ETL 커넥터.
 *
 * 백엔드 실행형(standalone executable jar). 내장 서버로 상시 기동하며
 * 헬스체크(/actuator/health)와 수동 트리거(REST)를 제공하고,
 * 스케줄 기반 ETL 을 수행한다.
 */
@SpringBootApplication
@EnableScheduling
public class PoscoGeminiApplication {

    public static void main(String[] args) {
        SpringApplication.run(PoscoGeminiApplication.class, args);
    }
}
