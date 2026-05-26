package net.etfbl.Project.dto;

import java.time.LocalDateTime;

public class ApplicationDetailsDTO {

    private Long applicationId;
    private String status;
    private LocalDateTime applicationDate;

    private Long studentId;
    private String firstName;
    private String lastName;
    private String cvText;
    private String educationDetails;
    private String workExperience;
    private String skills;
    private String interests;

    public ApplicationDetailsDTO(Long applicationId, String status, LocalDateTime applicationDate, Long studentId,
            String firstName, String lastName, String cvText, String educationDetails, String workExperience,
            String skills, String interests) {
        this.applicationId = applicationId;
        this.status = status;
        this.applicationDate = applicationDate;
        this.studentId = studentId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.cvText = cvText;
        this.educationDetails = educationDetails;
        this.workExperience = workExperience;
        this.skills = skills;
        this.interests = interests;
    }

    public ApplicationDetailsDTO() {
    }

    public Long getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(Long applicationId) {
        this.applicationId = applicationId;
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

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getCvText() {
        return cvText;
    }

    public void setCvText(String cvText) {
        this.cvText = cvText;
    }

    public String getEducationDetails() {
        return educationDetails;
    }

    public void setEducationDetails(String educationDetails) {
        this.educationDetails = educationDetails;
    }

    public String getWorkExperience() {
        return workExperience;
    }

    public void setWorkExperience(String workExperience) {
        this.workExperience = workExperience;
    }

    public String getSkills() {
        return skills;
    }

    public void setSkills(String skills) {
        this.skills = skills;
    }

    public String getInterests() {
        return interests;
    }

    public void setInterests(String interests) {
        this.interests = interests;
    }

}
