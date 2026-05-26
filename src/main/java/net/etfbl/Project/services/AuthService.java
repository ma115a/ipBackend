package net.etfbl.Project.services;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import net.etfbl.Project.dto.AuthResponse;
import net.etfbl.Project.dto.ChangePasswordRequest;
import net.etfbl.Project.dto.LoginRequest;
import net.etfbl.Project.model.Company;
import net.etfbl.Project.model.Faculty;
import net.etfbl.Project.model.Role;
import net.etfbl.Project.model.Student;
import net.etfbl.Project.model.User;
import net.etfbl.Project.repository.UserRepository;
import net.etfbl.Project.security.JwtUtil;

@Service
public class AuthService {

    private final UserService userService;
    private final CompanyService companyService;
    private final StudentService studentService;
    private final FacultyService facultyService;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(UserService userService, CompanyService companyService, StudentService studentService,
            FacultyService facultyService, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userService = userService;
        this.companyService = companyService;
        this.studentService = studentService;
        this.facultyService = facultyService;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public AuthResponse authenticate(LoginRequest request) {
        User user = userService.findByEmail(request.getEmail());

        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new BadCredentialsException("Wrong email or password");
        }

        Long entityId = null;

        if (user.getRole() == Role.COMPANY) {
            Company company = companyService.findByUserId(user.getId());
            if (company == null)
                throw new RuntimeException("Company profile not found!");
            if (!company.isApproved())
                throw new DisabledException("Your account has not been approved yet!");
            entityId = company.getId();
        } else if (user.getRole() == Role.STUDENT) {
            Student student = studentService.findByUserId(user.getId());
            if (student == null)
                throw new RuntimeException("Student profile not found!");
            entityId = student.getId();
        } else if (user.getRole() == Role.FACULTY) {
            Faculty faculty = facultyService.findByUserId(user.getId());
            if (faculty == null)
                throw new RuntimeException("Faculty profile not found!");
            entityId = faculty.getId();
        }

        String token = jwtUtil.genereteToken(user.getEmail(), user.getRole().name(), entityId);
        return new AuthResponse(token, user.getId(), user.getRole(), entityId);
    }

    public boolean changePassword(ChangePasswordRequest oldData) {
        User user = userService.findByEmail(oldData.getEmail());
        if (user == null) {
            return false;
        }
        if (!passwordEncoder.matches(oldData.getOldPassword(), user.getPasswordHash())) {
            return false;
        }
        user.setPasswordHash(passwordEncoder.encode(oldData.getNewPassword()));
        userService.save(user);
        return true;

    }

}
