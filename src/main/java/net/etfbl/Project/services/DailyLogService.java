package net.etfbl.Project.services;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import net.etfbl.Project.config.Errors;
import net.etfbl.Project.dto.DailyLogDTO;
import net.etfbl.Project.model.ApplicationStatus;
import net.etfbl.Project.model.DailyLog;
import net.etfbl.Project.model.Internship;
import net.etfbl.Project.model.Student;
import net.etfbl.Project.repository.ApplicationRepository;
import net.etfbl.Project.repository.DailyLogRepository;
import net.etfbl.Project.security.AuthUser;

@Service
public class DailyLogService {

    private final DailyLogRepository dailyLogRepository;
    private final ApplicationRepository applicationRepository;
    private final StudentService studentService;
    private final InternshipService internshipService;

    public DailyLogService(DailyLogRepository dailyLogRepository, ApplicationRepository applicationRepository,
            StudentService studentService, InternshipService internshipService) {
        this.dailyLogRepository = dailyLogRepository;
        this.applicationRepository = applicationRepository;
        this.studentService = studentService;
        this.internshipService = internshipService;
    }

    /**
     * A student's logs for one internship. Students see only their own, companies only those for
     * their own internships, faculty sees everything.
     */
    public List<DailyLogDTO> getLogsForStudentAndInternship(Long studentId, Long internshipId, AuthUser caller) {
        switch (caller.role()) {
            case STUDENT -> {
                if (!studentId.equals(caller.entityId())) {
                    throw Errors.forbidden("You can only view your own logs!");
                }
            }
            case COMPANY -> internshipService.findOwnedBy(internshipId, caller.entityId());
            case FACULTY -> {
            }
        }
        return getLogsForStudentAndInternshipDTO(studentId, internshipId);
    }

    public List<DailyLogDTO> getLogsForStudentAndInternshipDTO(Long studentId, Long internshipId) {
        return dailyLogRepository.findByStudentIdAndInternshipId(studentId, internshipId).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public DailyLogDTO mapToDTO(DailyLog log) {
        return new DailyLogDTO(
                log.getId(),
                log.getWeekNumber(),
                log.getActivityDescription(),
                log.getHoursSpent(),
                log.getCompanyComment(),
                log.getGrade());
    }

    /**
     * Creates a new log entry. Only the student's own fields are copied from the request; id,
     * grade and company comment can't be set this way.
     */
    public DailyLogDTO submitLog(Long studentId, Long internshipId, DailyLog input) {
        if (!applicationRepository.existsByStudentIdAndInternshipIdAndStatus(studentId, internshipId,
                ApplicationStatus.ACCEPTED)) {
            throw Errors.forbidden("You can only log work for internships you were accepted to!");
        }
        if (input.getWeekNumber() == null || input.getWeekNumber() < 1) {
            throw Errors.badRequest("Week number must be 1 or more!");
        }
        if (input.getHoursSpent() == null || input.getHoursSpent() < 0) {
            throw Errors.badRequest("Hours spent must be 0 or more!");
        }
        if (input.getActivityDescription() == null || input.getActivityDescription().isBlank()) {
            throw Errors.badRequest("Activity description is required!");
        }

        Student student = studentService.findById(studentId);
        Internship internship = internshipService.findById(internshipId);

        DailyLog log = new DailyLog();
        log.setStudent(student);
        log.setInternship(internship);
        log.setWeekNumber(input.getWeekNumber());
        log.setHoursSpent(input.getHoursSpent());
        log.setActivityDescription(input.getActivityDescription());

        return mapToDTO(dailyLogRepository.save(log));
    }

    public DailyLogDTO updateLogAssessment(Long logId, String comment, Integer grade, Long companyId) {
        DailyLog log = dailyLogRepository.findById(logId)
                .orElseThrow(() -> Errors.notFound("Daily log not found!"));

        if (!log.getInternship().getCompany().getId().equals(companyId)) {
            throw Errors.forbidden("You are not authorized to assess this log!");
        }

        if (grade != null && (grade < 1 || grade > 10)) {
            throw Errors.badRequest("Grade must be between 1 and 10!");
        }

        log.setCompanyComment(comment);
        log.setGrade(grade);

        return mapToDTO(dailyLogRepository.save(log));
    }
}
