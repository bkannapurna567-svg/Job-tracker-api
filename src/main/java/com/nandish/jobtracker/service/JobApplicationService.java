package com.nandish.jobtracker.service;

import com.nandish.jobtracker.exception.NotFoundException;
import com.nandish.jobtracker.model.ApplicationStatus;
import com.nandish.jobtracker.model.JobApplication;
import com.nandish.jobtracker.repository.JobApplicationRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Business rules live here, not in the controller:
 * - salaryMin must not exceed salaryMax
 * - updates stamp updatedAt and never overwrite createdAt
 * - filters are combined in one place so the controller stays thin
 */
@Service
@Transactional
public class JobApplicationService {

    private final JobApplicationRepository repository;

    public JobApplicationService(JobApplicationRepository repository) {
        this.repository = repository;
    }

    public JobApplication create(JobApplication application) {
        validateSalary(application);
        application.setCreatedAt(LocalDateTime.now());
        application.setUpdatedAt(LocalDateTime.now());
        return repository.save(application);
    }

    @Transactional(readOnly = true)
    public List<JobApplication> list(String status, String company, Boolean visaSponsorship) {
        if (status != null) {
            ApplicationStatus parsed = parseStatus(status);
            if (Boolean.TRUE.equals(visaSponsorship)) {
                return repository.findByStatusAndVisaSponsorshipTrue(parsed);
            }
            return repository.findByStatus(parsed);
        }
        if (company != null && !company.isBlank()) {
            return repository.findByCompanyContainingIgnoreCase(company);
        }
        if (Boolean.TRUE.equals(visaSponsorship)) {
            return repository.findByVisaSponsorshipTrue();
        }
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public JobApplication getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Job application not found: " + id));
    }

    public JobApplication update(Long id, JobApplication updated) {
        JobApplication existing = getById(id);
        validateSalary(updated);
        existing.setCompany(updated.getCompany());
        existing.setRoleTitle(updated.getRoleTitle());
        existing.setLocation(updated.getLocation());
        existing.setStatus(updated.getStatus());
        existing.setRemoteType(updated.getRemoteType());
        existing.setVisaSponsorship(updated.isVisaSponsorship());
        existing.setSalaryMin(updated.getSalaryMin());
        existing.setSalaryMax(updated.getSalaryMax());
        existing.setCurrency(updated.getCurrency());
        existing.setAppliedDate(updated.getAppliedDate());
        existing.setNotes(updated.getNotes());
        existing.setUpdatedAt(LocalDateTime.now());
        return repository.save(existing);
    }

    public JobApplication updateStatus(Long id, ApplicationStatus status) {
        JobApplication existing = getById(id);
        existing.setStatus(status);
        existing.setUpdatedAt(LocalDateTime.now());
        return repository.save(existing);
    }

    public void delete(Long id) {
        JobApplication existing = getById(id);
        repository.delete(existing);
    }

    private void validateSalary(JobApplication application) {
        if (application.getSalaryMin() != null && application.getSalaryMax() != null
                && application.getSalaryMin() > application.getSalaryMax()) {
            throw new IllegalArgumentException("salaryMin must not be greater than salaryMax");
        }
    }

    private ApplicationStatus parseStatus(String status) {
        try {
            return ApplicationStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Unknown status: " + status);
        }
    }
}
