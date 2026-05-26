package net.etfbl.Project.repository;

import net.etfbl.Project.model.Company;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CompanyRepository extends JpaRepository<Company, Long> {

    Company findByUserId(Long userId);

    List<Company> findByIsApproved(boolean isApproved);

    Optional<Company> findById(Long companyId);
}
