package com.nandish.jobtracker.notes;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * A schemaless document, stored in-memory as a key/value document store.
 * This is the NoSQL side of the project, deliberately kept separate from
 * the JPA/SQL side: free-form notes, tags and extra fields that do not
 * need a fixed table, keyed by the job application they belong to.
 */
public record NoteDocument(
        String id,
        Long applicationId,
        String title,
        String body,
        Map<String, String> fields,
        LocalDateTime createdAt) {
}
