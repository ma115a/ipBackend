
package net.etfbl.Project.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import net.etfbl.Project.model.AiRecommendation;

@Repository
public interface AiRecommendationRepository extends JpaRepository<AiRecommendation, Long> {
    List<AiRecommendation> findByStudentId(Long studentId);

    void deleteByStudentId(Long studentId);

    void deleteByInternshipId(Long internshipId);
}
