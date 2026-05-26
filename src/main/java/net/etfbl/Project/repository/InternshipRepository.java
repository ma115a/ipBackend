
package net.etfbl.Project.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import net.etfbl.Project.model.Internship;

@Repository
public interface InternshipRepository extends JpaRepository<Internship, Long> {
    List<Internship> findByCompanyId(Long companyId);

    List<Internship> findByIsActive(boolean isActive);

    @Query("SELECT i FRom Internship i JOIN FETCH i.company")
    List<Internship> findAllWithCompany();
}
