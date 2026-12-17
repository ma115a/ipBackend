
package net.etfbl.Project.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import net.etfbl.Project.model.DailyLog;

@Repository
public interface DailyLogRepository extends JpaRepository<DailyLog, Long> {
    List<DailyLog> findByStudentIdAndInternshipId(Long studentId, Long internshipId);

    void deleteByStudentId(Long studentId);

    void deleteByInternshipId(Long internshipId);
}
