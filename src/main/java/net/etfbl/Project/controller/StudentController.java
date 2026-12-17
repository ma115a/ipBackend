package net.etfbl.Project.controller;

import java.util.List;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import net.etfbl.Project.config.Errors;
import net.etfbl.Project.dto.EnrolledStudentDTO;
import net.etfbl.Project.model.Student;
import net.etfbl.Project.repository.ApplicationRepository;
import net.etfbl.Project.security.AuthUser;
import net.etfbl.Project.services.PdfService;
import net.etfbl.Project.services.StudentService;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;
    private final PdfService pdfService;
    private final ApplicationRepository applicationRepository;

    public StudentController(StudentService studentService, PdfService pdfService,
            ApplicationRepository applicationRepository) {
        this.studentService = studentService;
        this.pdfService = pdfService;
        this.applicationRepository = applicationRepository;
    }

    @PreAuthorize("hasRole('FACULTY')")
    @PostMapping
    public ResponseEntity<Student> createStudent(@RequestBody Student student) {
        return ResponseEntity.ok(studentService.registerStudent(student));
    }

    @PreAuthorize("hasRole('FACULTY')")
    @GetMapping
    public ResponseEntity<List<Student>> getAllStudents() {
        return ResponseEntity.ok(studentService.getAllStudents());
    }

    @PreAuthorize("hasRole('FACULTY')")
    @GetMapping("/enrolled")
    public ResponseEntity<List<EnrolledStudentDTO>> getEnrolledStudents() {
        return ResponseEntity.ok(studentService.getEnrolledStudents());
    }

    /** Students edit their own profile through PATCH /cv; this endpoint is for faculty. */
    @PreAuthorize("hasRole('FACULTY')")
    @PutMapping("/{id}")
    public ResponseEntity<Student> updateStudent(@PathVariable Long id, @RequestBody Student student) {
        return ResponseEntity.ok(studentService.updateStudent(id, student));
    }

    @PreAuthorize("hasRole('FACULTY')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {
        studentService.deleteStudent(id);
        return ResponseEntity.ok().build();
    }

    @PreAuthorize("hasRole('FACULTY')")
    @GetMapping("/{id}")
    public ResponseEntity<Student> getStudentById(@PathVariable Long id) {
        return ResponseEntity.ok(studentService.findById(id));
    }

    @PreAuthorize("hasRole('STUDENT')")
    @GetMapping("/student-details")
    public ResponseEntity<Student> getStudentDetails(@AuthenticationPrincipal AuthUser caller) {
        return ResponseEntity.ok(studentService.findById(caller.entityId()));
    }

    /** CSV with header email,password,firstName,lastName. All rows are imported or none. */
    @PreAuthorize("hasRole('FACULTY')")
    @PostMapping(value = "/import", consumes = "text/csv")
    public ResponseEntity<List<Student>> uploadStudents(@RequestBody String csvContent) {
        if (csvContent == null || csvContent.isBlank()) {
            throw Errors.badRequest("The CSV file is empty!");
        }
        return ResponseEntity.ok(studentService.importStudentsFromCsvString(csvContent));
    }

    @PreAuthorize("hasRole('STUDENT')")
    @PatchMapping("/cv")
    public ResponseEntity<Student> updateCV(@AuthenticationPrincipal AuthUser caller, @RequestBody Student student) {
        return ResponseEntity.ok(studentService.updateStudentProfile(caller.entityId(), student));
    }

    @PreAuthorize("hasRole('STUDENT')")
    @PatchMapping(value = "/profile-image", consumes = { MediaType.MULTIPART_FORM_DATA_VALUE })
    public ResponseEntity<Student> updateProfileImage(@AuthenticationPrincipal AuthUser caller,
            @RequestParam("image") MultipartFile image) {
        return ResponseEntity.ok(studentService.updateProfileImage(caller.entityId(), image));
    }

    /**
     * Europass-style CV as PDF. Available to the student, to faculty, and to companies the
     * student has applied to.
     */
    @GetMapping("/cv/download/{studentId}")
    public ResponseEntity<byte[]> downloadCV(@AuthenticationPrincipal AuthUser caller, @PathVariable Long studentId)
            throws Exception {
        boolean allowed = switch (caller.role()) {
            case FACULTY -> true;
            case STUDENT -> studentId.equals(caller.entityId());
            case COMPANY -> applicationRepository.existsByStudentIdAndInternshipCompanyId(studentId, caller.entityId());
        };
        if (!allowed) {
            throw Errors.forbidden("You are not allowed to download this CV!");
        }

        Student student = studentService.findById(studentId);
        byte[] pdfBytes = pdfService.generateEuropassPdf(student);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.attachment().filename("Europass_CV.pdf").build());
        return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);
    }

}
