package com.nandish.jobtracker.model;

/** Lifecycle of a job application, from first application to a final outcome. */
public enum ApplicationStatus {
    APPLIED,
    INTERVIEW,
    OFFER,
    REJECTED,
    WITHDRAWN
}
