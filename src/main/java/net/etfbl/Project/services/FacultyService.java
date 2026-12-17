package net.etfbl.Project.services;

import net.etfbl.Project.config.Errors;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import net.etfbl.Project.model.Faculty;
import net.etfbl.Project.model.Role;
import net.etfbl.Project.model.User;
import net.etfbl.Project.repository.FacultyRepository;

@Service
@Transactional
public class FacultyService {
    private final FacultyRepository facultyRepository;
    private final UserService userService;

    public FacultyService(FacultyRepository facultyRepository, UserService userService) {
        this.facultyRepository = facultyRepository;
        this.userService = userService;
    }

    public boolean anyFacultyExists() {
        return facultyRepository.count() > 0;
    }

    public Faculty findByUserId(Long userId) {
        return facultyRepository.findByUserId(userId);
    }

    public Faculty findById(Long facultyId) {
        return facultyRepository.findById(facultyId)
                .orElseThrow(() -> new RuntimeException("Faculty not found!"));
    }

    public Faculty registerFaculty(Faculty faculty) {
        User user = faculty.getUser();
        faculty.setId(null);
        if (user == null) {
            throw Errors.badRequest("User data is required!");
        }
        user.setRole(Role.FACULTY);

        User savedUser = userService.registerUser(user);

        faculty.setUser(savedUser);
        return facultyRepository.save(faculty);
    }

}
