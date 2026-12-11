package com.prepmate.config;

import com.prepmate.model.*;
import com.prepmate.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.time.LocalDate;
import java.util.List;

@Component
@Order(1)
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final AptitudeQuestionRepository aptitudeRepo;
    private final CodingProblemRepository codingRepo;
    private final CompanyPrepModuleRepository companyRepo;
    private final UserRepository userRepo;
    private final AdminTaskRepository adminTaskRepo;
    private final PlacementNotificationRepository notificationRepo;
    private final PasswordEncoder passwordEncoder;
    private final JdbcTemplate jdbcTemplate;
    private final DataSource dataSource;

    @Value("${app.admin.email:admin@prepmate.ai}")
    private String adminEmail;

    @Value("${app.admin.password:Admin@123}")
    private String adminPassword;

    public DataSeeder(
            AptitudeQuestionRepository aptitudeRepo,
            CodingProblemRepository codingRepo,
            CompanyPrepModuleRepository companyRepo,
            UserRepository userRepo,
            AdminTaskRepository adminTaskRepo,
            PlacementNotificationRepository notificationRepo,
            PasswordEncoder passwordEncoder,
            JdbcTemplate jdbcTemplate,
            DataSource dataSource
    ) {
        this.aptitudeRepo = aptitudeRepo;
        this.codingRepo = codingRepo;
        this.companyRepo = companyRepo;
        this.userRepo = userRepo;
        this.adminTaskRepo = adminTaskRepo;
        this.notificationRepo = notificationRepo;
        this.passwordEncoder = passwordEncoder;
        this.jdbcTemplate = jdbcTemplate;
        this.dataSource = dataSource;
    }

    @Override
    public void run(String... args) {
        migrateLegacyMysqlColumnsIfNeeded();
        backfillLegacyUsers();
        seedAdminUser();
        seedAptitudeQuestions();
        seedCodingProblems();
        seedCompanyModules();
        seedAdminTasks();
        seedNotifications();
    }

    private void migrateLegacyMysqlColumnsIfNeeded() {
        try (Connection conn = dataSource.getConnection()) {
            String product = conn.getMetaData().getDatabaseProductName();
            if (product != null && product.toLowerCase().contains("mysql")) {
                jdbcTemplate.execute("ALTER TABLE company_prep_modules MODIFY COLUMN company_name VARCHAR(100) NOT NULL");
                jdbcTemplate.execute("ALTER TABLE aptitude_questions MODIFY COLUMN category VARCHAR(30) NOT NULL");
                jdbcTemplate.execute("ALTER TABLE aptitude_questions MODIFY COLUMN difficulty VARCHAR(20) DEFAULT 'MEDIUM'");
                jdbcTemplate.execute("ALTER TABLE coding_problems MODIFY COLUMN language VARCHAR(20) NOT NULL");
                jdbcTemplate.execute("ALTER TABLE coding_problems MODIFY COLUMN difficulty VARCHAR(20) DEFAULT 'MEDIUM'");
            }
        } catch (Exception ex) {
            log.debug("Skipped legacy MySQL enum widening check: {}", ex.getMessage());
        }
    }

    private void backfillLegacyUsers() {
        List<User> all = userRepo.findAll();
        boolean changed = false;
        for (User u : all) {
            boolean uChanged = false;
            if (u.getRole() == null || u.getRole().isBlank()) {
                u.setRole("STUDENT");
                uChanged = true;
            }
            if (u.getActive() == null) {
                u.setActive(true);
                uChanged = true;
            }
            if (u.getPoints() == null) {
                u.setPoints(0);
                uChanged = true;
            }
            if (u.getStreakDays() == null) {
                u.setStreakDays(1);
                uChanged = true;
            }
            if (u.getReadinessScore() == null) {
                u.setReadinessScore(45);
                uChanged = true;
            }
            if (uChanged) {
                userRepo.save(u);
                changed = true;
            }
        }
        if (changed) {
            log.info("Backfilled legacy user defaults.");
        }
    }

    private void seedAdminUser() {
        String email = adminEmail.trim().toLowerCase();
        if (userRepo.existsByEmail(email)) {
            return;
        }
        User admin = new User();
        admin.setFullName("Placement Admin");
        admin.setEmail(email);
        admin.setPasswordHash(passwordEncoder.encode(adminPassword));
        admin.setRole("ADMIN");
        admin.setTargetRole("Placement Coordinator");
        admin.setActive(true);
        userRepo.save(admin);
    }

    private void seedAptitudeQuestions() {
        List<AptitudeQuestion> bank = List.of(
                apt("QUANTITATIVE", "Time & Work", "EASY",
                        "A can complete a piece of work in 12 days and B can complete the same work in 18 days. If they work together, in how many days will the work be completed?",
                        "6.5 days", "7.2 days", "8 days", "9 days", "B",
                        "Combined 1 day work = 1/12 + 1/18 = 5/36. Total days = 36/5 = 7.2 days."),
                apt("QUANTITATIVE", "Percentages", "EASY",
                        "If the price of a laptop increases by 20% and then decreases by 20%, what is the net percentage change?",
                        "0% change", "4% increase", "4% decrease", "2% decrease", "C",
                        "Net change = +20 - 20 + (20 * -20)/100 = -4%, i.e., 4% decrease."),
                apt("QUANTITATIVE", "Probability", "MEDIUM",
                        "Two fair dice are thrown simultaneously. What is the probability of getting a sum of 8?",
                        "5/36", "1/6", "7/36", "1/9", "A",
                        "Favorable outcomes: (2,6),(3,5),(4,4),(5,3),(6,2) = 5. Total outcomes = 36. Probability = 5/36."),
                apt("QUANTITATIVE", "Speed, Time & Distance", "MEDIUM",
                        "A train 150m long passes a pole in 15 seconds. What is its speed in km/hr?",
                        "36 km/hr", "40 km/hr", "45 km/hr", "54 km/hr", "A",
                        "Speed = 150/15 = 10 m/s = 10 * (18/5) = 36 km/hr."),
                apt("QUANTITATIVE", "Permutations & Combinations", "HARD",
                        "In how many different ways can the letters of the word 'PLACEMENT' be arranged so that all vowels always come together?",
                        "15120", "30240", "45360", "60480", "A",
                        "PLACEMENT has 6 distinct consonants and 3 vowels (A, E, E). Treating vowels as 1 unit gives 7! = 5040 ways, times 3!/2! = 3 vowel arrangements = 15120."),
                apt("QUANTITATIVE", "Mixtures & Profit", "HARD",
                        "A vessel contains 60 liters of milk. 12 liters of milk is taken out and replaced with water. This process is repeated once more. How much milk is left?",
                        "36 liters", "38.4 liters", "40 liters", "42.5 liters", "B",
                        "Remaining milk = 60 * (1 - 12/60)^2 = 60 * (4/5)^2 = 60 * 16/25 = 38.4 liters."),
                apt("LOGICAL", "Number Series", "EASY",
                        "Find the next number in the series: 2, 6, 12, 20, 30, ?",
                        "40", "42", "44", "46", "B",
                        "Differences are +4, +6, +8, +10, so next difference is +12. 30 + 12 = 42."),
                apt("LOGICAL", "Syllogism", "MEDIUM",
                        "All coders are thinkers. Some thinkers are leaders. Conclusion I: Some coders are leaders. Conclusion II: All leaders are thinkers.",
                        "Only I follows", "Only II follows", "Both follow", "Neither follows", "D",
                        "Neither conclusion necessarily follows from the given statements."),
                apt("LOGICAL", "Coding-Decoding", "EASY",
                        "If PREP is coded as QSFQ, how is MATE coded?",
                        "NBUF", "NBVG", "OCUF", "MBUF", "A",
                        "Each letter is shifted forward by +1: M->N, A->B, T->U, E->F."),
                apt("LOGICAL", "Seating & Scheduling", "HARD",
                        "Six candidates P, Q, R, S, T, U sit in a row facing north. P is 2nd from left, U is at an extreme end, Q sits between P and R, and S sits to the right of R. Who is 4th from left?",
                        "Q", "R", "S", "T", "B",
                        "From constraints: T, P, Q, R, S, U -> 1:T, 2:P, 3:Q, 4:R, 5:S, 6:U. Thus R is 4th from the left."),
                apt("VERBAL", "Grammar", "EASY",
                        "Choose the correct sentence:",
                        "Neither of the students have submitted the project.",
                        "Neither of the students has submitted the project.",
                        "Neither of the student has submitted the project.",
                        "Neither of the students are submitting the project.", "B",
                        "\"Neither of\" takes a singular verb, so \"has submitted\" is correct."),
                apt("VERBAL", "Synonyms", "MEDIUM",
                        "Choose the word closest in meaning to \"CONCISE\":",
                        "Verbose", "Succinct", "Ambiguous", "Redundant", "B",
                        "\"Concise\" means brief and clearly expressed, which matches \"Succinct\"."),
                apt("VERBAL", "Critical Reasoning", "HARD",
                        "A company increased remote work days and saw a 15% drop in office utility costs, yet overall quarterly expenditure rose. Which most weakens the claim that remote work raised costs?",
                        "Office utilities form a small share of expenses.",
                        "The company hired 30% more engineers during the same quarter.",
                        "Employees reported higher satisfaction working from home.",
                        "Software license fees remained unchanged.", "B",
                        "Hiring 30% more engineers explains why total expenditure increased despite utility savings.")
        );

        java.util.Set<String> existing = aptitudeRepo.findAll().stream()
                .map(q -> q.getQuestionText().trim().toLowerCase())
                .collect(java.util.stream.Collectors.toSet());
        List<AptitudeQuestion> toAdd = bank.stream()
                .filter(q -> !existing.contains(q.getQuestionText().trim().toLowerCase()))
                .toList();
        if (!toAdd.isEmpty()) {
            aptitudeRepo.saveAll(toAdd);
        }
    }

    private void seedCodingProblems() {
        if (codingRepo.count() > 0) return;

        codingRepo.saveAll(List.of(
                code("Two Sum Indices", "JAVA", "EASY", "Arrays & HashMap",
                        "Given an array of integers nums and an integer target, return indices of the two numbers such that they add up to target.",
                        "nums = [2, 7, 11, 15], target = 9", "[0, 1]",
                        "import java.util.*;\n\npublic class Solution {\n    public static int[] twoSum(int[] nums, int target) {\n        // Write your code here\n        return new int[]{};\n    }\n}",
                        "Use a HashMap to store value -> index in O(n) time."),
                code("Valid Palindrome Check", "JAVA", "EASY", "Strings",
                        "Write a Java method to check if a given string is a palindrome, ignoring non-alphanumeric characters and case.",
                        "\"A man, a plan, a canal: Panama\"", "true",
                        "public class Solution {\n    public static boolean isPalindrome(String s) {\n        // Write your code here\n        return false;\n    }\n}",
                        "Use two pointers from start and end, skipping non-alphanumeric characters."),
                code("First Non-Repeating Character", "PYTHON", "EASY", "Strings & Hashing",
                        "Given a string s, find the first non-repeating character in it and return its index. If it does not exist, return -1.",
                        "s = \"prepmate\"", "0",
                        "def first_uniq_char(s: str) -> int:\n    # Write your code here\n    pass",
                        "Use collections.Counter to count character frequencies in O(n)."),
                code("Merge Overlapping Intervals", "PYTHON", "MEDIUM", "Sorting & Intervals",
                        "Given an array of intervals where intervals[i] = [start_i, end_i], merge all overlapping intervals.",
                        "[[1,3],[2,6],[8,10],[15,18]]", "[[1,6],[8,10],[15,18]]",
                        "def merge_intervals(intervals: list[list[int]]) -> list[list[int]]:\n    # Write your code here\n    pass",
                        "Sort intervals by start time, then merge if current start <= previous end."),
                code("Second Highest Salary", "SQL", "MEDIUM", "Subqueries & Aggregate",
                        "Write a SQL query to report the second highest distinct salary from the Employee table. If there is no second highest salary, return NULL.",
                        "Employee(id, salary): (1, 100), (2, 200), (3, 300)", "SecondHighestSalary: 200",
                        "-- Write your MySQL query below\nSELECT ",
                        "Use MAX(salary) WHERE salary < (SELECT MAX(salary) FROM Employee)."),
                code("Department Top Earners", "SQL", "MEDIUM", "Window Functions & Joins",
                        "Write a SQL query to find employees who earn the highest salary in each department.",
                        "Employee(id, name, salary, deptId), Department(id, name)", "IT | Max | 90000",
                        "-- Write your MySQL query below\nSELECT ",
                        "Use DENSE_RANK() OVER (PARTITION BY deptId ORDER BY salary DESC).")
        ));
    }

    private void seedCompanyModules() {
        if (companyRepo.count() > 0) return;

        companyRepo.saveAll(List.of(
                company("TCS", "TCS NQT (Ninja / Digital / Prime)",
                        "Part A: Foundation (Numerical, Verbal, Reasoning - 75 mins) | Part B: Advanced (Quant, Reasoning, Coding 2 problems - 90 mins)",
                        "Percentages, Time & Work, Number System, Arrays, Strings, Dynamic Programming (Digital/Prime), OOPS, DBMS",
                        "1. Rotate an array by K positions.\n2. Find equilibrium index in an array.\n3. SQL: Find duplicate emails.",
                        "Focus on edge cases in TCS coding compiler; practice standard input/output parsing in Java/Python."),
                company("INFOSYS", "Infosys SE / DSE / SP",
                        "Online Test: Reasoning, Mathematical Ability, Verbal, Pseudocode (5 questions), Puzzle Solving | Coding for DSE/SP: 3 DSA problems",
                        "Pseudocode tracing, Bitwise operators, Greedy algorithms, Graphs, Trees, DBMS Normalization",
                        "1. Trace recursive pseudocode output.\n2. Minimum coins for target sum.\n3. Longest Increasing Subsequence.",
                        "Master pseudocode dry-runs and bitwise operators for the Infosys SE round."),
                company("ACCENTURE", "Accenture ASE / AASE",
                        "Cognitive & Technical Assessment (90 mins: English, Analytical, Pseudocode, Networking, Cloud, MS Office) + Coding Round (2 problems - 45 mins) + Communication Assessment",
                        "Pseudocode, Common Applications & MS Office, Cloud & Networking Basics, Arrays, Strings, Math",
                        "1. Count carries when adding two numbers.\n2. Check if two strings are anagrams.\n3. Predict output of C/Pseudocode loop.",
                        "Clear the Cognitive + Technical cutoff first; Coding round is unlocked immediately after.")
        ));
    }

    private void seedAdminTasks() {
        if (adminTaskRepo.count() > 0) return;

        adminTaskRepo.saveAll(List.of(
                adminTask("Daily Quantitative & Logical Warmup",
                        "Complete 1 timed Aptitude session (Quant or Logical) with 70%+ accuracy.",
                        "APTITUDE", "DAILY", 20, 25, LocalDate.now()),
                adminTask("Daily Coding Challenge (Java / Python / SQL)",
                        "Submit at least 1 clean solution in the Coding Arena and review time complexity.",
                        "CODING", "DAILY", 30, 30, LocalDate.now()),
                adminTask("Weekly Placement Readiness Check",
                        "Finish 1 AI Mock Interview and update your Resume ATS score.",
                        "INTERVIEW", "WEEKLY", 45, 50, LocalDate.now().plusDays(7))
        ));
    }

    private void seedNotifications() {
        if (notificationRepo.count() > 0) return;

        PlacementNotification n1 = new PlacementNotification();
        n1.setTitle("TCS NQT Registration Window Open");
        n1.setCompany("TCS");
        n1.setMessage("Final-year students targeting TCS Ninja/Digital/Prime should complete Foundation Quant & 2 Coding problems daily.");
        n1.setPriority("IMPORTANT");
        n1.setActive(true);

        PlacementNotification n2 = new PlacementNotification();
        n2.setTitle("Infosys DSE & SP Pseudocode Bootcamp");
        n2.setCompany("INFOSYS");
        n2.setMessage("Review bitwise operators, greedy algorithms, and SQL window functions in the Company Prep tab.");
        n2.setPriority("INFO");
        n2.setActive(true);

        notificationRepo.saveAll(List.of(n1, n2));
    }

    private AptitudeQuestion apt(String cat, String topic, String diff, String q, String a, String b, String c, String d, String ans, String exp) {
        AptitudeQuestion aq = new AptitudeQuestion();
        aq.setCategory(cat);
        aq.setTopic(topic);
        aq.setDifficulty(diff);
        aq.setQuestionText(q);
        aq.setOptionA(a);
        aq.setOptionB(b);
        aq.setOptionC(c);
        aq.setOptionD(d);
        aq.setCorrectOption(ans);
        aq.setExplanation(exp);
        return aq;
    }

    private CodingProblem code(String title, String lang, String diff, String topic, String desc, String in, String out, String starter, String hint) {
        CodingProblem cp = new CodingProblem();
        cp.setTitle(title);
        cp.setLanguage(lang);
        cp.setDifficulty(diff);
        cp.setTopic(topic);
        cp.setDescription(desc);
        cp.setSampleInput(in);
        cp.setSampleOutput(out);
        cp.setStarterCode(starter);
        cp.setSolutionHint(hint);
        return cp;
    }

    private CompanyPrepModule company(String name, String track, String pattern, String topics, String samples, String tips) {
        CompanyPrepModule m = new CompanyPrepModule();
        m.setCompanyName(name);
        m.setTrackName(track);
        m.setExamPattern(pattern);
        m.setKeyTopics(topics);
        m.setSampleQuestions(samples);
        m.setTips(tips);
        return m;
    }

    private AdminTask adminTask(String title, String desc, String cat, String freq, int mins, int pts, LocalDate due) {
        AdminTask t = new AdminTask();
        t.setTitle(title);
        t.setDescription(desc);
        t.setCategory(cat);
        t.setFrequency(freq);
        t.setEstimatedMinutes(mins);
        t.setPoints(pts);
        t.setDueDate(due);
        t.setActive(true);
        return t;
    }
}
