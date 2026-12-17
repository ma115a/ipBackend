package net.etfbl.Project.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import net.etfbl.Project.model.Faculty;
import net.etfbl.Project.security.AuthUser;
import net.etfbl.Project.services.FacultyService;

@RestController
@RequestMapping("/api/faculties")
public class FacultyController {

    private final FacultyService facultyService;

    public FacultyController(FacultyService facultyService) {
        this.facultyService = facultyService;
    }

    @PreAuthorize("hasRole('FACULTY')")
    @GetMapping("/details")
    public ResponseEntity<Faculty> getFacultyDetails(@AuthenticationPrincipal AuthUser caller) {
        return ResponseEntity.ok(facultyService.findById(caller.entityId()));
    }
}
