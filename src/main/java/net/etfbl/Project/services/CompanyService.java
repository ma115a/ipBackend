package net.etfbl.Project.services;

import net.etfbl.Project.config.Errors;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import net.etfbl.Project.model.Company;
import net.etfbl.Project.model.Role;
import net.etfbl.Project.model.User;
import net.etfbl.Project.repository.CompanyRepository;

@Service
@Transactional
public class CompanyService {

    private final CompanyRepository companyRepository;
    private final UserService userService;

    public CompanyService(CompanyRepository companyRepository, UserService userService) {
        this.companyRepository = companyRepository;
        this.userService = userService;
    }

    public Company findByUserId(Long userId) {
        return companyRepository.findByUserId(userId);
    }

    public Company findById(Long companyId) {
        return companyRepository.findById(companyId)
                .orElseThrow(() -> new RuntimeException("Company with the id: " + companyId + " not found"));
    }

    public List<Company> getAllCompanies() {
        return companyRepository.findAll();
    }

    public Company toggleApproval(Long companyId) {
        Company company = findById(companyId);
        company.setApproved(!company.isApproved());
        return companyRepository.save(company);
    }

    public Company registerCompany(Company company) {
        User user = company.getUser();
        company.setId(null);
        if (user == null) {
            throw Errors.badRequest("User data is required!");
        }
        user.setRole(Role.COMPANY);
        User savedUser = userService.registerUser(user);
        company.setUser(savedUser);
        company.setApproved(false);
        return companyRepository.save(company);
    }

}
