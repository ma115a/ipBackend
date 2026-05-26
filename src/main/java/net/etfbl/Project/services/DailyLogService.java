package net.etfbl.Project.services;

import java.util.List;
import org.springframework.stereotype.Service;
import net.etfbl.Project.model.DailyLog;
import net.etfbl.Project.repository.DailyLogRepository;

@Service
public class DailyLogService {

    private final DailyLogRepository dailyLogRepository;

    public DailyLogService(DailyLogRepository dailyLogRepository) {
        this.dailyLogRepository = dailyLogRepository;
    }

    public List<DailyLog> getLogsForStudentAndInternship(Long studentId, Long internshipId) {
        return dailyLogRepository.findByStudentIdAndInternshipId(studentId, internshipId);
    }

    public DailyLog updateLogAssessment(Long logId, String comment, Integer grade, Long companyId) {
        DailyLog log = dailyLogRepository.findById(logId)
                .orElseThrow(() -> new RuntimeException("Daily log not found!"));

        if (!log.getInternship().getCompany().getId().equals(companyId)) {
            throw new RuntimeException("You are not authorized to assess this log!");
        }

        if (grade != null && (grade < 1 || grade > 10)) {
            throw new RuntimeException("Grade must be between 1 and 10!");
        }

        log.setCompanyComment(comment);
        log.setGrade(grade);

        return dailyLogRepository.save(log);
    }
}
