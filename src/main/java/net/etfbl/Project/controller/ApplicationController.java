package net.etfbl.Project.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import net.etfbl.Project.dto.ApplicationDTO;
import net.etfbl.Project.dto.ApplicationDetailsDTO;
import net.etfbl.Project.dto.ApplicationRequest;
import net.etfbl.Project.model.ApplicationStatus;
import net.etfbl.Project.security.AuthUser;
import net.etfbl.Project.services.ApplicationService;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {

    private final ApplicationService applicationService;

    public ApplicationController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @PreAuthorize("hasRole('STUDENT')")
    @PostMapping("/apply")
    public ResponseEntity<Map<String, String>> apply(@AuthenticationPrincipal AuthUser caller,
            @RequestBody ApplicationRequest request) {
        applicationService.applyForInternship(caller.entityId(), request.getInternshipId());
        return ResponseEntity.ok(Map.of("message", "Successfully applied for the internship!"));
    }

    @PreAuthorize("hasRole('FACULTY')")
    @GetMapping
    public ResponseEntity<List<ApplicationDTO>> getAllApplications() {
        return ResponseEntity.ok(applicationService.getAllApplications());
    }

    @PreAuthorize("hasRole('STUDENT')")
    @GetMapping("/student")
    public ResponseEntity<List<ApplicationDTO>> getStudentApplications(@AuthenticationPrincipal AuthUser caller) {
        return ResponseEntity.ok(applicationService.getApplicationsByStudentIdAndStatus(caller.entityId(), null));
    }

    @PreAuthorize("hasRole('STUDENT')")
    @GetMapping("/student/enrolled")
    public ResponseEntity<List<ApplicationDTO>> getEnrolledInternships(@AuthenticationPrincipal AuthUser caller) {
        return ResponseEntity.ok(applicationService.getApplicationsByStudentIdAndStatus(caller.entityId(),
                ApplicationStatus.ACCEPTED));
    }

    @PreAuthorize("hasRole('COMPANY')")
    @GetMapping("/company")
    public ResponseEntity<List<ApplicationDTO>> getApplicationsForCompany(@AuthenticationPrincipal AuthUser caller) {
        return ResponseEntity.ok(applicationService.getApplicationsByCompanyId(caller.entityId()));
    }

    @PreAuthorize("hasAnyRole('COMPANY', 'FACULTY')")
    @GetMapping("/internship/{internshipId}")
    public ResponseEntity<List<ApplicationDTO>> getApplicationsByInternshipId(@AuthenticationPrincipal AuthUser caller,
            @PathVariable Long internshipId) {
        return ResponseEntity.ok(applicationService.getApplicationsByInternshipId(internshipId, caller));
    }

    @GetMapping("/{applicationId}/details")
    public ResponseEntity<ApplicationDetailsDTO> getApplicationDetails(@AuthenticationPrincipal AuthUser caller,
            @PathVariable Long applicationId) {
        return ResponseEntity.ok(applicationService.getApplicationDetails(applicationId, caller));
    }

    @PreAuthorize("hasRole('COMPANY')")
    @PutMapping("/{applicationId}/status")
    public ResponseEntity<Map<String, String>> updateApplicationStatus(@AuthenticationPrincipal AuthUser caller,
            @PathVariable Long applicationId, @RequestBody Map<String, String> statusRequest) {
        applicationService.updateApplicationStatus(applicationId, statusRequest.get("status"), caller.entityId());
        return ResponseEntity.ok(Map.of("message", "Application status updated successfully!"));
    }

}
