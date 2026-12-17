package net.etfbl.Project.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import net.etfbl.Project.model.Company;
import net.etfbl.Project.security.AuthUser;
import net.etfbl.Project.services.CompanyService;

@RestController
@RequestMapping("/api/companies")
public class CompanyController {

    private final CompanyService companyService;

    public CompanyController(CompanyService companyService) {
        this.companyService = companyService;
    }

    @PreAuthorize("hasRole('FACULTY')")
    @PostMapping
    public ResponseEntity<Company> createCompany(@RequestBody Company company) {
        return ResponseEntity.ok(companyService.registerCompany(company));
    }

    @PreAuthorize("hasRole('FACULTY')")
    @GetMapping
    public ResponseEntity<List<Company>> getAllCompanies() {
        return ResponseEntity.ok(companyService.getAllCompanies());
    }

    @PreAuthorize("hasRole('FACULTY')")
    @PatchMapping("/{id}/toggle-approval")
    public ResponseEntity<Company> toggleApproval(@PathVariable Long id) {
        return ResponseEntity.ok(companyService.toggleApproval(id));
    }

    @PreAuthorize("hasRole('COMPANY')")
    @GetMapping("/details")
    public ResponseEntity<Company> getCompanyDetails(@AuthenticationPrincipal AuthUser caller) {
        return ResponseEntity.ok(companyService.findById(caller.entityId()));
    }

}
