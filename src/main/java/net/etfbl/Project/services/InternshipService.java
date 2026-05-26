package net.etfbl.Project.services;

import java.util.List;

import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import net.etfbl.Project.dto.InternshipDTO;
import net.etfbl.Project.model.Application;
import net.etfbl.Project.model.Internship;
import net.etfbl.Project.repository.ApplicationRepository;
import net.etfbl.Project.repository.InternshipRepository;

@Service
@Transactional
public class InternshipService {

    private final InternshipRepository internshipRepository;
    private final ApplicationRepository applicationRepository;

    public InternshipService(InternshipRepository internshipRepository, ApplicationRepository applicationRepository) {
        this.internshipRepository = internshipRepository;
        this.applicationRepository = applicationRepository;
    }

    public List<Internship> getAll() {
        return internshipRepository.findAll();
    }

    public List<Internship> getAllWithCompanies() {

        return internshipRepository.findAllWithCompany();
    }

    public List<Internship> findByCompanyId(Long companyId) {
        return internshipRepository.findByCompanyId(companyId);
    }

    public Internship findById(Long internshipId) {
        return internshipRepository.findById(internshipId)
                .orElseThrow(() -> new RuntimeException("Internship not found"));
    }

    public Internship save(Internship internship) {
        return internshipRepository.save(internship);
    }

    public void delete(Long internshipId) {
        internshipRepository.deleteById(internshipId);
    }

    public List<Application> getApplicationsForInternship(Long internshipId) {
        return applicationRepository.findByInternshipId(internshipId);
    }

    public Internship update(Long internshipId, Internship internship) {

        Internship existing = internshipRepository.findById(internshipId)
                .orElseThrow(() -> new RuntimeException("Internship not found"));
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
