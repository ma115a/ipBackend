package net.etfbl.Project.services;

import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import jakarta.transaction.Transactional;
import net.etfbl.Project.dto.CVRequest;
import net.etfbl.Project.model.Role;
import net.etfbl.Project.model.Student;
import net.etfbl.Project.model.User;
import net.etfbl.Project.repository.StudentRepository;
import net.etfbl.Project.repository.UserRepository;

@Service
@Transactional
public class StudentService {
    private final StudentRepository studentRepository;
    private final UserRepository userRepository;

    public StudentService(StudentRepository studentRepository, UserRepository userRepository) {
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
    }

    public Student findByUserId(Long userId) {
        return studentRepository.findByUserId(userId);
    }

    public Student registerStudent(Student student) {
        User user = student.getUser();
        user.setRole(Role.STUDENT);

        User savedUser = userRepository.save(user);

        student.setUser(savedUser);

        return studentRepository.save(student);

    }

    public Student findById(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found!"));
        return student;
    }

    public Student updateStudent(Long id, Student student) {
        Student existingStudent = studentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Student not found!"));

        existingStudent.setFirstName(student.getFirstName());
        existingStudent.setLastName(student.getLastName());
        existingStudent.setImagePath(student.getImagePath());
        existingStudent.setCvText(student.getCvText());
        existingStudent.setEducationDetails(student.getEducationDetails());
        existingStudent.setInterests(student.getInterests());
        existingStudent.setSkills(student.getSkills());
        existingStudent.setWorkExperience(student.getWorkExperience());

        return studentRepository.save(existingStudent);
    }

    public void deleteStudent(Long id) {
        if (!studentRepository.existsById(id))
            throw new RuntimeException("Student not found!");

        studentRepository.deleteById(id);
    }

    public List<Student> importStudentsFromCsv(MultipartFile file) throws Exception {
        List<Student> createdStudents = new ArrayList<>();

        try (Reader reader = new InputStreamReader(file.getInputStream());
                CSVParser csvParser = new CSVParser(reader,
                        CSVFormat.DEFAULT.withFirstRecordAsHeader().withIgnoreHeaderCase().withTrim())) {

            for (CSVRecord csvRecord : csvParser) {
                User user = new User();
                user.setEmail(csvRecord.get("email"));
                user.setPasswordHash(csvRecord.get("password"));

                Student student = new Student();
                student.setFirstName(csvRecord.get("firstName"));
                student.setLastName(csvRecord.get("lastName"));
                student.setUser(user);

                registerStudent(student);
                createdStudents.add(student);

            }
        }
        return createdStudents;
    }

    @Transactional
    public Student updateStudentCv(Long studentId, CVRequest cvData, MultipartFile image) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found!"));

        student.setCvText(cvData.getCvText());
        student.setEducationDetails(cvData.getEducationDetails());
        student.setWorkExperience(cvData.getWorkExperience());
        student.setSkills(cvData.getSkills());
        student.setInterests(cvData.getInterests());

        if (image != null && !image.isEmpty()) {
            String fileName = saveImage(image);
            student.setImagePath(fileName);
        }

        return studentRepository.save(student);
    }

    public String saveImage(MultipartFile image) {
        try {
            String uploadDir = "uploads/cv_images";
            File directory = new File(uploadDir);
            if (!directory.exists()) {
                boolean created = directory.mkdirs();
                if (!created) {
                    throw new IOException("Nije moguće kreirati direktorijum: " + uploadDir);
                }
            }
            String filename = UUID.randomUUID().toString() + "_" + image.getOriginalFilename();
            Path path = Paths.get(uploadDir, filename);
            Files.copy(image.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
            return filename;

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Error while saving image!");
        }
    }
}
