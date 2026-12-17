package net.etfbl.Project.services;

import java.util.List;

import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import net.etfbl.Project.config.Errors;
import net.etfbl.Project.dto.InternshipDTO;
import net.etfbl.Project.model.Application;
import net.etfbl.Project.model.Company;
import net.etfbl.Project.model.Internship;
import net.etfbl.Project.repository.AiRecommendationRepository;
import net.etfbl.Project.repository.ApplicationRepository;
import net.etfbl.Project.repository.DailyLogRepository;
import net.etfbl.Project.repository.InternshipRepository;

@Service
@Transactional
public class InternshipService {

    private final InternshipRepository internshipRepository;
    private final ApplicationRepository applicationRepository;
    private final DailyLogRepository dailyLogRepository;
    private final AiRecommendationRepository recommendationRepository;

    public InternshipService(InternshipRepository internshipRepository, ApplicationRepository applicationRepository,
            DailyLogRepository dailyLogRepository, AiRecommendationRepository recommendationRepository) {
        this.internshipRepository = internshipRepository;
        this.applicationRepository = applicationRepository;
        this.dailyLogRepository = dailyLogRepository;
        this.recommendationRepository = recommendationRepository;
    }

    public List<Internship> getAll() {
        return internshipRepository.findAll();
    }

    public List<Internship> getAllWithCompanies() {
        return internshipRepository.findAllWithCompany();
    }

    public List<InternshipDTO> getAvailableInternshipsForStudent(Long studentId) {
        return internshipRepository.findAvailableInternships(studentId)
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    public List<Internship> findByCompanyId(Long companyId) {
        return internshipRepository.findByCompanyId(companyId);
    }

    public Internship findById(Long internshipId) {
        return internshipRepository.findById(internshipId)
                .orElseThrow(() -> Errors.notFound("Internship not found"));
    }

    /** Loads the internship and checks that it belongs to the given company. */
    public Internship findOwnedBy(Long internshipId, Long companyId) {
        Internship internship = findById(internshipId);
        if (internship.getCompany() == null || !internship.getCompany().getId().equals(companyId)) {
            throw Errors.forbidden("This internship belongs to another company!");
        }
        return internship;
    }

    public Internship create(Internship internship, Company company) {
        internship.setId(null);
        internship.setCompany(company);
        internship.setActive(true);
        return internshipRepository.save(internship);
    }

    public void delete(Long internshipId, Long companyId) {
        Internship internship = findOwnedBy(internshipId, companyId);
        recommendationRepository.deleteByInternshipId(internshipId);
        dailyLogRepository.deleteByInternshipId(internshipId);
        applicationRepository.deleteByInternshipId(internshipId);
        internshipRepository.delete(internship);
    }

    public List<Application> getApplicationsForInternship(Long internshipId) {
        return applicationRepository.findByInternshipId(internshipId);
    }

    public Internship update(Long internshipId, Internship internship, Long companyId) {
        Internship existing = findOwnedBy(internshipId, companyId);

        existing.setTitle(internship.getTitle());
        existing.setDescription(internship.getDescription());
        existing.setTechnologies(internship.getTechnologies());
        existing.setStartDate(internship.getStartDate());
        existing.setEndDate(internship.getEndDate());
        existing.setRequirements(internship.getRequirements());
        existing.setActive(internship.isActive());

        return internshipRepository.save(existing);
    }

    public InternshipDTO mapToDTO(Internship i) {
        InternshipDTO dto = new InternshipDTO();
        dto.setId(i.getId());
        dto.setTitle(i.getTitle());
        dto.setDescription(i.getDescription());
        dto.setTechnologies(i.getTechnologies());
        dto.setStartDate(i.getStartDate());
        dto.setEndDate(i.getEndDate());
        dto.setRequirements(i.getRequirements());
        dto.setActive(i.isActive());

        if (i.getCompany() != null) {
            dto.setCompanyId(i.getCompany().getId());
            dto.setCompanyName(i.getCompany().getCompanyName());
        }

        return dto;
    }
}
