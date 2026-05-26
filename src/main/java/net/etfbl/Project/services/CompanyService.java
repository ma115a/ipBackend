package net.etfbl.Project.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import net.etfbl.Project.model.Company;
import net.etfbl.Project.model.Role;
import net.etfbl.Project.model.User;
import net.etfbl.Project.repository.CompanyRepository;
import net.etfbl.Project.repository.UserRepository;

@Service
@Transactional
public class CompanyService {

    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;

    public CompanyService(CompanyRepository companyRepository, UserRepository userRepository) {
        this.companyRepository = companyRepository;
        this.userRepository = userRepository;
    }

    public Company findByUserId(Long userId) {
        return companyRepository.findByUserId(userId);
    }

    public Company findById(Long companyId) {
        return companyRepository.findById(companyId)
                .orElseThrow(() -> new RuntimeException("Company with the id: " + companyId + " not found"));
    }

    public Company registerCompany(Company company) {
        User user = company.getUser();
        user.setRole(Role.COMPANY);
        User savedUser = userRepository.save(user);
        company.setUser(savedUser);
        company.setApproved(false);
        return companyRepository.save(company);
    }

}
