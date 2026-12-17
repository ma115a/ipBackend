package net.etfbl.Project.dto;

public class EnrolledStudentDTO {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private Long internshipId;
    private String internshipTitle;

    public EnrolledStudentDTO() {
    }

    public EnrolledStudentDTO(Long studentId, String firstName, String lastName, String email, Long internshipId,
            String internshipTitle) {
        this.id = studentId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.internshipId = internshipId;
        this.internshipTitle = internshipTitle;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long studentId) {
        this.id = studentId;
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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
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
}
