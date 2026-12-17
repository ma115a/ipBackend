package net.etfbl.Project.dto;

import java.math.BigDecimal;
import net.etfbl.Project.model.Company;

public class AiRecommendationDTO {
    private Long id;
    private Long internshipId;
    private String internshipTitle;
    private Company company;
    private BigDecimal compatibilityScore;
    private String reasoning;

    public AiRecommendationDTO() {
    }

    public AiRecommendationDTO(Long id, Long internshipId, String internshipTitle, Company company, BigDecimal compatibilityScore, String reasoning) {
        this.id = id;
        this.internshipId = internshipId;
        this.internshipTitle = internshipTitle;
        this.company = company;
        this.compatibilityScore = compatibilityScore;
        this.reasoning = reasoning;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getInternshipId() {
        return internshipId;
    }

    public void setInternshipId(Long internshipId) {
        this.internshipId = internshipId;
    }

    public String getInternshipTitle() {
        return internshipTitle;
    }

    public void setInternshipTitle(String internshipTitle) {
        this.internshipTitle = internshipTitle;
    }

    public Company getCompany() {
        return company;
    }

    public void setCompany(Company company) {
        this.company = company;
    }

    public BigDecimal getCompatibilityScore() {
        return compatibilityScore;
    }

    public void setCompatibilityScore(BigDecimal compatibilityScore) {
        this.compatibilityScore = compatibilityScore;
    }

    public String getReasoning() {
        return reasoning;
    }

    public void setReasoning(String reasoning) {
        this.reasoning = reasoning;
    }
}
