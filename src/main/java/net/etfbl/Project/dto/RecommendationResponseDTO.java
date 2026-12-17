package net.etfbl.Project.dto;

import java.math.BigDecimal;

public class RecommendationResponseDTO {
    private Long internshipId;
    private BigDecimal score;
    private String reasoning;

    public RecommendationResponseDTO() {}

    public RecommendationResponseDTO(Long internshipId, BigDecimal score, String reasoning) {
        this.internshipId = internshipId;
        this.score = score;
        this.reasoning = reasoning;
    }

    public Long getInternshipId() {
        return internshipId;
    }

    public void setInternshipId(Long internshipId) {
        this.internshipId = internshipId;
    }

    public BigDecimal getScore() {
        return score;
    }

    public void setScore(BigDecimal score) {
        this.score = score;
    }

    public String getReasoning() {
        return reasoning;
    }

    public void setReasoning(String reasoning) {
        this.reasoning = reasoning;
    }
}
