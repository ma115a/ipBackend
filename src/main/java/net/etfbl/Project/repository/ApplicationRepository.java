
package net.etfbl.Project.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import net.etfbl.Project.model.Application;

@Repository
public interface ApplicationRepository extends JpaRepository<Application, Long> {

    List<Application> findByStudentId(Long studentId);

    List<Application> findByInternshipId(Long internshipId);

    List<Application> findByInternshipCompanyId(Long companyId);

    boolean existsByStudentIdAndInternshipId(Long studentId, Long internshipId);

    List<Application> findByStatus(net.etfbl.Project.model.ApplicationStatus status);

    boolean existsByStudentIdAndInternshipIdAndStatus(Long studentId, Long internshipId,
            net.etfbl.Project.model.ApplicationStatus status);

    boolean existsByStudentIdAndInternshipCompanyId(Long studentId, Long companyId);

    void deleteByStudentId(Long studentId);

    void deleteByInternshipId(Long internshipId);
}
