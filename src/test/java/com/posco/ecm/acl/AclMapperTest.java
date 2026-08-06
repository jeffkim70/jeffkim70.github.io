package com.posco.ecm.acl;

import com.posco.ecm.ecm.EcmDocument;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class AclMapperTest {

    private final AclMapper mapper = new AclMapper();

    @Test
    void READ_이상_user_group만_reader로_매핑() {
        EcmDocument doc = doc(
                new EcmDocument.Accessor("alice", 3, null, false),   // READ user
                new EcmDocument.Accessor("bob", 2, null, false),     // BROWSE → 제외
                new EcmDocument.Accessor("hr_group", 6, null, true), // WRITE group
                new EcmDocument.Accessor("carol", 7, "deny", false)  // 거부 → 제외
        );

        AclInfo acl = mapper.map(doc);

        assertThat(acl.readers()).containsExactlyInAnyOrder(
                Principal.user("alice"),
                Principal.group("hr_group")
        );
    }

    @Test
    void 중복_reader는_제거() {
        EcmDocument doc = doc(
                new EcmDocument.Accessor("alice", 3, null, false),
                new EcmDocument.Accessor("alice", 5, null, false)
        );
        assertThat(mapper.map(doc).readers()).containsExactly(Principal.user("alice"));
    }

    private EcmDocument doc(EcmDocument.Accessor... accessors) {
        return new EcmDocument("0900001", "a.pdf", "application/pdf",
                new byte[0], List.of(accessors), Map.of());
    }
}
