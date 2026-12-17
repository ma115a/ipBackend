package net.etfbl.Project.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import net.etfbl.Project.config.Errors;
import net.etfbl.Project.dto.DailyLogDTO;
import net.etfbl.Project.model.DailyLog;
import net.etfbl.Project.security.AuthUser;
import net.etfbl.Project.services.DailyLogService;

@RestController
@RequestMapping("/api/logs")
public class DailyLogController {

    private final DailyLogService dailyLogService;

    public DailyLogController(DailyLogService dailyLogService) {
        this.dailyLogService = dailyLogService;
    }

    @GetMapping("/students/{studentId}/internships/{internshipId}")
    public ResponseEntity<List<DailyLogDTO>> getStudentLogs(@AuthenticationPrincipal AuthUser caller,
            @PathVariable Long studentId, @PathVariable Long internshipId) {
        return ResponseEntity.ok(dailyLogService.getLogsForStudentAndInternship(studentId, internshipId, caller));
    }

    @PreAuthorize("hasRole('STUDENT')")
    @GetMapping("/my-logs/{internshipId}")
    public ResponseEntity<List<DailyLogDTO>> getMyLogs(@AuthenticationPrincipal AuthUser caller,
            @PathVariable Long internshipId) {
        return ResponseEntity.ok(dailyLogService.getLogsForStudentAndInternshipDTO(caller.entityId(), internshipId));
    }

    @PreAuthorize("hasRole('STUDENT')")
    @PostMapping("/internship/{internshipId}")
    public ResponseEntity<DailyLogDTO> submitLog(@AuthenticationPrincipal AuthUser caller,
            @PathVariable Long internshipId, @RequestBody DailyLog dailyLog) {
        return ResponseEntity.ok(dailyLogService.submitLog(caller.entityId(), internshipId, dailyLog));
    }

    /** Body: {"comment": "...", "grade": 1-10 or null}. A grade of 0 means "no grade". */
    @PreAuthorize("hasRole('COMPANY')")
    @PutMapping("/{logId}/assess")
    public ResponseEntity<DailyLogDTO> assessStudentLog(@AuthenticationPrincipal AuthUser caller,
            @PathVariable Long logId, @RequestBody Map<String, Object> assessmentRequest) {
        Object comment = assessmentRequest.get("comment");
        Integer grade = parseGrade(assessmentRequest.get("grade"));
        return ResponseEntity.ok(dailyLogService.updateLogAssessment(logId,
                comment == null ? null : comment.toString(), grade, caller.entityId()));
    }

    /** Accepts 8, 8.0 or "8"; null, "" and 0 mean no grade. */
    private static Integer parseGrade(Object raw) {
        if (raw == null) {
            return null;
        }
        int value;
        if (raw instanceof Number n) {
            if (n.doubleValue() != Math.rint(n.doubleValue())) {
                throw Errors.badRequest("Grade must be a whole number!");
            }
            value = n.intValue();
        } else {
            String s = raw.toString().trim();
            if (s.isEmpty()) {
                return null;
            }
            try {
                value = Integer.parseInt(s);
            } catch (NumberFormatException e) {
                throw Errors.badRequest("Grade must be a whole number!");
            }
        }
        return value == 0 ? null : value;
    }
}
