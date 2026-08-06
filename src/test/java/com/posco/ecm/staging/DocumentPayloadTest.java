package com.posco.ecm.staging;

import com.posco.ecm.acl.AclInfo;
import com.posco.ecm.acl.Principal;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class DocumentPayloadTest {

    @Test
    @SuppressWarnings("unchecked")
    void 사이드카_구조에_content와_aclInfo_principals가_포함() {
        AclInfo acl = new AclInfo(List.of(
                Principal.user("alice@posco.com"),
                Principal.group("hr_group")
        ));
        DocumentPayload payload = new DocumentPayload(
                "0900001", "0900001", "application/pdf",
                acl, Map.of("title", "품질보고서"));

        Map<String, Object> doc = payload.toSidecar();

        assertThat(doc.get("id")).isEqualTo("0900001");

        Map<String, Object> content = (Map<String, Object>) doc.get("content");
        assertThat(content.get("fileName")).isEqualTo("0900001");
        assertThat(content.get("mimeType")).isEqualTo("application/pdf");

        Map<String, Object> aclInfo = (Map<String, Object>) doc.get("aclInfo");
        List<Map<String, Object>> readers = (List<Map<String, Object>>) aclInfo.get("readers");
        List<Map<String, String>> principals =
                (List<Map<String, String>>) readers.get(0).get("principals");

        assertThat(principals).containsExactlyInAnyOrder(
                Map.of("userId", "alice@posco.com"),
                Map.of("groupId", "hr_group")
        );
    }
}
