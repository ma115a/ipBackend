package net.etfbl.Project.dto;

import java.time.LocalDateTime;

public class ApplicationDTO {

    private Long id;
    private Long studentId;
    private String studentName;
    private Long internshipId;
    private String internshipTitle;
    private String status;
    private LocalDateTime applicationDate;

    public ApplicationDTO(Long id, Long studentId, String studentName, Long internshipId, String internshipTitle,
            String status, LocalDateTime applicationDate) {
        this.id = id;
        this.studentId = studentId;
        this.studentName = studentName;
        this.internshipId = internshipId;
        this.internshipTitle = internshipTitle;
        this.status = status;
        this.applicationDate = applicationDate;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public ApplicationDTO() {

    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public Long getInternshipId() {
        return internshipId;
    }

    public void setInternshipId(Long internshipId) {
        this.internshipId = internshipId;
    }

    public String getInternshipTitle() {
        return internshipTitle;
    }

    public void setInternshipTitle(String internshipTitle) {
        this.internshipTitle = internshipTitle;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getApplicationDate() {
        return applicationDate;
    }

    public void setApplicationDate(LocalDateTime applicationDate) {
        this.applicationDate = applicationDate;
    }

}
