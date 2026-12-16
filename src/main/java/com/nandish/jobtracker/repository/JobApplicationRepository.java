package com.nandish.jobtracker.repository;

import com.nandish.jobtracker.model.ApplicationStatus;
import com.nandish.jobtracker.model.JobApplication;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {

    List<JobApplication> findByStatus(ApplicationStatus status);

    List<JobApplication> findByCompanyContainingIgnoreCase(String company);

    List<JobApplication> findByVisaSponsorshipTrue();

    List<JobApplication> findByStatusAndVisaSponsorshipTrue(ApplicationStatus status);
}
