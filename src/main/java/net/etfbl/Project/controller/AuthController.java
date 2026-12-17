package net.etfbl.Project.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import net.etfbl.Project.config.Errors;
import net.etfbl.Project.dto.AuthResponse;
import net.etfbl.Project.dto.ChangePasswordRequest;
import net.etfbl.Project.dto.LoginRequest;
import net.etfbl.Project.model.Company;
import net.etfbl.Project.model.Faculty;
import net.etfbl.Project.model.Role;
import net.etfbl.Project.model.Student;
import net.etfbl.Project.security.AuthUser;
import net.etfbl.Project.services.AuthService;
import net.etfbl.Project.services.CompanyService;
import net.etfbl.Project.services.FacultyService;
import net.etfbl.Project.services.StudentService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final CompanyService companyService;
    private final FacultyService facultyService;
    private final StudentService studentService;
    private final AuthService authService;

    public AuthController(CompanyService companyService, FacultyService facultyService, StudentService studentService,
            AuthService authService) {
        this.companyService = companyService;
        this.facultyService = facultyService;
        this.studentService = studentService;
        this.authService = authService;
    }

    /** Public: companies sign up themselves and stay unapproved until faculty approves them. */
    @PostMapping("/register-company")
    public ResponseEntity<Company> registerCompany(@RequestBody Company company) {
        return ResponseEntity.ok(companyService.registerCompany(company));
    }

    /**
     * Open only while no faculty account exists (to create the first one). After that, only a
     * logged-in faculty member can add more.
     */
    @PostMapping("/register-faculty")
    public ResponseEntity<Faculty> registerFaculty(@AuthenticationPrincipal AuthUser caller,
            @RequestBody Faculty faculty) {
        boolean callerIsFaculty = caller != null && caller.is(Role.FACULTY);
        if (facultyService.anyFacultyExists() && !callerIsFaculty) {
            throw Errors.forbidden("Only faculty members can register new faculty accounts!");
        }
        return ResponseEntity.ok(facultyService.registerFaculty(faculty));
    }

    @PostMapping("/register-student")
    public ResponseEntity<Student> registerStudent(@RequestBody Student student) {
        return ResponseEntity.ok(studentService.registerStudent(student));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        try {
            AuthResponse response = authService.authenticate(loginRequest);
            return ResponseEntity.ok(response);
        } catch (BadCredentialsException e) {
            return ResponseEntity.status(401).body(Map.of("error", e.getMessage()));
        } catch (DisabledException e) {
            return ResponseEntity.status(403).body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/change-password")
    public ResponseEntity<Map<String, String>> changePassword(@AuthenticationPrincipal AuthUser caller,
            @RequestBody ChangePasswordRequest request) {
        if (request.getNewPassword() == null || request.getNewPassword().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Nova lozinka ne smije biti prazna."));
        }
        request.setEmail(caller.email());

        if (authService.changePassword(request)) {
            return ResponseEntity.ok(Map.of("message", "Lozinka uspješno promijenjena."));
        }
        return ResponseEntity.badRequest().body(Map.of("message", "Stara lozinka nije ispravna."));
    }

}
