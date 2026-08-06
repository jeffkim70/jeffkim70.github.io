package com.posco.ecm.acl;

/**
 * Vertex AI Search aclInfo 의 principal 1개.
 * user_id = 이메일(google.subject), group_id = google.groups (협의항목 A).
 */
public record Principal(Type type, String id) {

    public enum Type { USER, GROUP }

    public static Principal user(String email)  { return new Principal(Type.USER, email); }
    public static Principal group(String groupId) { return new Principal(Type.GROUP, groupId); }
}
