package net.etfbl.Project.dto;

public class DailyLogDTO {
    private Long id;
    private Integer weekNumber;
    private String activityDescription;
    private Integer hoursSpent;
    private String companyComment;
    private Integer grade;

    public DailyLogDTO() {
    }

    public DailyLogDTO(Long id, Integer weekNumber, String activityDescription, Integer hoursSpent, String companyComment, Integer grade) {
        this.id = id;
        this.weekNumber = weekNumber;
        this.activityDescription = activityDescription;
        this.hoursSpent = hoursSpent;
        this.companyComment = companyComment;
        this.grade = grade;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getWeekNumber() {
        return weekNumber;
    }

    public void setWeekNumber(Integer weekNumber) {
        this.weekNumber = weekNumber;
    }

    public String getActivityDescription() {
        return activityDescription;
    }

    public void setActivityDescription(String activityDescription) {
        this.activityDescription = activityDescription;
    }

    public Integer getHoursSpent() {
        return hoursSpent;
    }

    public void setHoursSpent(Integer hoursSpent) {
        this.hoursSpent = hoursSpent;
    }

    public String getCompanyComment() {
        return companyComment;
    }

    public void setCompanyComment(String companyComment) {
        this.companyComment = companyComment;
    }

    public Integer getGrade() {
        return grade;
    }

    public void setGrade(Integer grade) {
        this.grade = grade;
    }
}
