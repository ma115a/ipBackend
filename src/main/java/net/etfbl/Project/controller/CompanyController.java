package net.etfbl.Project.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import net.etfbl.Project.model.Company;
import net.etfbl.Project.model.DailyLog;
import net.etfbl.Project.security.JwtUtil;
import net.etfbl.Project.services.CompanyService;
import net.etfbl.Project.services.DailyLogService;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/companies")
public class CompanyController {

    private final CompanyService companyService;
    private final DailyLogService dailyLogService;
    private final JwtUtil jwtUtil;

    public CompanyController(CompanyService companyService, DailyLogService dailyLogService, JwtUtil jwtUtil) {
        this.companyService = companyService;
        this.dailyLogService = dailyLogService;
        this.jwtUtil = jwtUtil;
    }

    @PreAuthorize("hasRole('FACULTY')")
    @PostMapping
    public ResponseEntity<Company> createCompany(@RequestBody Company company) {

        company.setApproved(false);

        Company registeredCompany = companyService.registerCompany(company);

        return ResponseEntity.ok(registeredCompany);

    }

    @GetMapping("/details")
    public ResponseEntity<Company> getCompanyDetails(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7);
        Long companyId = jwtUtil.extractEntityId(token);

        Company company = companyService.findById(companyId);
        return ResponseEntity.ok(company);

    }

    @GetMapping("/students/{studentId}/internships/{internshipId}/logs")
    public ResponseEntity<List<DailyLog>> getStudentLogs(@PathVariable Long studentId,
            @PathVariable Long internshipId) {
        return ResponseEntity.ok(dailyLogService.getLogsForStudentAndInternship(studentId, internshipId));
    }

    @PutMapping("/logs/{logId}/assess")
    public ResponseEntity<?> assessStudentLog(@RequestHeader("Authorization") String authHeader,
            @PathVariable Long logId, @RequestBody Map<String, Object> assessmentRequest) {
        try {
            String token = authHeader.substring(7);
            Long companyId = jwtUtil.extractEntityId(token);

            String comment = (String) assessmentRequest.get("comment");
            Integer grade = (Integer) assessmentRequest.get("grade");

            DailyLog updatedLog = dailyLogService.updateLogAssessment(logId, comment, grade, companyId);
            return ResponseEntity.ok(updatedLog);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("{\"error\": \"" + e.getMessage() + "\"}");
        }
    }

}
