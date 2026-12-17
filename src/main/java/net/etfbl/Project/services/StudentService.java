package net.etfbl.Project.services;

import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import jakarta.transaction.Transactional;
import net.etfbl.Project.config.Errors;
import net.etfbl.Project.dto.EnrolledStudentDTO;
import net.etfbl.Project.model.ApplicationStatus;
import net.etfbl.Project.model.Role;
import net.etfbl.Project.model.Student;
import net.etfbl.Project.model.User;
import net.etfbl.Project.repository.AiRecommendationRepository;
import net.etfbl.Project.repository.ApplicationRepository;
import net.etfbl.Project.repository.DailyLogRepository;
import net.etfbl.Project.repository.StudentRepository;
import net.etfbl.Project.repository.UserRepository;

@Service
@Transactional
public class StudentService {

    public static final String UPLOAD_DIR = "uploads/cv_images";

    /** Allowed profile image types, mapped to the extension the file is saved with. */
    private static final Map<String, String> IMAGE_TYPES = Map.of(
            "image/jpeg", ".jpg",
            "image/png", ".png",
            "image/gif", ".gif",
            "image/webp", ".webp");

    private final StudentRepository studentRepository;
    private final UserService userService;
    private final UserRepository userRepository;
    private final ApplicationRepository applicationRepository;
    private final DailyLogRepository dailyLogRepository;
    private final AiRecommendationRepository recommendationRepository;

    public StudentService(StudentRepository studentRepository, UserService userService,
            UserRepository userRepository, ApplicationRepository applicationRepository,
            DailyLogRepository dailyLogRepository, AiRecommendationRepository recommendationRepository) {
        this.studentRepository = studentRepository;
        this.userService = userService;
        this.userRepository = userRepository;
        this.applicationRepository = applicationRepository;
        this.dailyLogRepository = dailyLogRepository;
        this.recommendationRepository = recommendationRepository;
    }

    public List<EnrolledStudentDTO> getEnrolledStudents() {
        return applicationRepository.findByStatus(ApplicationStatus.ACCEPTED)
                .stream()
                .map(application -> new EnrolledStudentDTO(
                        application.getStudent().getId(),
                        application.getStudent().getFirstName(),
                        application.getStudent().getLastName(),
                        application.getStudent().getUser().getEmail(),
                        application.getInternship().getId(),
                        application.getInternship().getTitle()))
                .collect(Collectors.toList());
    }

    public Student findByUserId(Long userId) {
        return studentRepository.findByUserId(userId);
    }

    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    public Student registerStudent(Student student) {
        User user = student.getUser();
        student.setId(null);
        if (user == null) {
            throw Errors.badRequest("User data is required!");
        }
        user.setRole(Role.STUDENT);

        User savedUser = userService.registerUser(user);

        student.setUser(savedUser);

        return studentRepository.save(student);
    }

    public Student findById(Long studentId) {
        return studentRepository.findById(studentId)
                .orElseThrow(() -> Errors.notFound("Student not found!"));
    }

    /**
     * Faculty edit. Only fields present in the request are changed, so a client that sends a
     * subset (e.g. name + interests) does not wipe the student's CV. The image path is only
     * changed through the upload endpoint.
     */
    public Student updateStudent(Long id, Student student) {
        Student existing = findById(id);

        if (student.getFirstName() != null)
            existing.setFirstName(student.getFirstName());
        if (student.getLastName() != null)
            existing.setLastName(student.getLastName());
        if (student.getCvText() != null)
            existing.setCvText(student.getCvText());
        if (student.getEducationDetails() != null)
            existing.setEducationDetails(student.getEducationDetails());
        if (student.getInterests() != null)
            existing.setInterests(student.getInterests());
        if (student.getSkills() != null)
            existing.setSkills(student.getSkills());
        if (student.getWorkExperience() != null)
            existing.setWorkExperience(student.getWorkExperience());

        return studentRepository.save(existing);
    }

    /** Deletes the student, everything that references them, and their login account. */
    public void deleteStudent(Long id) {
        Student student = findById(id);
        User user = student.getUser();

        recommendationRepository.deleteByStudentId(id);
        dailyLogRepository.deleteByStudentId(id);
        applicationRepository.deleteByStudentId(id);
        studentRepository.delete(student);
        if (user != null) {
            userRepository.delete(user);
        }
        deleteImageQuietly(student.getImagePath());
    }

    public List<Student> importStudentsFromCsvString(String csvContent) {
        try (Reader reader = new StringReader(csvContent)) {
            return importStudentsFromCsvReader(reader);
        } catch (IOException e) {
            throw Errors.badRequest("Could not read CSV: " + e.getMessage());
        }
    }

