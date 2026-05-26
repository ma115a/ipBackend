package net.etfbl.Project.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import net.etfbl.Project.dto.ApplicationDTO;
import net.etfbl.Project.dto.ApplicationDetailsDTO;
import net.etfbl.Project.dto.ApplicationRequest;
import net.etfbl.Project.security.JwtUtil;
import net.etfbl.Project.services.ApplicationService;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {

    private ApplicationService applicationService;
    private JwtUtil jwtUtil;

    public ApplicationController(ApplicationService applicationService, JwtUtil jwtUtil) {
        this.applicationService = applicationService;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/apply")
    public ResponseEntity<?> apply(@RequestHeader("Authorization") String authToken,
            @RequestBody ApplicationRequest request) {
        try {
            String token = authToken.substring(7);
            request.setStudentId(jwtUtil.extractEntityId(token));
            applicationService.applyForInternship(request);

            return ResponseEntity.ok().body("{\"message\": \"Successfully applied for the internship!\"}");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("{\"error\": \"" + e.getMessage() + "\"}");
        }

    }

    @GetMapping
    public ResponseEntity<List<ApplicationDTO>> getAllApplications() {
        List<ApplicationDTO> applications = applicationService.getAllApplications();
        return ResponseEntity.ok(applications);

    }

    @GetMapping("/company")
    public ResponseEntity<List<ApplicationDTO>> getApplicationsForCompany(
            @RequestHeader("Authorization") String authToken) {
        String token = authToken.substring(7);
        Long companyId = jwtUtil.extractEntityId(token);
        List<ApplicationDTO> applications = applicationService.getApplicationsByCompanyId(companyId);
        return ResponseEntity.ok(applications);

    }

    @GetMapping("/internship/{internshipId}")
    public ResponseEntity<List<ApplicationDTO>> getApplicationsByInternshipId(@PathVariable Long internshipId) {
        List<ApplicationDTO> applications = applicationService.getApplicationsByInternshipId(internshipId);
        return ResponseEntity.ok(applications);

    }

    @GetMapping("/{applicationId}/details")
    public ResponseEntity<ApplicationDetailsDTO> getApplicationDetails(@PathVariable Long applicationId) {

        return ResponseEntity.ok(applicationService.getApplicationDetails(applicationId));

    }

    @PutMapping("/{applicationId}/status")
    public ResponseEntity<?> updateApplicationStatus(@RequestHeader("Authorization") String authToken,
            @PathVariable Long applicationId, @RequestBody Map<String, String> statusRequest) {
        try {
            String token = authToken.substring(7);
            Long companyId = jwtUtil.extractEntityId(token);
            String status = statusRequest.get("status");

            applicationService.updateApplicationStatus(applicationId, status, companyId);
            return ResponseEntity.ok().body("{\"message\": \"Application status updated successfully!\"}");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("{\"error\": \"" + e.getMessage() + "\"}");
        }
    }

}
