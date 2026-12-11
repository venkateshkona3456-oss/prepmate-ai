package com.prepmate.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public final class RequestDtos {

    private RequestDtos() {}

    public record RegisterRequest(
            @NotBlank(message = "Full name is required")
            @Size(min = 2, max = 120, message = "Full name must be 2 to 120 characters")
            String fullName,

            @NotBlank(message = "Email is required")
            @Email(message = "Please enter a valid email address")
            String email,

            @NotBlank(message = "Password is required")
            @Size(min = 6, max = 100, message = "Password must be at least 6 characters")
            String password,

            String college,
            String branch,

            @Min(value = 2020, message = "Invalid graduation year")
            @Max(value = 2035, message = "Invalid graduation year")
            Integer graduationYear,

            String targetRole,
            String targetCompanies
    ) {}

    public record LoginRequest(
            @NotBlank(message = "Email is required")
            @Email(message = "Please enter a valid email address")
            String email,

            @NotBlank(message = "Password is required")
            String password
    ) {}

    public record ProfileUpdateRequest(
            @NotBlank(message = "Full name is required")
            @Size(min = 2, max = 120)
            String fullName,
            String college,
            String branch,
            @Min(2020) @Max(2035)
            Integer graduationYear,
            @NotBlank(message = "Target role is required")
            @Size(min = 2, max = 120, message = "Target role must be 2 to 120 characters")
            String targetRole,
            String targetCompanies
    ) {}

    public record TargetRoleUpdateRequest(
            @NotBlank(message = "Target role is required")
            @Size(min = 2, max = 120, message = "Target role must be 2 to 120 characters")
            String targetRole
    ) {}

    public record AptitudeAttemptRequest(
            @NotBlank(message = "Category is required")
            String category,

            @NotNull @Min(value = 1, message = "Total questions must be at least 1")
            Integer totalQuestions,

            @NotNull @Min(value = 0, message = "Correct answers cannot be negative")
            Integer correctAnswers,

            @NotNull @Min(0) @Max(100)
            Double scorePercent
    ) {}

    public record CodingSubmitRequest(
            @NotNull(message = "Problem ID is required")
            Long problemId,

            @NotBlank(message = "Language is required")
            String language,

            @NotBlank(message = "Please write your code before submitting")
            @Size(min = 5, message = "Submitted code is too short")
            String submittedCode
    ) {}

    public record DailyTaskRequest(
            @NotBlank(message = "Task title is required")
            @Size(min = 2, max = 200, message = "Task title must be under 200 characters")
            String title,

            @NotBlank(message = "Category is required")
            String category,

            @NotNull @Min(5) @Max(480)
            Integer estimatedMinutes
    ) {}

    public record InterviewStartRequest(
            @NotBlank(message = "Company is required")
            String company,

            @NotBlank(message = "Interview type is required")
            String interviewType,

            @NotBlank(message = "Role title is required")
            String roleTitle
    ) {}

    public record InterviewReplyRequest(
            @NotNull(message = "Session ID is required")
            Long sessionId,

            String answer,
            boolean finish
    ) {}

    public record ResumeAnalyzeRequest(
            @NotBlank(message = "Target role is required")
            String targetRole,

            @NotBlank(message = "Resume content is required")
            @Size(min = 30, message = "Please provide at least 30 characters of resume text")
            String resumeText
    ) {}

    public record CareerGuidanceRequest(
            @NotBlank(message = "Question cannot be empty")
            @Size(min = 3, max = 2000, message = "Question must be between 3 and 2000 characters")
            String query
    ) {}

    // Admin DTOs
    public record CompanyModuleRequest(
            @NotBlank(message = "Company name is required")
            String companyName,
            String category,
            String logoUrl,
            String description,
            String officialWebsite,
            String careersPageUrl,
            @NotBlank(message = "Track name is required")
            String trackName,
            String fresherRoles,
            String jobDescription,
            String requiredSkills,
            String eligibilityCriteria,
            String selectionProcess,
            String interviewRounds,
            String interviewRoundsDetailed,
            String preparationRoadmap,
            String difficultyLevel,
            @NotBlank(message = "Exam pattern is required")
            String examPattern,
            @NotBlank(message = "Key topics are required")
            String keyTopics,
            @NotBlank(message = "Sample questions are required")
            String sampleQuestions,
            @NotBlank(message = "Preparation tips are required")
            String tips
    ) {}

    public record CompanyQuestionRequest(
            @NotBlank(message = "Question type is required")
            String questionType,
            String difficulty,
            @NotBlank(message = "Question text is required")
            String questionText,
            @NotBlank(message = "Answer is required")
            String answerText,
            String explanation,
            String javaSolution,
            String pythonSolution,
            String sqlSolution,
            LocalDate interviewDate,
            String sourceType,
            String sourceLabel
    ) {}

    public record CompanyTaskCreateRequest(
            @NotBlank(message = "Task title is required")
            @Size(min = 2, max = 200)
            String title,
            String frequency
    ) {}

    public record AptitudeQuestionRequest(
            @NotBlank(message = "Category is required")
            String category,
            @NotBlank(message = "Topic is required")
            String topic,
            @NotBlank(message = "Difficulty is required")
            String difficulty,
            @NotBlank(message = "Question text is required")
            String questionText,
            @NotBlank(message = "Option A is required")
            String optionA,
            @NotBlank(message = "Option B is required")
            String optionB,
            @NotBlank(message = "Option C is required")
            String optionC,
            @NotBlank(message = "Option D is required")
            String optionD,
            @NotBlank(message = "Correct option is required")
            @Pattern(regexp = "^[A-Da-d]$", message = "Correct option must be A, B, C, or D")
            String correctOption,
            @NotBlank(message = "Explanation is required")
            String explanation
    ) {}

    public record CodingProblemRequest(
            @NotBlank(message = "Title is required")
            String title,
            @NotBlank(message = "Language is required")
            String language,
            @NotBlank(message = "Difficulty is required")
            String difficulty,
            @NotBlank(message = "Topic is required")
            String topic,
            @NotBlank(message = "Description is required")
            String description,
            String sampleInput,
            String sampleOutput,
            @NotBlank(message = "Starter code is required")
            String starterCode,
            String solutionHint
    ) {}

    public record AdminTaskRequest(
            @NotBlank(message = "Task title is required")
            @Size(min = 2, max = 200)
            String title,
            String description,
            @NotBlank(message = "Category is required")
            String category,
            @NotBlank(message = "Frequency is required")
            String frequency,
            @NotNull @Min(5) @Max(480)
            Integer estimatedMinutes,
            @NotNull @Min(5) @Max(500)
            Integer points,
            LocalDate dueDate,
            Boolean active,
            Long companyId
    ) {}

    public record PlacementNotificationRequest(
            @NotBlank(message = "Title is required")
            @Size(min = 2, max = 180)
            String title,
            String company,
            @NotBlank(message = "Message is required")
            String message,
            String priority,
            Boolean active
    ) {}

    public record StudentStatusRequest(
            Boolean active,
            String targetRole,
            Integer streakDays
    ) {}

    public record DriveStartRequest(
            Long companyId,
            String companyName,
            @NotBlank(message = "Target role is required")
            String roleTitle
    ) {}

    public record DriveAptitudeSubmitRequest(
            @NotNull(message = "Drive ID is required")
            Long driveId,
            @NotNull @Min(1)
            Integer totalQuestions,
            @NotNull @Min(0)
            Integer correctAnswers
    ) {}

    public record DriveCodingSubmitRequest(
            @NotNull(message = "Drive ID is required")
            Long driveId,
            @NotBlank(message = "Language is required")
            String language,
            @NotBlank(message = "Code solution is required")
            @Size(min = 5, message = "Submitted code is too short")
            String code
    ) {}

    public record DriveInterviewSubmitRequest(
            @NotNull(message = "Drive ID is required")
            Long driveId,
            @NotBlank(message = "Response is required")
            String answer
    ) {}

    public record EligibilityCheckRequest(
            @NotNull @DecimalMin("0.0") @DecimalMax("10.0")
            Double cgpa,
            @NotNull @Min(0) @Max(20)
            Integer activeBacklogs,
            @NotBlank(message = "Branch is required")
            String branch,
            @NotNull @Min(2020) @Max(2035)
            Integer graduationYear,
            String category
    ) {}

    public record ProjectDefenseStartRequest(
            @NotBlank(message = "Project title is required")
            @Size(min = 2, max = 160)
            String projectTitle,
            @NotBlank(message = "Tech stack is required")
            @Size(min = 2, max = 255)
            String techStack,
            @NotBlank(message = "Project description is required")
            @Size(min = 10, max = 4000)
            String projectDescription,
            String targetRole
    ) {}

    public record ProjectDefenseReplyRequest(
            @NotNull(message = "Session ID is required")
            Long sessionId,
            String answer,
            boolean finish
    ) {}

    public record AdaptiveAptitudeStartRequest(
            String category,
            Integer questionCount
    ) {}

    public record AdaptiveAptitudeAnswerRequest(
            @NotNull(message = "Session ID is required")
            Long sessionId,
            @NotNull(message = "Question ID is required")
            Long questionId,
            @NotBlank(message = "Selected option is required")
            @Pattern(regexp = "^[A-Da-d]$")
            String selectedOption
    ) {}

    public record GroupDiscussionStartRequest(
            @NotBlank(message = "GD topic is required")
            @Size(min = 5, max = 255)
            String topic,
            String stance
    ) {}

    public record GroupDiscussionReplyRequest(
            @NotNull(message = "Session ID is required")
            Long sessionId,
            String contribution,
            boolean finish
    ) {}
}
