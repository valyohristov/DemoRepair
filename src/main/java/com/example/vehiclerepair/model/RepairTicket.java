package com.example.vehiclerepair.model;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "vr_repair_tickets")
public class RepairTicket {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "vehicle_identifier", nullable = false)
    private String vehicleIdentifier;

    @Column(name = "problem_description", nullable = false, length = 2000)
    private String problemDescription;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private RepairTicketStatus status = RepairTicketStatus.SUBMITTED;

    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "submitted_by_id", nullable = false)
    private Person submittedBy;

    @Column(name = "completion_note", length = 2000)
    private String completionNote;

    @Column(name = "completion_reported_at")
    private Instant completionReportedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "completion_reported_by_id")
    private Person completionReportedBy;

    @Column(name = "acceptance_note", length = 2000)
    private String acceptanceNote;

    @Column(name = "accepted_at")
    private Instant acceptedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "accepted_by_id")
    private Person acceptedBy;

    @Column(name = "decline_note", length = 2000)
    private String declineNote;

    @Column(name = "declined_at")
    private Instant declinedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "declined_by_id")
    private Person declinedBy;

    public RepairTicket() {}

    public RepairTicket(String vehicleIdentifier, String problemDescription, Person submittedBy) {
        this.vehicleIdentifier = vehicleIdentifier;
        this.problemDescription = problemDescription;
        this.submittedBy = submittedBy;
        this.status = RepairTicketStatus.SUBMITTED;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getVehicleIdentifier() {
        return vehicleIdentifier;
    }

    public void setVehicleIdentifier(String vehicleIdentifier) {
        this.vehicleIdentifier = vehicleIdentifier;
    }

    public String getProblemDescription() {
        return problemDescription;
    }

    public void setProblemDescription(String problemDescription) {
        this.problemDescription = problemDescription;
    }

    public RepairTicketStatus getStatus() {
        return status;
    }

    public void setStatus(RepairTicketStatus status) {
        this.status = status;
    }

    public Person getSubmittedBy() {
        return submittedBy;
    }

    public void setSubmittedBy(Person submittedBy) {
        this.submittedBy = submittedBy;
    }

    public String getCompletionNote() {
        return completionNote;
    }

    public void setCompletionNote(String completionNote) {
        this.completionNote = completionNote;
    }

    public Instant getCompletionReportedAt() {
        return completionReportedAt;
    }

    public void setCompletionReportedAt(Instant completionReportedAt) {
        this.completionReportedAt = completionReportedAt;
    }

    public Person getCompletionReportedBy() {
        return completionReportedBy;
    }

    public void setCompletionReportedBy(Person completionReportedBy) {
        this.completionReportedBy = completionReportedBy;
    }

    public String getAcceptanceNote() {
        return acceptanceNote;
    }

    public void setAcceptanceNote(String acceptanceNote) {
        this.acceptanceNote = acceptanceNote;
    }

    public Instant getAcceptedAt() {
        return acceptedAt;
    }

    public void setAcceptedAt(Instant acceptedAt) {
        this.acceptedAt = acceptedAt;
    }

    public Person getAcceptedBy() {
        return acceptedBy;
    }

    public void setAcceptedBy(Person acceptedBy) {
        this.acceptedBy = acceptedBy;
    }

    public String getDeclineNote() {
        return declineNote;
    }

    public void setDeclineNote(String declineNote) {
        this.declineNote = declineNote;
    }

    public Instant getDeclinedAt() {
        return declinedAt;
    }

    public void setDeclinedAt(Instant declinedAt) {
        this.declinedAt = declinedAt;
    }

    public Person getDeclinedBy() {
        return declinedBy;
    }

    public void setDeclinedBy(Person declinedBy) {
        this.declinedBy = declinedBy;
    }
}
