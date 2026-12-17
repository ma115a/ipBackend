package net.etfbl.Project.services;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import net.etfbl.Project.dto.AiRecommendationDTO;
import net.etfbl.Project.dto.RecommendationResponseDTO;
import net.etfbl.Project.model.AiRecommendation;
import net.etfbl.Project.model.Internship;
import net.etfbl.Project.model.Student;
import net.etfbl.Project.repository.AiRecommendationRepository;

@Service
public class AiRecommendationService {

    private static final Logger log = LoggerFactory.getLogger(AiRecommendationService.class);
    private static final String GEMINI_URL = "https://generativelanguage.googleapis.com/v1beta/models/%s:generateContent";
    private static final int MAX_RESULTS = 5;

    private final String apiKey;
    private final String model;
    private final AiRecommendationRepository recommendationRepository;
    private final InternshipService internshipService;
    private final TransactionTemplate transactionTemplate;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public AiRecommendationService(AiRecommendationRepository recommendationRepository,
            InternshipService internshipService, PlatformTransactionManager transactionManager,
            @Value("${gemini.api.key:}") String apiKey,
            @Value("${gemini.model:gemini-3.5-flash-lite}") String model) {
        this.recommendationRepository = recommendationRepository;
        this.internshipService = internshipService;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
        this.apiKey = apiKey;
        this.model = model;

        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(10));
        requestFactory.setReadTimeout(Duration.ofSeconds(60));
        this.restTemplate = new RestTemplate(requestFactory);
    }

    /**
     * Asks Gemini to rank the open internships for this student and stores the result, replacing
     * the student's previous recommendations. Returns the top results, best first.
     */
    public List<AiRecommendation> getRecommendations(Student student) {
        List<Internship> openInternships = internshipService.getAllWithCompanies().stream()
                .filter(Internship::isActive)
                .filter(i -> i.getCompany() != null && i.getCompany().isApproved())
                .collect(Collectors.toList());

        if (openInternships.isEmpty()) {
            return new ArrayList<>();
        }
        if (apiKey == null || apiKey.isBlank()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "AI recommendations are not configured.");
        }

        String aiResponse = callGeminiApi(buildPrompt(student, openInternships));
        List<RecommendationResponseDTO> ranked = parseAiResponse(aiResponse);

        List<AiRecommendation> recommendations = new ArrayList<>();
        for (RecommendationResponseDTO dto : ranked) {
            openInternships.stream()
                    .filter(i -> i.getId().equals(dto.getInternshipId()))
                    .findFirst()
                    .ifPresent(internship -> {
                        AiRecommendation recommendation = new AiRecommendation();
                        recommendation.setStudent(student);
                        recommendation.setInternship(internship);
                        recommendation.setCompatibilityScore(dto.getScore());
                        recommendation.setReasoning(dto.getReasoning());
                        recommendations.add(recommendation);
                    });
        }

        List<AiRecommendation> top = recommendations.stream()
                .sorted(Comparator.comparing(AiRecommendation::getCompatibilityScore).reversed())
                .limit(MAX_RESULTS)
                .collect(Collectors.toList());

        // Replace the student's old results in one transaction, after the (slow) API call.
        return transactionTemplate.execute(status -> {
            recommendationRepository.deleteByStudentId(student.getId());
            return recommendationRepository.saveAll(top);
        });
    }

    public List<AiRecommendationDTO> getRecommendationsDTO(Student student) {
        return getRecommendations(student).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    private AiRecommendationDTO mapToDTO(AiRecommendation rec) {
        return new AiRecommendationDTO(
                rec.getId(),
                rec.getInternship().getId(),
                rec.getInternship().getTitle(),
                rec.getInternship().getCompany(),
                rec.getCompatibilityScore(),
                rec.getReasoning());
    }

    private String buildPrompt(Student student, List<Internship> internships) {
        StringBuilder sb = new StringBuilder();
        sb.append("Given the following student CV data:\n");
        sb.append("Skills: ").append(orEmpty(student.getSkills())).append("\n");
        sb.append("Interests: ").append(orEmpty(student.getInterests())).append("\n");
        sb.append("Education: ").append(orEmpty(student.getEducationDetails())).append("\n");
        sb.append("Work Experience: ").append(orEmpty(student.getWorkExperience())).append("\n");
        sb.append("About: ").append(orEmpty(student.getCvText())).append("\n\n");

        sb.append("And the following list of active internships:\n");
        for (Internship i : internships) {
            sb.append("ID: ").append(i.getId()).append("\n");
            sb.append("Title: ").append(orEmpty(i.getTitle())).append("\n");
            sb.append("Description: ").append(orEmpty(i.getDescription())).append("\n");
            sb.append("Technologies: ").append(orEmpty(i.getTechnologies())).append("\n");
            sb.append("Requirements: ").append(orEmpty(i.getRequirements())).append("\n---\n");
        }

        sb.append("\nEvaluate the compatibility of each internship with the student. ");
        sb.append("Return the result ONLY as a JSON array of objects with the following keys: ");
        sb.append("\"internshipId\" (number), \"score\" (decimal between 0.0 and 1.0), and \"reasoning\" (short text). ");
        sb.append("Do not include any other text in your response.");

        return sb.toString();
    }

    private static String orEmpty(String s) {
        return s == null ? "-" : s;
    }

    private String callGeminiApi(String prompt) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        // Key in a header rather than the URL, so it doesn't end up in logs.
        headers.set("x-goog-api-key", apiKey);

        Map<String, Object> body = Map.of(
                "contents", List.of(Map.of("parts", List.of(Map.of("text", prompt)))),
                "generationConfig", Map.of("responseMimeType", "application/json"));

        try {
            String requestBody = objectMapper.writeValueAsString(body);
            return restTemplate.postForObject(String.format(GEMINI_URL, model),
                    new HttpEntity<>(requestBody, headers), String.class);
        } catch (RestClientException | JsonProcessingException e) {
            log.error("Gemini request failed (model {}): {}", model, e.getMessage());
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "The AI service is currently unavailable.");
        }
    }

    private List<RecommendationResponseDTO> parseAiResponse(String aiResponse) {
        List<RecommendationResponseDTO> list = new ArrayList<>();
        try {
            JsonNode root = objectMapper.readTree(aiResponse == null ? "" : aiResponse);
            String text = root.path("candidates").path(0).path("content").path("parts").path(0).path("text").asText("");

            // Strip a markdown code fence if the model added one anyway.
            int fence = text.indexOf("```");
            if (fence >= 0) {
                int start = text.indexOf('\n', fence);
                int end = text.lastIndexOf("```");
                if (start >= 0 && end > start) {
                    text = text.substring(start + 1, end);
                }
            }

            JsonNode array = objectMapper.readTree(text);
            if (!array.isArray()) {
                throw new IllegalStateException("response is not a JSON array");
            }
            for (JsonNode node : array) {
                if (!node.path("internshipId").canConvertToLong() || !node.path("score").isNumber()) {
                    continue; // skip malformed entries instead of failing the whole response
                }
                double score = Math.max(0, Math.min(1, node.path("score").asDouble()));
                RecommendationResponseDTO dto = new RecommendationResponseDTO();
                dto.setInternshipId(node.path("internshipId").asLong());
                dto.setScore(BigDecimal.valueOf(score).setScale(2, RoundingMode.HALF_UP));
                dto.setReasoning(node.path("reasoning").asText(""));
                list.add(dto);
            }
        } catch (JsonProcessingException | IllegalStateException e) {
            log.error("Could not parse Gemini response: {}", e.getMessage());
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "The AI service returned an invalid response.");
        }
        return list;
    }
}
