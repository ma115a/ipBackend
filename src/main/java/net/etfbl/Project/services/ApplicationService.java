package net.etfbl.Project.services;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import net.etfbl.Project.config.Errors;
import net.etfbl.Project.dto.ApplicationDTO;
import net.etfbl.Project.dto.ApplicationDetailsDTO;
import net.etfbl.Project.model.Application;
import net.etfbl.Project.model.ApplicationStatus;
import net.etfbl.Project.model.Internship;
import net.etfbl.Project.model.Role;
import net.etfbl.Project.model.Student;
import net.etfbl.Project.repository.ApplicationRepository;
import net.etfbl.Project.repository.InternshipRepository;
import net.etfbl.Project.repository.StudentRepository;
import net.etfbl.Project.security.AuthUser;

@Service
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final StudentRepository studentRepository;
    private final InternshipRepository internshipRepository;

    public ApplicationService(ApplicationRepository applicationRepository, StudentRepository studentRepository,
            InternshipRepository internshipRepository) {
        this.applicationRepository = applicationRepository;
        this.studentRepository = studentRepository;
        this.internshipRepository = internshipRepository;
    }

    private ApplicationDTO mapToDTO(Application app) {
        String studentName = app.getStudent().getFirstName() + " " + app.getStudent().getLastName();
        return new ApplicationDTO(
                app.getId(),
                app.getStudent().getId(),
                studentName,
                app.getInternship().getId(),
                app.getInternship().getTitle(),
                app.getStatus().name(),
                app.getApplicationDate());
    }

    public List<ApplicationDTO> getAllApplications() {
        return applicationRepository.findAll().stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    /** Applications for one internship. Companies only see their own internships; faculty sees all. */
    public List<ApplicationDTO> getApplicationsByInternshipId(Long internshipId, AuthUser caller) {
        Internship internship = internshipRepository.findById(internshipId)
                .orElseThrow(() -> Errors.notFound("Internship not found!"));
        if (caller.is(Role.COMPANY) && !internship.getCompany().getId().equals(caller.entityId())) {
            throw Errors.forbidden("This internship belongs to another company!");
        }
        return applicationRepository.findByInternshipId(internshipId).stream().map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<ApplicationDTO> getApplicationsByCompanyId(Long companyId) {
        return applicationRepository.findByInternshipCompanyId(companyId).stream().map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<ApplicationDTO> getApplicationsByStudentIdAndStatus(Long studentId, ApplicationStatus status) {
        return applicationRepository.findByStudentId(studentId).stream()
                .filter(app -> status == null || app.getStatus() == status)
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Application details including the applicant's CV. Visible to the company that owns the
     * internship, to faculty, and to the applicant.
     */
    public ApplicationDetailsDTO getApplicationDetails(Long applicationId, AuthUser caller) {
        Application app = applicationRepository.findById(applicationId)
                .orElseThrow(() -> Errors.notFound("Application not found!"));

        boolean allowed = switch (caller.role()) {
            case FACULTY -> true;
            case COMPANY -> app.getInternship().getCompany().getId().equals(caller.entityId());
            case STUDENT -> app.getStudent().getId().equals(caller.entityId());
        };
        if (!allowed) {
            throw Errors.forbidden("You are not allowed to view this application!");
        }

        Student s = app.getStudent();

        ApplicationDetailsDTO details = new ApplicationDetailsDTO();
        details.setApplicationId(app.getId());
        details.setStatus(app.getStatus().name());
        details.setApplicationDate(app.getApplicationDate());

        details.setStudentId(s.getId());
        details.setFirstName(s.getFirstName());
        details.setLastName(s.getLastName());
        details.setCvText(s.getCvText());
        details.setEducationDetails(s.getEducationDetails());
        details.setWorkExperience(s.getWorkExperience());
        details.setSkills(s.getSkills());
        details.setInterests(s.getInterests());

        return details;
    }

    public Application applyForInternship(Long studentId, Long internshipId) {
        if (internshipId == null) {
            throw Errors.badRequest("internshipId is required!");
        }
        if (applicationRepository.existsByStudentIdAndInternshipId(studentId, internshipId)) {
            throw Errors.conflict("You already applied for this internship!");
        }

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> Errors.notFound("Student not found"));

        Internship internship = internshipRepository.findById(internshipId)
                .orElseThrow(() -> Errors.notFound("Internship not found!"));

        if (!internship.isActive() || internship.getCompany() == null || !internship.getCompany().isApproved()) {
            throw Errors.badRequest("This internship is not open for applications!");
        }

        Application application = new Application();
        application.setStudent(student);
        application.setInternship(internship);

        try {
            return applicationRepository.saveAndFlush(application);
        } catch (DataIntegrityViolationException e) {
            // two simultaneous requests; the unique constraint caught the second one
            throw Errors.conflict("You already applied for this internship!");
        }
    }

    public void updateApplicationStatus(Long applicationId, String status, Long companyId) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> Errors.notFound("Application not found!"));

        if (!application.getInternship().getCompany().getId().equals(companyId)) {
            throw Errors.forbidden("You are not authorized to update this application!");
        }

        if (status == null) {
            throw Errors.badRequest("Status is required!");
        }
        try {
            application.setStatus(ApplicationStatus.valueOf(status.trim().toUpperCase(Locale.ROOT)));
        } catch (IllegalArgumentException e) {
            throw Errors.badRequest("Invalid status provided!");
        }
        applicationRepository.save(application);
    }
}
