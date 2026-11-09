package com.campusease.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "approval_workflow_logs")
public class ApprovalWorkflowLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "request_id", nullable = false)
    private CampusRequest request;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "action_by_id", nullable = false)
    private User actionBy;

    @Enumerated(EnumType.STRING)
    private Role actionRole;

    @Enumerated(EnumType.STRING)
    private Status previousStatus;

    @Enumerated(EnumType.STRING)
    private Status newStatus;

    @Column(length = 1000)
    private String comments;

    private String digitalSignatureStamp;

    private LocalDateTime timestamp;

    public ApprovalWorkflowLog() {
        this.timestamp = LocalDateTime.now();
    }

    public ApprovalWorkflowLog(CampusRequest request, User actionBy, Role actionRole, Status previousStatus, Status newStatus, String comments, String digitalSignatureStamp) {
        this.request = request;
        this.actionBy = actionBy;
        this.actionRole = actionRole;
        this.previousStatus = previousStatus;
        this.newStatus = newStatus;
        this.comments = comments;
        this.digitalSignatureStamp = digitalSignatureStamp;
        this.timestamp = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public CampusRequest getRequest() {
        return request;
    }

    public void setRequest(CampusRequest request) {
        this.request = request;
    }

    public User getActionBy() {
        return actionBy;
    }

    public void setActionBy(User actionBy) {
        this.actionBy = actionBy;
    }

    public Role getActionRole() {
        return actionRole;
    }

    public void setActionRole(Role actionRole) {
        this.actionRole = actionRole;
    }

    public Status getPreviousStatus() {
        return previousStatus;
    }

    public void setPreviousStatus(Status previousStatus) {
        this.previousStatus = previousStatus;
    }

    public Status getNewStatus() {
        return newStatus;
    }

    public void setNewStatus(Status newStatus) {
        this.newStatus = newStatus;
    }

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }

    public String getDigitalSignatureStamp() {
        return digitalSignatureStamp;
    }

    public void setDigitalSignatureStamp(String digitalSignatureStamp) {
        this.digitalSignatureStamp = digitalSignatureStamp;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}
