package com.nandish.jobtracker.notes;

import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/applications/{applicationId}/notes")
public class NoteController {

    private final InMemoryNoteStore store;

    public NoteController(InMemoryNoteStore store) {
        this.store = store;
    }

    @PostMapping
    public ResponseEntity<NoteDocument> create(
            @PathVariable Long applicationId,
            @RequestBody Map<String, Object> body) {
        String title = String.valueOf(body.getOrDefault("title", ""));
        String noteBody = String.valueOf(body.getOrDefault("body", ""));
        @SuppressWarnings("unchecked")
        Map<String, String> fields = body.get("fields") instanceof Map<?, ?>
                ? (Map<String, String>) body.get("fields")
                : Map.of();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(store.save(applicationId, title, noteBody, fields));
    }

    @GetMapping
    public List<NoteDocument> list(@PathVariable Long applicationId) {
        return store.findByApplicationId(applicationId);
    }

    @DeleteMapping("/{noteId}")
    public ResponseEntity<Void> delete(@PathVariable String noteId) {
        return store.delete(noteId)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}
