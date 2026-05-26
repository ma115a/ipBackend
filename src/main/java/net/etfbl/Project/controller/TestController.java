package net.etfbl.Project.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import net.etfbl.Project.model.Role;
import net.etfbl.Project.model.User;
import net.etfbl.Project.repository.UserRepository;

@RestController
@RequestMapping("/api/test")
public class TestController {

    private final UserRepository userRepository;

    @Autowired
    public TestController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/db-check")
    public String checkDb() {
        User user = new User("test@test.com", "ugabuga", Role.STUDENT);
        userRepository.save(user);
        return "Baza radi:)";

    }

}