    /**
     * Imports all rows or none: any bad row throws, which rolls back the whole transaction.
     */
    private List<Student> importStudentsFromCsvReader(Reader reader) throws IOException {
        List<Student> createdStudents = new ArrayList<>();
        CSVFormat format = CSVFormat.DEFAULT.builder()
                .setHeader().setSkipHeaderRecord(true).setIgnoreHeaderCase(true).setTrim(true).build();
        try (CSVParser csvParser = format.parse(reader)) {
            for (String column : List.of("email", "password", "firstName", "lastName")) {
                if (!csvParser.getHeaderMap().containsKey(column)) {
                    throw Errors.badRequest("CSV is missing the '" + column + "' column");
                }
            }

            for (CSVRecord csvRecord : csvParser) {
                long line = csvRecord.getRecordNumber() + 1;
                try {
                    User user = new User();
                    user.setEmail(csvRecord.get("email"));
                    user.setPasswordHash(csvRecord.get("password"));

                    Student student = new Student();
                    student.setFirstName(csvRecord.get("firstName"));
                    student.setLastName(csvRecord.get("lastName"));
                    student.setUser(user);

                    createdStudents.add(registerStudent(student));
                } catch (ResponseStatusException e) {
                    throw new ResponseStatusException(e.getStatusCode(), "CSV line " + line + ": " + e.getReason());
                } catch (IllegalArgumentException | IllegalStateException e) {
                    throw Errors.badRequest("CSV line " + line + ": " + e.getMessage());
                }
            }
        }
        return createdStudents;
    }

    public Student updateStudentProfile(Long studentId, Student studentData) {
        Student student = findById(studentId);

        student.setFirstName(studentData.getFirstName());
        student.setLastName(studentData.getLastName());
        student.setCvText(studentData.getCvText());
        student.setEducationDetails(studentData.getEducationDetails());
        student.setWorkExperience(studentData.getWorkExperience());
        student.setSkills(studentData.getSkills());
        student.setInterests(studentData.getInterests());

        return studentRepository.save(student);
    }

    public Student updateProfileImage(Long studentId, MultipartFile image) {
        Student student = findById(studentId);

        if (image == null || image.isEmpty()) {
            throw Errors.badRequest("No image uploaded!");
        }
        String oldImage = student.getImagePath();
        student.setImagePath(saveImage(image));
        Student saved = studentRepository.save(student);
        deleteImageQuietly(oldImage);
        return saved;
    }

    /**
     * Saves an uploaded image under a random name. Only real image types are accepted and the
     * client's filename is never used, so nothing like an .html or .svg file ends up being
     * served from /uploads.
     */
    public String saveImage(MultipartFile image) {
        String contentType = image.getContentType() == null ? "" : image.getContentType().toLowerCase(Locale.ROOT);
        String extension = IMAGE_TYPES.get(contentType);
        if (extension == null) {
            throw Errors.badRequest("Only JPEG, PNG, GIF and WEBP images are allowed!");
        }
        try {
            if (!looksLikeImage(image)) {
                throw Errors.badRequest("The uploaded file is not a valid image!");
            }
        } catch (IOException e) {
            throw Errors.badRequest("Could not read the uploaded file!");
        }
        try (InputStream in = image.getInputStream()) {
            Path directory = Paths.get(UPLOAD_DIR);
            Files.createDirectories(directory);
            String filename = UUID.randomUUID() + extension;
            Files.copy(in, directory.resolve(filename), StandardCopyOption.REPLACE_EXISTING);
            return filename;
        } catch (IOException e) {
            throw new IllegalStateException("Error while saving image!", e);
        }
    }

    /** Checks the file's magic bytes, since the Content-Type header is chosen by the client. */
    private static boolean looksLikeImage(MultipartFile file) throws IOException {
        byte[] h = new byte[12];
        int n;
        try (InputStream in = file.getInputStream()) {
            n = in.readNBytes(h, 0, h.length);
        }
        boolean jpeg = n >= 3 && (h[0] & 0xFF) == 0xFF && (h[1] & 0xFF) == 0xD8 && (h[2] & 0xFF) == 0xFF;
        boolean png = n >= 8 && (h[0] & 0xFF) == 0x89 && h[1] == 'P' && h[2] == 'N' && h[3] == 'G';
        boolean gif = n >= 6 && h[0] == 'G' && h[1] == 'I' && h[2] == 'F' && h[3] == '8';
        boolean webp = n >= 12 && h[0] == 'R' && h[1] == 'I' && h[2] == 'F' && h[3] == 'F'
                && h[8] == 'W' && h[9] == 'E' && h[10] == 'B' && h[11] == 'P';
        return jpeg || png || gif || webp;
    }

    private static void deleteImageQuietly(String filename) {
        if (filename == null || filename.isBlank() || filename.contains("/") || filename.contains("\\")) {
            return;
        }
        try {
            Files.deleteIfExists(Paths.get(UPLOAD_DIR, filename));
        } catch (IOException ignored) {
            // an orphaned file is harmless
        }
    }
}
