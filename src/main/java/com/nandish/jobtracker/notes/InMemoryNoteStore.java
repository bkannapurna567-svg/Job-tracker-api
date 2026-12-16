package com.nandish.jobtracker.notes;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

/**
 * Thread-safe in-memory document store (ConcurrentHashMap).
 * Behaves like a tiny document database: documents are stored by id,
 * can carry arbitrary string fields, and are looked up by application id.
 * Data is lost on restart — that is intentional for a demo, and is
 * stated in the README. For production, swap this class for a real
 * document store such as MongoDB, keeping the same methods.
 */
@Component
public class InMemoryNoteStore {

    private final Map<String, NoteDocument> store = new ConcurrentHashMap<>();

    public NoteDocument save(Long applicationId, String title, String body,
                             Map<String, String> fields) {
        String id = UUID.randomUUID().toString();
        NoteDocument document = new NoteDocument(
                id, applicationId, title, body,
                fields == null ? Map.of() : Map.copyOf(fields),
                LocalDateTime.now());
        store.put(id, document);
        return document;
    }

    public Optional<NoteDocument> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    public List<NoteDocument> findByApplicationId(Long applicationId) {
        return store.values().stream()
                .filter(document -> document.applicationId().equals(applicationId))
                .sorted((a, b) -> b.createdAt().compareTo(a.createdAt()))
                .collect(Collectors.toList());
    }

    public List<NoteDocument> findAll() {
        return List.copyOf(store.values());
    }

    public boolean delete(String id) {
        return store.remove(id) != null;
    }
}
