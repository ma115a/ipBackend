package net.etfbl.Project.services;

import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import net.etfbl.Project.model.Faculty;
import net.etfbl.Project.model.Role;
import net.etfbl.Project.model.User;
import net.etfbl.Project.repository.FacultyRepository;
import net.etfbl.Project.repository.UserRepository;

@Service
@Transactional
public class FacultyService {
    private final FacultyRepository facultyRepository;
    private final UserRepository userRepository;

    public FacultyService(FacultyRepository facultyRepository, UserRepository userRepository) {
        this.facultyRepository = facultyRepository;
        this.userRepository = userRepository;
    }

    public Faculty findByUserId(Long userId) {
        return facultyRepository.findByUserId(userId);
    }

    public Faculty registerFaculty(Faculty faculty) {
        User user = faculty.getUser();
        user.setRole(Role.FACULTY);

        User savedUser = userRepository.save(user);

        faculty.setUser(savedUser);
        return facultyRepository.save(faculty);
    }

}
