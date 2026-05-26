package net.etfbl.Project.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import net.etfbl.Project.dto.AuthResponse;
import net.etfbl.Project.dto.ChangePasswordRequest;
import net.etfbl.Project.dto.LoginRequest;
import net.etfbl.Project.model.Company;
import net.etfbl.Project.model.Faculty;
import net.etfbl.Project.model.Student;
import net.etfbl.Project.security.JwtUtil;
import net.etfbl.Project.services.AuthService;
import net.etfbl.Project.services.CompanyService;
import net.etfbl.Project.services.FacultyService;
import net.etfbl.Project.services.StudentService;
import net.etfbl.Project.services.UserService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final CompanyService companyService;
    private final FacultyService facultyService;
    private final StudentService studentService;
    private final AuthService authService;
    private final JwtUtil jwtUtil;

    public AuthController(CompanyService companyService, FacultyService facultyService, StudentService studentService,
            AuthService authService, JwtUtil jwtUtil) {
        this.companyService = companyService;
        this.facultyService = facultyService;
        this.studentService = studentService;
        this.authService = authService;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/register-company")
    public ResponseEntity<Company> registerCompany(@RequestBody Company company) {
        Company registeredCompany = companyService.registerCompany(company);

        return ResponseEntity.ok(registeredCompany);
    }

    @PostMapping("/register-faculty")
    public ResponseEntity<Faculty> registerFaculty(@RequestBody Faculty faculty) {

        Faculty registeredFaculty = facultyService.registerFaculty(faculty);
        return ResponseEntity.ok(registeredFaculty);

    }

    @PostMapping("/register-student")
    public ResponseEntity<Student> registerStudent(@RequestBody Student student) {
        Student registeredStudent = studentService.registerStudent(student);

        return ResponseEntity.ok(registeredStudent);

    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        try {
            AuthResponse response = authService.authenticate(loginRequest);
            return ResponseEntity.ok(response);
        } catch (BadCredentialsException e) {
            return ResponseEntity.status(401).body(e.getMessage());
        } catch (DisabledException e) {
            return ResponseEntity.status(403).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(500).body(e.getMessage());
        }
    }

    @PostMapping("/change-password")
    public ResponseEntity<String> changePassword(@RequestHeader("Authorization") String authToken,
            @RequestBody ChangePasswordRequest request) {

        String token = authToken.substring(7);
        request.setEmail(jwtUtil.extractEmail(token));

        boolean success = authService.changePassword(request);
        if (success) {
            return ResponseEntity.ok("{\"message\": \"Lozinka uspješno promijenjena.\"}");
        } else {
            return ResponseEntity.badRequest().body("{\"message\": \"Stara lozinka nije ispravna.\"}");
        }
    }

}
