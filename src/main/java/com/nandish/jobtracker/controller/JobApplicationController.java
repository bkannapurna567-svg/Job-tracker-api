package com.nandish.jobtracker.controller;

import com.nandish.jobtracker.model.ApplicationStatus;
import com.nandish.jobtracker.model.JobApplication;
import com.nandish.jobtracker.service.JobApplicationService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/applications")
public class JobApplicationController {

    private final JobApplicationService service;

    public JobApplicationController(JobApplicationService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<JobApplication> create(@Valid @RequestBody JobApplication application) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(application));
    }

    @GetMapping
    public List<JobApplication> list(
            @RequestParam(name = "status", required = false) String status,
            @RequestParam(name = "company", required = false) String company,
            @RequestParam(name = "visaSponsorship", required = false) Boolean visaSponsorship) {
        return service.list(status, company, visaSponsorship);
    }

    @GetMapping("/{id}")
    public JobApplication getById(@PathVariable(name = "id") Long id) {
        return service.getById(id);
    }

    @PutMapping("/{id}")
    public JobApplication update(@PathVariable(name = "id") Long id, @Valid @RequestBody JobApplication updated) {
        return service.update(id, updated);
    }

    @PatchMapping("/{id}/status")
    public JobApplication updateStatus(@PathVariable(name = "id") Long id, @RequestBody Map<String, String> body) {
        ApplicationStatus status = ApplicationStatus.valueOf(body.get("status").toUpperCase());
        return service.updateStatus(id, status);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable(name = "id") Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
