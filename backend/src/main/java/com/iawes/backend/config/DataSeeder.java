package com.iawes.backend.config;

import com.iawes.backend.entity.Assignment;
import com.iawes.backend.entity.Department;
import com.iawes.backend.entity.Project;
import com.iawes.backend.entity.RubricCriteria;
import com.iawes.backend.entity.Submission;
import com.iawes.backend.entity.User;
import com.iawes.backend.entity.enums.AssignmentStatus;
import com.iawes.backend.entity.enums.Role;
import com.iawes.backend.entity.enums.SubmissionStatus;
import com.iawes.backend.repository.AssignmentRepository;
import com.iawes.backend.repository.DepartmentRepository;
import com.iawes.backend.repository.ProjectRepository;
import com.iawes.backend.repository.RubricCriteriaRepository;
import com.iawes.backend.repository.SubmissionRepository;
import com.iawes.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {
    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final AssignmentRepository assignmentRepository;
    private final RubricCriteriaRepository rubricCriteriaRepository;
    private final SubmissionRepository submissionRepository;
    private final ProjectRepository projectRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        Department cs = departmentRepository.findByNameIgnoreCase("Computer Science")
                .orElseGet(() -> departmentRepository.save(Department.builder().name("Computer Science").build()));
        departmentRepository.findByNameIgnoreCase("Administration")
                .orElseGet(() -> departmentRepository.save(Department.builder().name("Administration").build()));

        User superAdmin = seedUser("System Admin", "super@iawes.com", "admin123", Role.ROLE_SUPER_ADMIN, "Administration");
        User teacher = seedUser("Dr. Sarah Lee", "teacher@iawes.com", "teacher123", Role.ROLE_TEACHER, "Computer Science");
        User studentOne = seedUser("Ava Johnson", "student@iawes.com", "student123", Role.ROLE_STUDENT, "Computer Science");
        User studentTwo = seedUser("Rohan Mehta", "rohan@iawes.com", "student123", Role.ROLE_STUDENT, "Computer Science");
        User studentThree = seedUser("Priya Nair", "priya@iawes.com", "student123", Role.ROLE_STUDENT, "Computer Science");
        seedUser("TA Mike", "ta@iawes.com", "ta123", Role.ROLE_TA, "Computer Science");
        seedProject();

        if (assignmentRepository.count() == 0) {
            Assignment dbAssignment = seedAssignment(
                    teacher,
                    "Database Query Optimization Case Study",
                    "Database Systems",
                    "Tune a slow academic records system using indexing, query rewrites, and execution plan analysis.",
                    LocalDateTime.now().plusDays(5),
                    100,
                    List.of("db-query-optimization-brief.pdf"),
                    List.of(
                            rubric("Schema Understanding", 20),
                            rubric("Optimization Strategy", 40),
                            rubric("Result Validation", 20),
                            rubric("Technical Report", 20)
                    )
            );
            Assignment fullStackAssignment = seedAssignment(
                    teacher,
                    "Full Stack Student Portal Sprint",
                    "Full Stack Development",
                    "Build a dashboard workflow for student attendance, assignment tracking, and notification updates.",
                    LocalDateTime.now().plusDays(8),
                    100,
                    List.of("fullstack-portal-sprint-outline.pdf"),
                    List.of(
                            rubric("Frontend Experience", 30),
                            rubric("API Integration", 30),
                            rubric("Code Quality", 20),
                            rubric("Testing Notes", 20)
                    )
            );
            Assignment cloudAssignment = seedAssignment(
                    teacher,
                    "Cloud Deployment Reliability Review",
                    "Cloud Computing",
                    "Design a deployment plan for a three-tier learning platform with monitoring, scaling, and backup recovery.",
                    LocalDateTime.now().plusDays(10),
                    100,
                    List.of("cloud-reliability-review.pdf"),
                    List.of(
                            rubric("Architecture Design", 30),
                            rubric("Scalability Plan", 25),
                            rubric("Security Controls", 25),
                            rubric("Operations Runbook", 20)
                    )
            );

            seedSubmission(
                    dbAssignment,
                    studentOne,
                    "seed_database_optimization_ava.txt",
                    "ava-database-optimization.txt",
                    "Ava analyzed missing indexes on enrollment lookups, proposed composite indexes, and compared execution plans before and after optimization.",
                    Instant.now().minusSeconds(60L * 60 * 26),
                    SubmissionStatus.SUBMITTED,
                    18.4,
                    1,
                    0,
                    null,
                    null,
                    null
            );
            seedSubmission(
                    fullStackAssignment,
                    studentTwo,
                    "seed_fullstack_portal_rohan.txt",
                    "rohan-fullstack-portal.txt",
                    "Rohan delivered a React dashboard, REST integration notes, and a component breakdown for student progress widgets.",
                    Instant.now().minusSeconds(60L * 60 * 18),
                    SubmissionStatus.SUBMITTED,
                    11.2,
                    1,
                    0,
                    null,
                    null,
                    null
            );
            seedSubmission(
                    cloudAssignment,
                    studentThree,
                    "seed_cloud_reliability_priya.txt",
                    "priya-cloud-reliability.txt",
                    "Priya proposed a cloud deployment blueprint with autoscaling groups, managed database backups, and alert thresholds for SLA protection.",
                    Instant.now().minusSeconds(60L * 60 * 42),
                    SubmissionStatus.GRADED,
                    9.6,
                    1,
                    0,
                    84.0,
                    "Strong deployment planning with clear operational safeguards. Add deeper cost tradeoff analysis next time.",
                    Instant.now().minusSeconds(60L * 60 * 8)
            );
        }
    }

    private Assignment seedAssignment(
            User teacher,
            String title,
            String subject,
            String description,
            LocalDateTime deadline,
            int maxMarks,
            List<String> referenceFiles,
            List<RubricCriteria> rubric
    ) {
        Assignment assignment = assignmentRepository.save(Assignment.builder()
                .title(title)
                .description(description)
                .subject(subject)
                .deadline(deadline)
                .maxMarks(maxMarks)
                .createdBy(teacher)
                .status(AssignmentStatus.PUBLISHED)
                .referenceFiles(referenceFiles)
                .build());
        rubricCriteriaRepository.saveAll(
                rubric.stream()
                        .map(item -> RubricCriteria.builder()
                                .assignment(assignment)
                                .criteriaName(item.getCriteriaName())
                                .maxMarks(item.getMaxMarks())
                                .build())
                        .toList()
        );
        return assignment;
    }

    private RubricCriteria rubric(String criteriaName, int maxMarks) {
        return RubricCriteria.builder()
                .criteriaName(criteriaName)
                .maxMarks(maxMarks)
                .build();
    }

    private void seedSubmission(
            Assignment assignment,
            User student,
            String storedFileName,
            String originalFileName,
            String contentText,
            Instant submittedAt,
            SubmissionStatus status,
            double similarityScore,
            int versionNumber,
            int latePenaltyApplied,
            Double totalMarks,
            String feedbackText,
            Instant gradedAt
    ) {
        submissionRepository.save(Submission.builder()
                .assignment(assignment)
                .student(student)
                .fileUrl("/api/files/" + storedFileName)
                .fileOriginalName(originalFileName)
                .fileType("text/plain")
                .fileSize((long) contentText.length())
                .contentText(contentText)
                .submittedAt(submittedAt)
                .status(status)
                .totalMarks(totalMarks)
                .feedbackText(feedbackText)
                .gradedAt(gradedAt)
                .similarityScore(similarityScore)
                .versionNumber(versionNumber)
                .latePenaltyApplied(latePenaltyApplied)
                .build());
    }

    private void seedProject() {
        projectRepository.findByNameIgnoreCase("LMS Project").orElseGet(() ->
                projectRepository.save(Project.builder()
                        .name("LMS Project")
                        .description("Online assignment submission and grading system using the testdb MySQL database.")
                        .databaseName("testdb")
                        .ownerName("Bhavana")
                        .build()));
    }

    private User seedUser(String name, String email, String rawPassword, Role role, String departmentName) {
        return userRepository.findByEmailIgnoreCase(email).orElseGet(() -> {
            Department dep = departmentRepository.findByNameIgnoreCase(departmentName)
                    .orElseGet(() -> departmentRepository.save(Department.builder().name(departmentName).build()));
            return userRepository.save(User.builder()
                    .name(name)
                    .email(email)
                    .password(passwordEncoder.encode(rawPassword))
                    .role(role)
                    .department(dep)
                    .build());
        });
    }
}
