package net.etfbl.Project.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import net.etfbl.Project.dto.InternshipDTO;
import net.etfbl.Project.model.Internship;
import net.etfbl.Project.security.JwtUtil;
import net.etfbl.Project.services.CompanyService;
import net.etfbl.Project.services.InternshipService;

@RestController
@RequestMapping("/api/internships")
public class InternshipController {

    private final CompanyService companyService;
    private final InternshipService internshipService;
    private final JwtUtil jwtUtil;

    public InternshipController(InternshipService internshipService, JwtUtil jwtUtil, CompanyService companyService) {
        this.internshipService = internshipService;
        this.jwtUtil = jwtUtil;
        this.companyService = companyService;
    }

    @GetMapping("/company/{companyId}")
    public ResponseEntity<List<InternshipDTO>> getByCompany(@PathVariable Long companyId) {
        List<Internship> internships = internshipService.findByCompanyId(companyId);
        List<InternshipDTO> dtos = internships.stream()
                .map(i -> internshipService.mapToDTO(i))
                .toList();
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/{internshipId}")
    public ResponseEntity<InternshipDTO> getInternship(@PathVariable Long internshipId) {

        InternshipDTO internship = internshipService.mapToDTO(internshipService.findById(internshipId));
        return ResponseEntity.ok(internship);

    }

    @PreAuthorize("hasRole('COMPANY')")
    @GetMapping("/company")
    public ResponseEntity<List<InternshipDTO>> getByCompany2(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7);
        Long companyId = jwtUtil.extractEntityId(token);

        List<Internship> internships = internshipService.findByCompanyId(companyId);
        List<InternshipDTO> dtos = internships.stream()
                .map(i -> internshipService.mapToDTO(i))
                .toList();
        return ResponseEntity.ok(dtos);
    }

    @GetMapping
    public ResponseEntity<List<InternshipDTO>> getInternships() {
        List<Internship> internships = internshipService.getAllWithCompanies();
        List<InternshipDTO> dtos = internships.stream()
                .map(i -> internshipService.mapToDTO(i))
                .toList();
        return ResponseEntity.ok(dtos);
    }

    @PreAuthorize("hasRole('COMPANY')")
    @PostMapping
    public ResponseEntity<Internship> create(@RequestHeader("Authorization") String authHeader,
            @RequestBody Internship internship) {

        String token = authHeader.substring(7);

        Long companyId = jwtUtil.extractEntityId(token);

        internship.setCompany(companyService.findById(companyId));

        internship.setActive(true);
        Internship savedInternship = internshipService.save(internship);

        return ResponseEntity.ok(savedInternship);
    }

    @PreAuthorize("hasRole('COMPANY')")
    @PutMapping("/{id}")
    public ResponseEntity<Internship> update(@PathVariable Long id, @RequestBody Internship internship) {
        Internship updatedInternship = internshipService.update(id, internship);
        return ResponseEntity.ok(updatedInternship);

    }

    @PreAuthorize("hasRole('COMPANY')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        internshipService.delete(id);
        return ResponseEntity.ok().build();
    }

}
