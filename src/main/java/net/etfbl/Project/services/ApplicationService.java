package net.etfbl.Project.services;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import net.etfbl.Project.dto.ApplicationDTO;
import net.etfbl.Project.dto.ApplicationDetailsDTO;
import net.etfbl.Project.dto.ApplicationRequest;
import net.etfbl.Project.model.Application;
import net.etfbl.Project.model.Internship;
import net.etfbl.Project.model.Student;
import net.etfbl.Project.repository.ApplicationRepository;
import net.etfbl.Project.repository.InternshipRepository;
import net.etfbl.Project.repository.StudentRepository;

@Service
public class ApplicationService {

    private ApplicationRepository applicationRepository;
    private StudentRepository studentRepository;
    private InternshipRepository internshipRepository;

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

    public List<ApplicationDTO> getApplicationsByInternshipId(Long internshipId) {
        return applicationRepository.findByInternshipId(internshipId).stream().map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<ApplicationDTO> getApplicationsByCompanyId(Long companyId) {
        return applicationRepository.findByInternshipCompanyId(companyId).stream().map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public ApplicationDetailsDTO getApplicationDetails(Long applicationId) {

        Application app = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("Application not found!"));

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

    public Application applyForInternship(ApplicationRequest request) {
        if (applicationRepository.existsByStudentIdAndInternshipId(request.getStudentId(), request.getInternshipId())) {
            throw new RuntimeException("You already applied for this internship!");
        }

        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() -> new RuntimeException("Student not found"));

        Internship internship = internshipRepository.findById(request.getInternshipId())
                .orElseThrow(() -> new RuntimeException("Internship not found!"));

        Application application = new Application();
        application.setStudent(student);
        application.setInternship(internship);

        return applicationRepository.save(application);

    }

    public void updateApplicationStatus(Long applicationId, String status, Long companyId) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("Application not found!"));

        if (!application.getInternship().getCompany().getId().equals(companyId)) {
            throw new RuntimeException("You are not authorized to update this application!");
        }

        try {
            net.etfbl.Project.model.ApplicationStatus newStatus = net.etfbl.Project.model.ApplicationStatus
                    .valueOf(status.toUpperCase());
            application.setStatus(newStatus);
            applicationRepository.save(application);
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid status provided!");
        }
    }
}
