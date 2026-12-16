package com.nandish.jobtracker;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.nandish.jobtracker.model.ApplicationStatus;
import com.nandish.jobtracker.model.JobApplication;
import com.nandish.jobtracker.repository.JobApplicationRepository;
import com.nandish.jobtracker.service.JobApplicationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class JobApplicationServiceTest {

    @Autowired
    private JobApplicationService service;

    @Autowired
    private JobApplicationRepository repository;

    @Test
    void createAndFindByStatus() {
        JobApplication application = new JobApplication("BeaconFire", "Junior Java Developer");
        application.setLocation("Central NJ, USA");
        application.setRemoteType("HYBRID");
        application.setVisaSponsorship(true);

        JobApplication saved = service.create(application);

        assertThat(saved.getId()).isNotNull();
        assertThat(service.list("APPLIED", null, null)).contains(saved);
        assertThat(service.list(null, null, true)).contains(saved);
    }

    @Test
    void salaryMinGreaterThanSalaryMaxIsRejected() {
        JobApplication application = new JobApplication("Example Co", "Junior Java Developer");
        application.setSalaryMin(80000);
        application.setSalaryMax(65000);

        assertThatThrownBy(() -> service.create(application))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("salaryMin");
    }

    @Test
    void updateStatusMovesAnApplicationForward() {
        JobApplication saved = service.create(
                new JobApplication("Example Co", "Junior Java Developer"));

        JobApplication updated = service.updateStatus(saved.getId(), ApplicationStatus.INTERVIEW);

        assertThat(updated.getStatus()).isEqualTo(ApplicationStatus.INTERVIEW);
        assertThat(repository.findById(saved.getId())).isPresent();
    }
}
