package net.etfbl.Project.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import net.etfbl.Project.dto.AiRecommendationDTO;
import net.etfbl.Project.dto.InternshipDTO;
import net.etfbl.Project.model.Internship;
import net.etfbl.Project.security.AuthUser;
import net.etfbl.Project.services.AiRecommendationService;
import net.etfbl.Project.services.CompanyService;
import net.etfbl.Project.services.InternshipService;
import net.etfbl.Project.services.StudentService;

@RestController
@RequestMapping("/api/internships")
public class InternshipController {

    private final CompanyService companyService;
    private final InternshipService internshipService;
    private final AiRecommendationService aiRecommendationService;
    private final StudentService studentService;

    public InternshipController(InternshipService internshipService, CompanyService companyService,
            AiRecommendationService aiRecommendationService, StudentService studentService) {
        this.internshipService = internshipService;
        this.companyService = companyService;
        this.aiRecommendationService = aiRecommendationService;
        this.studentService = studentService;
    }

    @PreAuthorize("hasRole('STUDENT')")
    @GetMapping("/recommendations")
    public ResponseEntity<List<AiRecommendationDTO>> getRecommendations(@AuthenticationPrincipal AuthUser caller) {
        return ResponseEntity.ok(aiRecommendationService.getRecommendationsDTO(studentService.findById(caller.entityId())));
    }

    @GetMapping("/company/{companyId}")
    public ResponseEntity<List<InternshipDTO>> getByCompany(@PathVariable Long companyId) {
        return ResponseEntity.ok(toDTOs(internshipService.findByCompanyId(companyId)));
    }

    @GetMapping("/{internshipId}")
    public ResponseEntity<InternshipDTO> getInternship(@PathVariable Long internshipId) {
        return ResponseEntity.ok(internshipService.mapToDTO(internshipService.findById(internshipId)));
    }

    @PreAuthorize("hasRole('COMPANY')")
    @GetMapping("/company")
    public ResponseEntity<List<InternshipDTO>> getOwnInternships(@AuthenticationPrincipal AuthUser caller) {
        return ResponseEntity.ok(toDTOs(internshipService.findByCompanyId(caller.entityId())));
    }

    @GetMapping
    public ResponseEntity<List<InternshipDTO>> getInternships() {
        return ResponseEntity.ok(toDTOs(internshipService.getAllWithCompanies()));
    }

    @PreAuthorize("hasRole('STUDENT')")
    @GetMapping("/available")
    public ResponseEntity<List<InternshipDTO>> getAvailable(@AuthenticationPrincipal AuthUser caller) {
        return ResponseEntity.ok(internshipService.getAvailableInternshipsForStudent(caller.entityId()));
    }

    @PreAuthorize("hasRole('COMPANY')")
    @PostMapping
    public ResponseEntity<InternshipDTO> create(@AuthenticationPrincipal AuthUser caller,
            @RequestBody Internship internship) {
        Internship saved = internshipService.create(internship, companyService.findById(caller.entityId()));
        return ResponseEntity.ok(internshipService.mapToDTO(saved));
    }

    @PreAuthorize("hasRole('COMPANY')")
    @PutMapping("/{id}")
    public ResponseEntity<InternshipDTO> update(@AuthenticationPrincipal AuthUser caller, @PathVariable Long id,
            @RequestBody Internship internship) {
        return ResponseEntity.ok(internshipService.mapToDTO(internshipService.update(id, internship, caller.entityId())));
    }

    @PreAuthorize("hasRole('COMPANY')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal AuthUser caller, @PathVariable Long id) {
        internshipService.delete(id, caller.entityId());
        return ResponseEntity.ok().build();
    }

    private List<InternshipDTO> toDTOs(List<Internship> internships) {
        return internships.stream().map(internshipService::mapToDTO).toList();
    }
}
