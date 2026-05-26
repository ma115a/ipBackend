package net.etfbl.Project.controller;

import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import net.etfbl.Project.dto.CVRequest;
import net.etfbl.Project.model.Student;
import net.etfbl.Project.security.JwtUtil;
import net.etfbl.Project.services.PdfService;
import net.etfbl.Project.services.StudentService;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;
    private final JwtUtil jwtUtil;
    private final PdfService pdfService;

    public StudentController(StudentService studentService, JwtUtil jwtUtil, PdfService pdfService) {
        this.studentService = studentService;
        this.jwtUtil = jwtUtil;
        this.pdfService = pdfService;
    }

    @PreAuthorize("hasRole('FACULTY')")
    @PostMapping
    public ResponseEntity<Student> createStudent(@RequestBody Student student) {
        Student registeredStudent = studentService.registerStudent(student);
        return ResponseEntity.ok(registeredStudent);
    }

    @PreAuthorize("hasAnyRole('FACULTY', 'STUDENT')")
    @PutMapping("/{id}")
    public ResponseEntity<Student> updateStudent(@PathVariable Long id, @RequestBody Student student) {

        Student updatedStudent = studentService.updateStudent(id, student);
        return ResponseEntity.ok(updatedStudent);

    }

    @PreAuthorize("hasAnyRole('FACULTY', 'STUDENT')")
    @DeleteMapping("{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {
        studentService.deleteStudent(id);

        return ResponseEntity.ok().build();
    }

    @PreAuthorize("hasRole('FACULTY')")
    @PostMapping("/import")
    public ResponseEntity<List<Student>> uploadStudents(@RequestParam("file") MultipartFile file) {

        if (file.isEmpty())
            return ResponseEntity.badRequest().build();

        try {
            List<Student> students = studentService.importStudentsFromCsv(file);
            return ResponseEntity.ok(students);

        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }

    }

    @PatchMapping(value = "/cv", consumes = { MediaType.MULTIPART_FORM_DATA_VALUE })
    public ResponseEntity<Student> updateCV(@RequestHeader("Authorization") String authHeader,
            @RequestPart(value = "cvData") CVRequest cvData,
            @RequestPart(value = "image", required = false) MultipartFile image) {

        String token = authHeader.substring(7);
        Long studentId = jwtUtil.extractEntityId(token);

        Student updatedStudent = studentService.updateStudentCv(studentId, cvData, image);
        return ResponseEntity.ok(updatedStudent);

    }

    @GetMapping("/cv/download/{studentId}")
    public ResponseEntity<byte[]> downloadCV(@PathVariable Long studentId) throws Exception {

        Student student = studentService.findById(studentId);

        byte[] pdfBytes = pdfService.generateEuropassPdf(student);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", "Europass_CV.pdf");
        return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);

    }

}
