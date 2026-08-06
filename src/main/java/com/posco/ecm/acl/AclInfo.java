package com.posco.ecm.acl;

import java.util.List;

/**
 * Vertex AI Search {@code acl_info.readers.principals} 로 넘어갈 허용자 목록.
 * 문서 쪽 절반(누가 읽을 수 있나) — 질의자 신원 토큰과 대조되어 필터링.
 */
public record AclInfo(List<Principal> readers) {

    /** Vertex import 상한: 문서당 reader ≤ 3000 (신원연동 §4). */
    public static final int MAX_READERS = 3000;
}
