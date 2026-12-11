package com.prepmate.model;

import jakarta.persistence.*;

@Entity
@Table(name = "company_prep_modules")
public class CompanyPrepModule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "company_name", nullable = false, length = 100)
    private String companyName;

    @Column(nullable = false, length = 30)
    private String category = "SERVICE_BASED"; // PRODUCT_BASED | SERVICE_BASED | STARTUPS

    @Column(name = "logo_url", length = 300)
    private String logoUrl;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "official_website", length = 255)
    private String officialWebsite;

    @Column(name = "careers_page_url", length = 255)
    private String careersPageUrl;

    @Column(name = "track_name", nullable = false, length = 140)
    private String trackName;

    @Column(name = "fresher_roles", columnDefinition = "TEXT")
    private String fresherRoles;

    @Column(name = "job_description", columnDefinition = "TEXT")
    private String jobDescription;

    @Column(name = "required_skills", columnDefinition = "TEXT")
    private String requiredSkills;

    @Column(name = "eligibility_criteria", columnDefinition = "TEXT")
    private String eligibilityCriteria;

    @Column(name = "selection_process", columnDefinition = "TEXT")
    private String selectionProcess;

    @Column(name = "interview_rounds", length = 255)
    private String interviewRounds;

    @Column(name = "interview_rounds_detailed", columnDefinition = "TEXT")
    private String interviewRoundsDetailed;

    @Column(name = "preparation_roadmap", columnDefinition = "TEXT")
    private String preparationRoadmap;

    @Column(name = "difficulty_level", length = 20)
    private String difficultyLevel = "MEDIUM"; // EASY | MEDIUM | HARD

    @Column(name = "exam_pattern", nullable = false, columnDefinition = "TEXT")
    private String examPattern;

    @Column(name = "key_topics", nullable = false, columnDefinition = "TEXT")
    private String keyTopics;

    @Column(name = "sample_questions", nullable = false, columnDefinition = "TEXT")
    private String sampleQuestions;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String tips;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getLogoUrl() { return logoUrl; }
    public void setLogoUrl(String logoUrl) { this.logoUrl = logoUrl; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getOfficialWebsite() { return officialWebsite; }
    public void setOfficialWebsite(String officialWebsite) { this.officialWebsite = officialWebsite; }
    public String getCareersPageUrl() { return careersPageUrl; }
    public void setCareersPageUrl(String careersPageUrl) { this.careersPageUrl = careersPageUrl; }
    public String getTrackName() { return trackName; }
    public void setTrackName(String trackName) { this.trackName = trackName; }
    public String getFresherRoles() { return fresherRoles; }
    public void setFresherRoles(String fresherRoles) { this.fresherRoles = fresherRoles; }
    public String getJobDescription() { return jobDescription; }
    public void setJobDescription(String jobDescription) { this.jobDescription = jobDescription; }
    public String getRequiredSkills() { return requiredSkills; }
    public void setRequiredSkills(String requiredSkills) { this.requiredSkills = requiredSkills; }
    public String getEligibilityCriteria() { return eligibilityCriteria; }
    public void setEligibilityCriteria(String eligibilityCriteria) { this.eligibilityCriteria = eligibilityCriteria; }
    public String getSelectionProcess() { return selectionProcess; }
    public void setSelectionProcess(String selectionProcess) { this.selectionProcess = selectionProcess; }
    public String getInterviewRounds() { return interviewRounds; }
    public void setInterviewRounds(String interviewRounds) { this.interviewRounds = interviewRounds; }
    public String getInterviewRoundsDetailed() { return interviewRoundsDetailed; }
    public void setInterviewRoundsDetailed(String interviewRoundsDetailed) { this.interviewRoundsDetailed = interviewRoundsDetailed; }
    public String getPreparationRoadmap() { return preparationRoadmap; }
    public void setPreparationRoadmap(String preparationRoadmap) { this.preparationRoadmap = preparationRoadmap; }
    public String getDifficultyLevel() { return difficultyLevel; }
    public void setDifficultyLevel(String difficultyLevel) { this.difficultyLevel = difficultyLevel; }
    public String getExamPattern() { return examPattern; }
    public void setExamPattern(String examPattern) { this.examPattern = examPattern; }
    public String getKeyTopics() { return keyTopics; }
    public void setKeyTopics(String keyTopics) { this.keyTopics = keyTopics; }
    public String getSampleQuestions() { return sampleQuestions; }
    public void setSampleQuestions(String sampleQuestions) { this.sampleQuestions = sampleQuestions; }
    public String getTips() { return tips; }
    public void setTips(String tips) { this.tips = tips; }
}
