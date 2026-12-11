package com.prepmate.config;

import com.prepmate.model.AdminTask;
import com.prepmate.model.CompanyPrepModule;
import com.prepmate.model.CompanyQuestion;
import com.prepmate.repository.AdminTaskRepository;
import com.prepmate.repository.CompanyPrepModuleRepository;
import com.prepmate.repository.CompanyQuestionRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.*;

@Component
@Order(2)
public class CompanyCatalogSeeder implements CommandLineRunner {

    public record CompanySeed(String name, String domain, String careersUrl, String description, String difficulty) {}

    private final CompanyPrepModuleRepository companyRepo;
    private final CompanyQuestionRepository questionRepo;
    private final AdminTaskRepository adminTaskRepo;

    @Value("${app.seed.full-catalog:true}")
    private boolean fullCatalog;

    public CompanyCatalogSeeder(
            CompanyPrepModuleRepository companyRepo,
            CompanyQuestionRepository questionRepo,
            AdminTaskRepository adminTaskRepo
    ) {
        this.companyRepo = companyRepo;
        this.questionRepo = questionRepo;
        this.adminTaskRepo = adminTaskRepo;
    }

    @Override
    public void run(String... args) {
        if (!fullCatalog) {
            enrichCoreThree();
            seedQuestionsForAllCompanies();
            return;
        }
        seedCategory("PRODUCT_BASED", productBasedTop100());
        seedCategory("SERVICE_BASED", serviceBasedTop100());
        seedCategory("STARTUPS", startupsTop100());
        seedQuestionsForAllCompanies();
        seedCompanyDailyWeeklyTasks();
    }

    private void enrichCoreThree() {
        List<CompanySeed> core = List.of(
                new CompanySeed("TCS", "tcs.com", "https://www.tcs.com/careers",
                        "Global IT services, consulting, and business solutions leader headquartered in Mumbai.", "MEDIUM"),
                new CompanySeed("INFOSYS", "infosys.com", "https://www.infosys.com/careers/",
                        "Global leader in next-generation digital services and consulting headquartered in Bengaluru.", "MEDIUM"),
                new CompanySeed("ACCENTURE", "accenture.com", "https://www.accenture.com/in-en/careers",
                        "Global professional services company providing strategy, consulting, technology, and operations.", "MEDIUM")
        );
        for (CompanySeed seed : core) {
            companyRepo.findAll().stream()
                    .filter(m -> m.getCompanyName().equalsIgnoreCase(seed.name()))
                    .forEach(m -> applyDefaults(m, "SERVICE_BASED", seed, true));
        }
    }

    private void seedCategory(String category, List<CompanySeed> seeds) {
        Map<String, CompanyPrepModule> existingByName = new HashMap<>();
        for (CompanyPrepModule m : companyRepo.findAll()) {
            existingByName.put(m.getCompanyName().trim().toUpperCase(), m);
        }

        List<CompanyPrepModule> toSave = new ArrayList<>();
        for (CompanySeed s : seeds) {
            String key = s.name().trim().toUpperCase();
            CompanyPrepModule m = existingByName.get(key);
            if (m == null) {
                m = new CompanyPrepModule();
                m.setCompanyName(s.name());
                applyDefaults(m, category, s, false);
                toSave.add(m);
            } else if (m.getOfficialWebsite() == null || m.getOfficialWebsite().isBlank()
                    || m.getInterviewRoundsDetailed() == null || m.getInterviewRoundsDetailed().isBlank()
                    || m.getPreparationRoadmap() == null || m.getPreparationRoadmap().isBlank()) {
                applyDefaults(m, category, s, false);
                toSave.add(m);
            }
        }
        if (!toSave.isEmpty()) {
            companyRepo.saveAll(toSave);
        }
    }

    private void applyDefaults(CompanyPrepModule m, String category, CompanySeed seed, boolean saveImmediately) {
        m.setCategory(category);
        m.setLogoUrl("https://www.google.com/s2/favicons?domain=" + seed.domain() + "&sz=128");
        m.setDescription(seed.description());
        m.setOfficialWebsite("https://www." + seed.domain());
        m.setCareersPageUrl(seed.careersUrl());
        m.setDifficultyLevel(seed.difficulty());

        if (m.getTrackName() == null || m.getTrackName().isBlank()) {
            m.setTrackName(switch (category) {
                case "PRODUCT_BASED" -> seed.name() + " Engineering & Campus Track";
                case "STARTUPS" -> seed.name() + " Startup Tech Hiring Track";
                default -> seed.name() + " Graduate & Campus Track";
            });
        }
        if (m.getFresherRoles() == null || m.getFresherRoles().isBlank()) {
            m.setFresherRoles("Verify active fresher/graduate openings directly on the official careers page (Admin can post open drives).");
        }
        if (m.getJobDescription() == null || m.getJobDescription().isBlank()) {
            m.setJobDescription("General engineering & analyst responsibilities; check the official careers portal for current role descriptions.");
        }
        if (m.getRequiredSkills() == null || m.getRequiredSkills().isBlank()) {
            m.setRequiredSkills(switch (category) {
                case "PRODUCT_BASED" -> "Data Structures & Algorithms, System Design Basics, Java/Python/C++, SQL, OS & Networking";
                case "STARTUPS" -> "Full-Stack or Backend Development, DSA, REST APIs, Databases, Git & Cloud Fundamentals";
                default -> "Quantitative Aptitude, Pseudocode, Core Java/Python, SQL, OOPS, DBMS, Communication";
            });
        }
        if (m.getEligibilityCriteria() == null || m.getEligibilityCriteria().isBlank()) {
            m.setEligibilityCriteria("Varies by drive — check official careers page or Admin updates for degree, CGPA, and backlog rules.");
        }
        if (m.getSelectionProcess() == null || m.getSelectionProcess().isBlank()) {
            m.setSelectionProcess(switch (category) {
                case "PRODUCT_BASED" -> "Online Coding Assessment -> Technical Interviews (DSA/CS Core) -> Hiring Manager / HR Round";
                case "STARTUPS" -> "Resume/GitHub Screening or OA -> Practical Coding/System Round -> Founder/Team Culture Round";
                default -> "Aptitude + Pseudocode/Technical Assessment -> Coding Round -> Technical & HR Interview";
            });
        }
        if (m.getInterviewRounds() == null || m.getInterviewRounds().isBlank()) {
            m.setInterviewRounds(switch (category) {
                case "PRODUCT_BASED" -> "3–5 Rounds (OA + 2–3 Tech + HR)";
                case "STARTUPS" -> "2–4 Rounds (Task/OA + Tech + Culture)";
                default -> "2–3 Rounds (Online Test + Tech/HR)";
            });
        }
        if (m.getInterviewRoundsDetailed() == null || m.getInterviewRoundsDetailed().isBlank()) {
            m.setInterviewRoundsDetailed(switch (category) {
                case "PRODUCT_BASED" -> "Round 1 (Online Assessment): 2–3 timed DSA/SQL problems + CS MCQs.\n"
                        + "Round 2 (Technical I): Live coding on arrays, trees, graphs, hashing, and complexity optimization.\n"
                        + "Round 3 (Technical II / Design): Low-level design, OOPS, OS/DBMS/CN internals, and project architecture.\n"
                        + "Round 4 (Hiring Manager / HR): Behavioral STAR scenarios, ownership, and team fit.";
                case "STARTUPS" -> "Round 1 (Screening / Practical Task): Problem-solving OA or take-home REST/UI build.\n"
                        + "Round 2 (Practical Engineering): Debugging, API/schema design, DSA, and code quality review.\n"
                        + "Round 3 (Founder / Culture Fit): Product mindset, ownership, speed of execution, and adaptability.";
                default -> "Round 1 (Online Test): Quantitative Aptitude, Logical Reasoning, Verbal Ability, and Pseudocode.\n"
                        + "Round 2 (Coding Assessment): 1–2 foundational Java/Python/SQL problems testing I/O and edge cases.\n"
                        + "Round 3 (Technical + HR Interview): Core OOPS, DBMS/SQL, academic project walkthrough, and communication.";
            });
        }
        if (m.getPreparationRoadmap() == null || m.getPreparationRoadmap().isBlank()) {
            m.setPreparationRoadmap(switch (category) {
                case "PRODUCT_BASED" -> "Week 1: Arrays, Strings, Hashing, Two Pointers & Sliding Window (15 problems).\n"
                        + "Week 2: Trees, Graphs, Recursion, Backtracking & DP patterns (15 problems).\n"
                        + "Week 3: OS, DBMS, SQL Window Functions, CN & OOPS/LLD revision.\n"
                        + "Week 4: Timed mock assessments, project deep-dive, and 2 AI Mock Interviews.";
                case "STARTUPS" -> "Week 1: Core DSA (Arrays, Maps, Strings) + clean REST API design.\n"
                        + "Week 2: SQL indexing, schema design, and debugging full-stack workflows.\n"
                        + "Week 3: Polish 2 deployed portfolio projects with clear tradeoffs and metrics.\n"
                        + "Week 4: Practical coding drills, Resume ATS optimization, and startup mock interviews.";
                default -> "Week 1: Quantitative Aptitude (Percentages, Time & Work, Speed, Probability) + Logical Reasoning.\n"
                        + "Week 2: Pseudocode dry-runs, Core Java/Python syntax, and basic Array/String coding.\n"
                        + "Week 3: SQL Joins/Subqueries, OOPS principles, and DBMS normalization.\n"
                        + "Week 4: Timed full-length tests, project explanation, and HR behavioral practice.";
            });
        }
        if (m.getExamPattern() == null || m.getExamPattern().isBlank()) {
            m.setExamPattern(m.getSelectionProcess());
        }
        if (m.getKeyTopics() == null || m.getKeyTopics().isBlank()) {
            m.setKeyTopics(m.getRequiredSkills());
        }
        if (m.getSampleQuestions() == null || m.getSampleQuestions().isBlank()) {
            m.setSampleQuestions("See the Technical, Coding, Aptitude & HR practice sections below.");
        }
        if (m.getTips() == null || m.getTips().isBlank()) {
            m.setTips(switch (category) {
                case "PRODUCT_BASED" -> "Focus on optimal time/space complexity, clean edge-case handling, and clear verbal explanation of tradeoffs.";
                case "STARTUPS" -> "Highlight shipped projects, clean code, debugging ability, and practical API/database skills.";
                default -> "Practice timed aptitude, pseudocode tracing, SQL joins, and concise project storytelling.";
            });
        }
        if (saveImmediately) {
            companyRepo.save(m);
        }
    }

    private void seedQuestionsForAllCompanies() {
        List<CompanyQuestion> existingAll = questionRepo.findAll();
        Map<Long, Set<String>> existingTextsByCompany = new HashMap<>();
        for (CompanyQuestion eq : existingAll) {
            if (eq.getCompanyId() == null || eq.getQuestionText() == null) continue;
            existingTextsByCompany
                    .computeIfAbsent(eq.getCompanyId(), k -> new HashSet<>())
                    .add(eq.getQuestionText().trim().toLowerCase());
        }

        List<CompanyPrepModule> allCompanies = companyRepo.findAll();
        List<CompanyQuestion> batch = new ArrayList<>();

        for (CompanyPrepModule comp : allCompanies) {
            Set<String> existingTexts = existingTextsByCompany.getOrDefault(comp.getId(), Set.of());
            for (CompanyQuestion candidate : buildStudyQuestionsForCompany(comp)) {
                String normalized = candidate.getQuestionText().trim().toLowerCase();
                if (!existingTexts.contains(normalized)) {
                    batch.add(candidate);
                }
            }
        }

        if (!batch.isEmpty()) {
            questionRepo.saveAll(batch);
        }
    }

    private void seedCompanyDailyWeeklyTasks() {
        Set<Long> companiesWithTasks = new HashSet<>();
        for (AdminTask t : adminTaskRepo.findAll()) {
            if (t.getCompanyId() != null) {
                companiesWithTasks.add(t.getCompanyId());
            }
        }
        List<AdminTask> batch = new ArrayList<>();
        for (CompanyPrepModule comp : companyRepo.findAll()) {
            if (companiesWithTasks.contains(comp.getId())) {
                continue;
            }
            AdminTask daily = new AdminTask();
            daily.setCompanyId(comp.getId());
            daily.setTitle("Daily " + comp.getCompanyName() + " Drill: Solve 2 Practice Questions");
            daily.setDescription("Practice 1 Technical/Coding and 1 Aptitude/HR question for " + comp.getCompanyName() + ".");
            daily.setCategory("COMPANY");
            daily.setFrequency("DAILY");
            daily.setEstimatedMinutes(30);
            daily.setPoints(20);
            daily.setDueDate(LocalDate.now());
            daily.setActive(true);
            batch.add(daily);

            AdminTask weekly = new AdminTask();
            weekly.setCompanyId(comp.getId());
            weekly.setTitle("Weekly " + comp.getCompanyName() + " Milestone: Roadmap & Mock Check");
            weekly.setDescription("Review " + comp.getCompanyName() + " selection rounds, update resume keywords, and complete 1 mock round.");
            weekly.setCategory("COMPANY");
            weekly.setFrequency("WEEKLY");
            weekly.setEstimatedMinutes(60);
            weekly.setPoints(45);
            weekly.setDueDate(LocalDate.now().plusDays(7));
            weekly.setActive(true);
            batch.add(weekly);
        }
        if (!batch.isEmpty()) {
            adminTaskRepo.saveAll(batch);
        }
    }

    private List<CompanyQuestion> buildStudyQuestionsForCompany(CompanyPrepModule comp) {
        String cat = comp.getCategory() != null ? comp.getCategory() : "SERVICE_BASED";
        Long cid = comp.getId();
        List<CompanyQuestion> list = new ArrayList<>();

        // 2 Technical Questions
        if ("PRODUCT_BASED".equalsIgnoreCase(cat)) {
            list.add(studyQ(cid, "TECHNICAL", "HARD",
                    "How does consistent hashing minimize key movement when cache servers scale horizontally?",
                    "Consistent hashing maps nodes and keys onto a circular hash ring so adding or removing a node only remaps roughly K/N keys.",
                    "Avoids full cache invalidation storms compared to modulo hashing."));
            list.add(studyQ(cid, "TECHNICAL", "MEDIUM",
                    "Explain the difference between a Process and a Thread, and list the four Coffman conditions for deadlock.",
                    "Processes have isolated memory spaces while threads share heap/code within a process. Deadlock requires mutual exclusion, hold-and-wait, no preemption, and circular wait.",
                    "Breaking any one condition prevents deadlocks."));
        } else if ("STARTUPS".equalsIgnoreCase(cat)) {
            list.add(studyQ(cid, "TECHNICAL", "MEDIUM",
                    "How do you design an idempotent REST API endpoint for payments or order creation?",
                    "Require a unique Idempotency-Key header, store the key and serialized outcome atomically, and return the cached response on duplicate retries.",
                    "Prevents double charges during client network timeouts."));
            list.add(studyQ(cid, "TECHNICAL", "MEDIUM",
                    "Why do relational databases use B-Tree indexes by default, and when can excessive indexing slow down writes?",
                    "B-Trees keep keys sorted for O(log n) equality and range queries, while every INSERT/UPDATE/DELETE must maintain each index structure.",
                    "Index frequently filtered/joined columns selectively."));
        } else {
            list.add(studyQ(cid, "TECHNICAL", "MEDIUM",
                    "Explain the difference between INNER JOIN and LEFT JOIN in SQL, and list the 4 pillars of OOP.",
                    "INNER JOIN returns matching rows from both tables; LEFT JOIN returns all left rows plus matched right rows (or NULL). OOP pillars: Encapsulation, Abstraction, Inheritance, Polymorphism.",
                    "Core DBMS and OOP fundamentals tested in technical rounds."));
            list.add(studyQ(cid, "TECHNICAL", "EASY",
                    "What is database normalization (1NF, 2NF, 3NF) and why is it important?",
                    "1NF ensures atomic values, 2NF removes partial dependencies on composite keys, and 3NF removes transitive dependencies to prevent update anomalies.",
                    "Balances data integrity with join performance."));
        }

        // 2 Coding Questions with Java, Python & SQL solutions
        list.add(codingStudyQ(cid, "MEDIUM",
                "Two Sum & Top Salary Query: (1) Return indices of two array numbers summing to target; (2) Query the second highest distinct salary from Employee(id, salary).",
                "Use a HashMap/dict in O(n) for Two Sum, and MAX(salary) < (SELECT MAX(salary)) in SQL.",
                "Single-pass HashMap lookup avoids O(n^2) nested loops.",
                "import java.util.*;\nclass Solution {\n    public int[] twoSum(int[] nums, int target) {\n        Map<Integer, Integer> map = new HashMap<>();\n        for (int i = 0; i < nums.length; i++) {\n            int need = target - nums[i];\n            if (map.containsKey(need)) return new int[]{map.get(need), i};\n            map.put(nums[i], i);\n        }\n        return new int[]{};\n    }\n}",
                "def two_sum(nums: list[int], target: int) -> list[int]:\n    seen = {}\n    for i, x in enumerate(nums):\n        if target - x in seen:\n            return [seen[target - x], i]\n        seen[x] = i\n    return []",
                "SELECT MAX(salary) AS SecondHighestSalary\nFROM Employee\nWHERE salary < (SELECT MAX(salary) FROM Employee);"
        ));

        list.add(codingStudyQ(cid, "EASY",
                "Anagram & Department Count: (1) Check if two strings are anagrams; (2) Count employees per department using SQL GROUP BY.",
                "Compare character frequency counts in O(n) time; aggregate rows with COUNT(*) and GROUP BY dept_id.",
                "Early length check handles mismatched strings in O(1).",
                "class Solution {\n    public boolean isAnagram(String s, String t) {\n        if (s.length() != t.length()) return false;\n        int[] freq = new int[26];\n        for (int i = 0; i < s.length(); i++) {\n            freq[s.charAt(i) - 'a']++;\n            freq[t.charAt(i) - 'a']--;\n        }\n        for (int c : freq) if (c != 0) return false;\n        return true;\n    }\n}",
                "from collections import Counter\ndef is_anagram(s: str, t: str) -> bool:\n    return len(s) == len(t) and Counter(s) == Counter(t)",
                "SELECT d.name AS department, COUNT(e.id) AS emp_count\nFROM Department d\nLEFT JOIN Employee e ON e.dept_id = d.id\nGROUP BY d.id, d.name;"
        ));

        // 2 Aptitude Questions
        list.add(studyQ(cid, "APTITUDE", "EASY",
                "A train 180m long passes a platform 220m long in 20 seconds. What is its speed in km/hr?",
                "72 km/hr",
                "Total distance = 180 + 220 = 400m. Speed = 400/20 = 20 m/s = 20 * (18/5) = 72 km/hr."));
        list.add(studyQ(cid, "APTITUDE", "MEDIUM",
                "If A completes a task in 12 days and B in 18 days, how many days do they take working together?",
                "7.2 days",
                "Combined daily work = 1/12 + 1/18 = 5/36. Total days = 36/5 = 7.2 days."));

        // 2 HR Questions
        list.add(studyQ(cid, "HR", "EASY",
                "Tell me about a challenging technical bug you fixed in one of your projects.",
                "Use STAR (Situation, Task, Action, Result): describe the symptom, how you isolated the root cause using logs/tests, the fix, and the measurable improvement.",
                "Demonstrates ownership, debugging discipline, and clear communication."));
        list.add(studyQ(cid, "HR", "EASY",
                "Why are you interested in " + comp.getCompanyName() + " and what motivates your engineering growth?",
                "Connect " + comp.getCompanyName() + "'s domain and engineering culture with your core skills, shipped projects, and desire to deliver reliable software.",
                "Tailor your answer using facts from the company overview above."));

        return list;
    }

    private CompanyQuestion studyQ(Long companyId, String type, String diff, String text, String ans, String exp) {
        CompanyQuestion cq = new CompanyQuestion();
        cq.setCompanyId(companyId);
        cq.setQuestionType(type);
        cq.setDifficulty(diff);
        cq.setQuestionText(text);
        cq.setAnswerText(ans);
        cq.setExplanation(exp);
        cq.setInterviewDate(null); // Never generate fake previous interview dates
        cq.setSourceType("STUDY_PRACTICE");
        cq.setSourceLabel("PrepMate Study Practice Bank (General pattern — not a dated past interview)");
        return cq;
    }

    private CompanyQuestion codingStudyQ(
            Long companyId,
            String diff,
            String text,
            String ans,
            String exp,
            String javaSol,
            String pySol,
            String sqlSol
    ) {
        CompanyQuestion cq = studyQ(companyId, "CODING", diff, text, ans, exp);
        cq.setJavaSolution(javaSol);
        cq.setPythonSolution(pySol);
        cq.setSqlSolution(sqlSol);
        return cq;
    }

    public static List<CompanySeed> productBasedTop100() {
        return List.of(
                p("Google", "google.com", "https://careers.google.com/", "Global search, cloud, and AI technology company.", "HARD"),
                p("Microsoft", "microsoft.com", "https://careers.microsoft.com/", "Global software, cloud (Azure), and enterprise technology leader.", "HARD"),
                p("Amazon", "amazon.com", "https://www.amazon.jobs/", "E-commerce, cloud computing (AWS), and AI technology leader.", "HARD"),
                p("Apple", "apple.com", "https://jobs.apple.com/", "Consumer hardware, operating systems, and services company.", "HARD"),
                p("Meta", "meta.com", "https://www.metacareers.com/", "Social technology and virtual/augmented reality platforms.", "HARD"),
                p("Netflix", "netflix.com", "https://jobs.netflix.com/", "Global streaming entertainment and media technology company.", "HARD"),
                p("Adobe", "adobe.com", "https://www.adobe.com/careers.html", "Creative, document, and digital experience software leader.", "HARD"),
                p("Oracle", "oracle.com", "https://www.oracle.com/careers/", "Enterprise database, cloud infrastructure, and business software.", "MEDIUM"),
                p("Salesforce", "salesforce.com", "https://careers.salesforce.com/", "Cloud CRM and enterprise software platform.", "HARD"),
                p("SAP", "sap.com", "https://jobs.sap.com/", "Enterprise resource planning and business AI software.", "MEDIUM"),
                p("Intuit", "intuit.com", "https://www.intuit.com/careers/", "Financial technology platform behind TurboTax and QuickBooks.", "HARD"),
                p("Atlassian", "atlassian.com", "https://www.atlassian.com/company/careers", "Collaboration software maker behind Jira, Confluence, and Bitbucket.", "HARD"),
                p("Cisco", "cisco.com", "https://jobs.cisco.com/", "Networking, cybersecurity, and collaboration infrastructure.", "MEDIUM"),
                p("NVIDIA", "nvidia.com", "https://www.nvidia.com/en-us/about-nvidia/careers/", "GPU computing, AI hardware, and CUDA software platform.", "HARD"),
                p("Intel", "intel.com", "https://jobs.intel.com/", "Semiconductor design, processors, and foundry technology.", "MEDIUM"),
                p("Qualcomm", "qualcomm.com", "https://www.qualcomm.com/company/careers", "Wireless communications, 5G, and mobile SoC semiconductor leader.", "HARD"),
                p("AMD", "amd.com", "https://careers.amd.com/", "High-performance CPUs, GPUs, and adaptive computing.", "HARD"),
                p("Broadcom", "broadcom.com", "https://www.broadcom.com/company/careers", "Semiconductor and enterprise infrastructure software.", "HARD"),
                p("Texas Instruments", "ti.com", "https://careers.ti.com/", "Analog and embedded processing semiconductor company.", "MEDIUM"),
                p("IBM", "ibm.com", "https://www.ibm.com/careers", "Hybrid cloud, enterprise AI, and consulting technology.", "MEDIUM"),
                p("ServiceNow", "servicenow.com", "https://careers.servicenow.com/", "Enterprise digital workflow and IT service platform.", "HARD"),
                p("Workday", "workday.com", "https://www.workday.com/en-us/company/careers.html", "Enterprise cloud HR and financial management software.", "MEDIUM"),
                p("Snowflake", "snowflake.com", "https://careers.snowflake.com/", "Cloud data platform for analytics and AI workloads.", "HARD"),
                p("Databricks", "databricks.com", "https://www.databricks.com/company/careers", "Unified data intelligence and lakehouse platform.", "HARD"),
                p("Palantir", "palantir.com", "https://www.palantir.com/careers/", "Enterprise data integration and decision platforms.", "HARD"),
                p("Uber", "uber.com", "https://www.uber.com/us/en/careers/", "Global mobility, delivery, and logistics technology platform.", "HARD"),
                p("Airbnb", "airbnb.com", "https://careers.airbnb.com/", "Global travel and online marketplace platform.", "HARD"),
                p("DoorDash", "doordash.com", "https://careers.doordash.com/", "Local commerce and last-mile logistics technology.", "HARD"),
                p("Lyft", "lyft.com", "https://www.lyft.com/careers", "Ridesharing and urban mobility technology platform.", "HARD"),
                p("Stripe", "stripe.com", "https://stripe.com/jobs", "Global online payment processing and financial infrastructure.", "HARD"),
                p("PayPal", "paypal.com", "https://careers.pypl.com/", "Global digital payments and commerce platform.", "MEDIUM"),
                p("Block", "block.xyz", "https://block.xyz/careers", "Financial services and digital payments (Square, Cash App).", "HARD"),
                p("Visa", "visa.com", "https://www.visa.co.in/en_in/jobs/", "Global digital payments network and fintech engineering.", "MEDIUM"),
                p("Mastercard", "mastercard.com", "https://careers.mastercard.com/", "Global payment technology and cybersecurity platform.", "MEDIUM"),
                p("American Express", "americanexpress.com", "https://www.americanexpress.com/en-us/careers/", "Global financial services and card network technology.", "MEDIUM"),
                p("Goldman Sachs", "goldmansachs.com", "https://www.goldmansachs.com/careers", "Global investment banking and quantitative engineering.", "HARD"),
                p("JPMorgan Chase", "jpmorganchase.com", "https://careers.jpmorgan.com/", "Global financial services and banking technology.", "MEDIUM"),
                p("Morgan Stanley", "morganstanley.com", "https://www.morganstanley.com/people-opportunities", "Global financial services and institutional technology.", "HARD"),
                p("D. E. Shaw", "deshaw.com", "https://www.deshaw.com/careers", "Global investment and quantitative technology firm.", "HARD"),
                p("Tower Research Capital", "tower-research.com", "https://www.tower-research.com/careers", "Quantitative trading and low-latency systems engineering.", "HARD"),
                p("Jane Street", "janestreet.com", "https://www.janestreet.com/join-jane-street/", "Quantitative trading firm using OCaml and systems engineering.", "HARD"),
                p("Bloomberg", "bloomberg.com", "https://www.bloomberg.com/company/careers/", "Financial data, analytics terminal, and media technology.", "HARD"),
                p("LinkedIn", "linkedin.com", "https://careers.linkedin.com/", "Professional networking and talent platform.", "HARD"),
                p("X", "x.com", "https://careers.x.com/", "Real-time social communication and media platform.", "HARD"),
                p("Snap", "snap.com", "https://careers.snap.com/", "Camera, AR, and visual messaging technology company.", "HARD"),
                p("Pinterest", "pinterest.com", "https://www.pinterestcareers.com/", "Visual discovery and recommendation platform.", "HARD"),
                p("Reddit", "redditinc.com", "https://www.redditinc.com/careers", "Community forums and discussion platform.", "HARD"),
                p("Spotify", "spotify.com", "https://www.lifeatspotify.com/", "Audio streaming and personalization technology.", "HARD"),
                p("Shopify", "shopify.com", "https://www.shopify.com/careers", "Global e-commerce platform and merchant tools.", "HARD"),
                p("Twilio", "twilio.com", "https://www.twilio.com/en-us/company/jobs", "Cloud communications and customer engagement APIs.", "MEDIUM"),
                p("Cloudflare", "cloudflare.com", "https://www.cloudflare.com/careers/", "Edge network, CDN, and web security company.", "HARD"),
                p("Datadog", "datadoghq.com", "https://careers.datadoghq.com/", "Cloud monitoring, observability, and security platform.", "HARD"),
                p("MongoDB", "mongodb.com", "https://www.mongodb.com/careers", "Document database and developer data platform.", "HARD"),
                p("Elastic", "elastic.co", "https://www.elastic.co/about/careers/", "Search, observability, and security platform (Elasticsearch).", "HARD"),
                p("Confluent", "confluent.io", "https://careers.confluent.io/", "Data streaming platform built on Apache Kafka.", "HARD"),
                p("HashiCorp", "hashicorp.com", "https://www.hashicorp.com/careers", "Cloud infrastructure automation (Terraform, Vault).", "HARD"),
                p("Okta", "okta.com", "https://www.okta.com/company/careers/", "Enterprise identity and access management cloud.", "MEDIUM"),
                p("CrowdStrike", "crowdstrike.com", "https://www.crowdstrike.com/careers/", "Cloud-native endpoint and threat intelligence security.", "HARD"),
                p("Palo Alto Networks", "paloaltonetworks.com", "https://jobs.paloaltonetworks.com/", "Global cybersecurity platform and firewall technology.", "HARD"),
                p("Fortinet", "fortinet.com", "https://www.fortinet.com/corporate/careers", "Network security and cybersecurity solutions.", "MEDIUM"),
                p("Zscaler", "zscaler.com", "https://www.zscaler.com/careers", "Zero-trust cloud security platform.", "HARD"),
                p("Splunk", "splunk.com", "https://www.splunk.com/en_us/careers.html", "Data observability and security analytics platform.", "MEDIUM"),
                p("VMware", "vmware.com", "https://www.broadcom.com/company/careers", "Virtualization and multi-cloud infrastructure.", "MEDIUM"),
                p("Dell Technologies", "dell.com", "https://jobs.dell.com/", "Enterprise infrastructure, storage, and client computing.", "MEDIUM"),
                p("Hewlett Packard Enterprise", "hpe.com", "https://careers.hpe.com/", "Edge-to-cloud enterprise servers, networking, and AI systems.", "MEDIUM"),
                p("HP Inc.", "hp.com", "https://jobs.hp.com/", "Personal computing systems and printing technology.", "MEDIUM"),
                p("Samsung R&D", "samsung.com", "https://www.samsung.com/in/about-us/careers/", "Consumer electronics, mobile, and semiconductor R&D.", "MEDIUM"),
                p("Sony", "sony.com", "https://www.sony.com/en/SonyInfo/Careers/", "Entertainment, imaging sensors, and consumer electronics.", "MEDIUM"),
                p("LG Electronics", "lg.com", "https://www.lg.com/in/about-lg/careers", "Consumer electronics, appliances, and automotive software.", "MEDIUM"),
                p("Bosch", "bosch.com", "https://www.bosch.in/careers/", "Mobility, industrial technology, and embedded software.", "MEDIUM"),
                p("Siemens", "siemens.com", "https://jobs.siemens.com/", "Industrial automation, digital twin, and energy software.", "MEDIUM"),
                p("Honeywell", "honeywell.com", "https://careers.honeywell.com/", "Aerospace, building automation, and industrial software.", "MEDIUM"),
                p("GE Vernova", "gevernova.com", "https://www.gevernova.com/careers", "Energy grid software and industrial systems.", "MEDIUM"),
                p("Autodesk", "autodesk.com", "https://www.autodesk.com/careers", "3D design, engineering, and CAD cloud software.", "MEDIUM"),
                p("Synopsys", "synopsys.com", "https://careers.synopsys.com/", "Electronic design automation (EDA) and silicon IP.", "HARD"),
                p("Cadence Design Systems", "cadence.com", "https://www.cadence.com/en_US/home/company/careers.html", "Computational software for chip and system design.", "HARD"),
                p("Arm", "arm.com", "https://careers.arm.com/", "Processor IP architecture powering mobile and cloud chips.", "HARD"),
                p("Micron Technology", "micron.com", "https://careers.micron.com/", "Memory and storage semiconductor engineering.", "MEDIUM"),
                p("Western Digital", "westerndigital.com", "https://jobs.westerndigital.com/", "Data storage devices and flash memory firmware.", "MEDIUM"),
                p("Seagate", "seagate.com", "https://www.seagate.com/in/en/jobs/", "Mass-capacity data storage solutions.", "MEDIUM"),
                p("Juniper Networks", "juniper.net", "https://www.juniper.net/us/en/company/careers.html", "AI-native networking and routing software.", "MEDIUM"),
                p("Arista Networks", "arista.com", "https://www.arista.com/en/careers", "Cloud networking switches and EOS software.", "HARD"),
                p("NetApp", "netapp.com", "https://www.netapp.com/company/careers/", "Intelligent data infrastructure and cloud storage.", "MEDIUM"),
                p("Nutanix", "nutanix.com", "https://www.nutanix.com/company/careers", "Hyperconverged hybrid multicloud software.", "HARD"),
                p("Rubrik", "rubrik.com", "https://www.rubrik.com/company/careers", "Zero-trust data security and cloud backup.", "HARD"),
                p("Cohesity", "cohesity.com", "https://www.cohesity.com/company/careers/", "AI-powered data security and management.", "HARD"),
                p("Zoom", "zoom.us", "https://careers.zoom.us/", "Video communications and workplace collaboration.", "MEDIUM"),
                p("Slack", "slack.com", "https://slack.com/careers", "Enterprise messaging and workflow platform.", "HARD"),
                p("Dropbox", "dropbox.com", "https://jobs.dropbox.com/", "Cloud file storage and content collaboration.", "HARD"),
                p("Box", "box.com", "https://www.box.com/careers", "Enterprise cloud content management.", "MEDIUM"),
                p("DocuSign", "docusign.com", "https://careers.docusign.com/", "Agreement cloud and electronic signature platform.", "MEDIUM"),
                p("HubSpot", "hubspot.com", "https://www.hubspot.com/careers", "Inbound marketing, sales, and CRM software.", "HARD"),
                p("Zendesk", "zendesk.com", "https://jobs.zendesk.com/", "Customer service and engagement SaaS platform.", "MEDIUM"),
                p("Freshworks", "freshworks.com", "https://www.freshworks.com/company/careers/", "SaaS customer and IT employee experience software.", "MEDIUM"),
                p("Zoho", "zoho.com", "https://www.zoho.com/careers/", "Enterprise SaaS productivity and CRM suite built in India.", "MEDIUM"),
                p("Tally Solutions", "tallysolutions.com", "https://tallysolutions.com/careers/", "Business accounting and ERP software leader.", "MEDIUM"),
                p("InMobi", "inmobi.com", "https://www.inmobi.com/company/careers", "Mobile advertising and consumer engagement technology.", "HARD"),
                p("MakeMyTrip", "makemytrip.com", "https://www.makemytrip.com/careers/", "Online travel booking and hospitality technology.", "MEDIUM"),
                p("Flipkart", "flipkart.com", "https://www.flipkartcareers.com/", "India's leading e-commerce marketplace and supply-chain tech.", "HARD"),
                p("Walmart Global Tech", "tech.walmart.com", "https://careers.walmart.com/technology", "Global retail technology, supply chain, and e-commerce.", "MEDIUM")
        );
    }

    public static List<CompanySeed> serviceBasedTop100() {
        return List.of(
                p("TCS", "tcs.com", "https://www.tcs.com/careers", "Global IT services, consulting, and business solutions leader.", "MEDIUM"),
                p("Infosys", "infosys.com", "https://www.infosys.com/careers/", "Global leader in digital services and consulting.", "MEDIUM"),
                p("Accenture", "accenture.com", "https://www.accenture.com/in-en/careers", "Global professional services, cloud, and technology consulting.", "MEDIUM"),
                p("Wipro", "wipro.com", "https://careers.wipro.com/", "Global IT, consulting, and business process services.", "MEDIUM"),
                p("HCLTech", "hcltech.com", "https://www.hcltech.com/careers", "Global technology and engineering services provider.", "MEDIUM"),
                p("Cognizant", "cognizant.com", "https://careers.cognizant.com/", "IT consulting, digital engineering, and modernization services.", "MEDIUM"),
                p("Tech Mahindra", "techmahindra.com", "https://careers.techmahindra.com/", "IT consulting, telecom engineering, and digital transformation.", "EASY"),
                p("Capgemini", "capgemini.com", "https://www.capgemini.com/careers/", "Global consulting, technology services, and digital transformation.", "EASY"),
                p("LTIMindtree", "ltimindtree.com", "https://www.ltimindtree.com/careers/", "Global technology consulting and digital solutions (L&T Group).", "MEDIUM"),
                p("Mphasis", "mphasis.com", "https://careers.mphasis.com/", "Cloud and cognitive IT services focused on BFSI.", "EASY"),
                p("Persistent Systems", "persistent.com", "https://www.persistent.com/careers/", "Digital engineering and enterprise modernization partner.", "MEDIUM"),
                p("Coforge", "coforge.com", "https://www.coforge.com/careers", "Global digital services and solutions provider.", "MEDIUM"),
                p("KPIT Technologies", "kpit.com", "https://www.kpit.com/careers/", "Automotive embedded software and mobility engineering.", "MEDIUM"),
                p("Tata Elxsi", "tataelxsi.com", "https://www.tataelxsi.com/careers", "Design and technology services across automotive, broadcast, and healthcare.", "MEDIUM"),
                p("LTTS", "ltts.com", "https://www.ltts.com/careers", "L&T Technology Services — pure-play ER&D engineering services.", "MEDIUM"),
                p("Cyient", "cyient.com", "https://www.cyient.com/careers", "Global engineering, manufacturing, and digital solutions.", "EASY"),
                p("Zensar Technologies", "zensar.com", "https://www.zensar.com/careers", "Digital solutions and technology services company.", "EASY"),
                p("Birlasoft", "birlasoft.com", "https://www.birlasoft.com/careers", "Enterprise digital and IT services (CK Birla Group).", "EASY"),
                p("Sonata Software", "sonata-software.com", "https://www.sonata-software.com/careers", "Modernization engineering and IT services.", "EASY"),
                p("Happiest Minds", "happiestminds.com", "https://www.happiestminds.com/careers/", "Digital transformation IT services company.", "MEDIUM"),
                p("Hexaware Technologies", "hexaware.com", "https://jobs.hexaware.com/", "Global IT consulting and digital operations.", "EASY"),
                p("Virtusa", "virtusa.com", "https://www.virtusa.com/careers", "Digital engineering and IT outsourcing services.", "MEDIUM"),
                p("UST", "ust.com", "https://www.ust.com/en/careers", "Digital transformation solutions and IT services.", "MEDIUM"),
                p("DXC Technology", "dxc.com", "https://careers.dxc.com/", "Global IT services and enterprise infrastructure.", "EASY"),
                p("CGI", "cgi.com", "https://www.cgi.com/en/careers", "Global IT and business consulting services.", "MEDIUM"),
                p("Atos", "atos.net", "https://atos.net/en/careers", "Global IT services, cloud, and workplace solutions.", "EASY"),
                p("Eviden", "eviden.com", "https://eviden.com/careers/", "Digital, cloud, data, and security services.", "MEDIUM"),
                p("Sopra Steria", "soprasteria.com", "https://www.soprasteria.com/careers", "European consulting, digital services, and software.", "MEDIUM"),
                p("NTT DATA", "nttdata.com", "https://www.nttdata.com/global/en/careers", "Global IT services and business consulting.", "MEDIUM"),
                p("Fujitsu", "fujitsu.com", "https://www.fujitsu.com/global/about/careers/", "Global ICT services, systems, and consulting.", "MEDIUM"),
                p("NEC", "nec.com", "https://www.nec.com/en/global/careers/", "IT solutions, biometrics, and network services.", "MEDIUM"),
                p("Hitachi Digital Services", "hitachids.com", "https://hitachids.com/careers/", "Cloud, data, and digital engineering consulting.", "MEDIUM"),
                p("Globant", "globant.com", "https://career.globant.com/", "Digitally native software engineering and AI services.", "MEDIUM"),
                p("EPAM Systems", "epam.com", "https://www.epam.com/careers", "Digital platform engineering and software development services.", "HARD"),
                p("Luxoft", "luxoft.com", "https://career.luxoft.com/", "Digital strategy and automotive/fintech software engineering.", "MEDIUM"),
                p("Endava", "endava.com", "https://careers.endava.com/", "Technology consulting and agile software delivery.", "MEDIUM"),
                p("Nagarro", "nagarro.com", "https://www.nagarro.com/en/careers", "Global digital product engineering services.", "MEDIUM"),
                p("Thoughtworks", "thoughtworks.com", "https://www.thoughtworks.com/careers", "Global technology consultancy known for agile & clean code.", "HARD"),
                p("Publicis Sapient", "publicissapient.com", "https://careers.publicissapient.com/", "Digital business transformation consulting.", "MEDIUM"),
                p("Deloitte", "deloitte.com", "https://www2.deloitte.com/global/en/careers/students.html", "Audit, consulting, risk, and technology advisory.", "MEDIUM"),
                p("PwC", "pwc.com", "https://www.pwc.com/gx/en/careers.html", "Global professional services and technology consulting.", "MEDIUM"),
                p("EY", "ey.com", "https://www.ey.com/en_in/careers", "Assurance, tax, strategy, and technology consulting.", "MEDIUM"),
                p("KPMG", "kpmg.com", "https://kpmg.com/xx/en/home/careers.html", "Global advisory, audit, and tech consulting.", "MEDIUM"),
                p("Genpact", "genpact.com", "https://www.genpact.com/careers", "Global professional services and AI-first operations.", "EASY"),
                p("EXL", "exlservice.com", "https://www.exlservice.com/careers", "Data analytics and digital operations solutions.", "MEDIUM"),
                p("WNS", "wns.com", "https://www.wns.com/careers", "Business process management and analytics services.", "EASY"),
                p("Firstsource", "firstsource.com", "https://www.firstsource.com/careers", "Business process and customer operations services.", "EASY"),
                p("Sutherland", "sutherlandglobal.com", "https://www.sutherlandglobal.com/careers", "Digital transformation and customer experience services.", "EASY"),
                p("Concentrix", "concentrix.com", "https://jobs.concentrix.com/", "Global technology and CX services.", "EASY"),
                p("eClerx", "eclerx.com", "https://eclerx.com/careers/", "Process management, analytics, and automation services.", "MEDIUM"),
                p("Sasken Technologies", "sasken.com", "https://www.sasken.com/careers", "Product engineering and digital transformation services.", "MEDIUM"),
                p("R Systems", "rsystems.com", "https://www.rsystems.com/careers/", "Digital product engineering and data services.", "EASY"),
                p("Kellton", "kellton.com", "https://www.kellton.com/careers", "Digital transformation and enterprise IT services.", "EASY"),
                p("Datamatics", "datamatics.com", "https://www.datamatics.com/careers", "Digital technologies, operations, and automation services.", "EASY"),
                p("Newgen Software", "newgen.com", "https://newgensoft.com/company/careers/", "Low-code digital automation and enterprise solutions.", "MEDIUM"),
                p("Intellect Design Arena", "intellectdesign.com", "https://www.intellectdesign.com/careers/", "Financial technology solutions and banking services.", "MEDIUM"),
                p("Nucleus Software", "nucleussoftware.com", "https://www.nucleussoftware.com/careers", "Lending and transaction banking software services.", "MEDIUM"),
                p("Ramco Systems", "ramco.com", "https://www.ramco.com/careers", "Enterprise ERP, payroll, and aviation software services.", "EASY"),
                p("Subex", "subex.com", "https://www.subex.com/careers/", "Telecom AI and digital trust analytics.", "MEDIUM"),
                p("Route Mobile", "routemobile.com", "https://routemobile.com/careers/", "Cloud communications platform and enterprise messaging.", "EASY"),
                p("Tanla Platforms", "tanla.com", "https://www.tanla.com/careers", "CPaaS cloud communications solutions.", "MEDIUM"),
                p("RateGain", "rategain.com", "https://rategain.com/careers/", "Travel and hospitality SaaS and data services.", "MEDIUM"),
                p("Saksoft", "saksoft.com", "https://www.saksoft.com/careers/", "Digital transformation and testing services.", "EASY"),
                p("Onward Technologies", "onwardgroup.com", "https://www.onwardgroup.com/careers", "Digital and ER&D engineering services.", "EASY"),
                p("Xoriant", "xoriant.com", "https://www.xoriant.com/careers", "Product engineering, cloud, and data services.", "MEDIUM"),
                p("Brillio", "brillio.com", "https://www.brillio.com/careers/", "Digital transformation and cloud consulting.", "MEDIUM"),
                p("Tiger Analytics", "tigeranalytics.com", "https://www.tigeranalytics.com/careers/", "AI and advanced data analytics consulting.", "HARD"),
                p("Fractal Analytics", "fractal.ai", "https://fractal.ai/careers/", "Enterprise AI and decision analytics provider.", "HARD"),
                p("Mu Sigma", "mu-sigma.com", "https://www.mu-sigma.com/careers", "Data analytics and decision sciences firm.", "MEDIUM"),
                p("LatentView Analytics", "latentview.com", "https://www.latentview.com/careers/", "Digital analytics consulting and engineering.", "MEDIUM"),
                p("Quantiphi", "quantiphi.com", "https://quantiphi.com/careers/", "AI-first digital engineering company.", "HARD"),
                p("Tredence", "tredence.com", "https://www.tredence.com/careers", "Data science and AI engineering solutions.", "MEDIUM"),
                p("CitiusTech", "citiustech.com", "https://www.citiustech.com/careers", "Healthcare technology services and consulting.", "MEDIUM"),
                p("Sagility", "sagilityhealth.com", "https://sagilityhealth.com/careers/", "Healthcare operations and technology services.", "EASY"),
                p("Indegene", "indegene.com", "https://www.indegene.com/careers", "Life sciences commercialization and tech solutions.", "MEDIUM"),
                p("Apexon", "apexon.com", "https://www.apexon.com/careers/", "Digital-first technology services and QA engineering.", "MEDIUM"),
                p("Grid Dynamics", "griddynamics.com", "https://www.griddynamics.com/careers", "Enterprise digital transformation and cloud engineering.", "HARD"),
                p("SoftServe", "softserveinc.com", "https://career.softserveinc.com/", "Digital consulting and software engineering.", "MEDIUM"),
                p("Ciklum", "ciklum.com", "https://www.ciklum.com/careers", "Global experience engineering and digital services.", "MEDIUM"),
                p("N-iX", "n-ix.com", "https://careers.n-ix.com/", "Global software engineering and cloud services.", "MEDIUM"),
                p("Slalom", "slalom.com", "https://www.slalom.com/careers", "Business and technology consulting firm.", "MEDIUM"),
                p("Perficient", "perficient.com", "https://www.perficient.com/careers", "Global digital consultancy.", "MEDIUM"),
                p("Avanade", "avanade.com", "https://www.avanade.com/en/career", "Microsoft ecosystem IT consulting (Accenture & Microsoft JV).", "MEDIUM"),
                p("West Monroe", "westmonroe.com", "https://www.westmonroe.com/careers", "Business and technology consulting.", "MEDIUM"),
                p("ICF", "icf.com", "https://www.icf.com/careers", "Global consulting and digital technology services.", "MEDIUM"),
                p("Maximus", "maximus.com", "https://maximus.com/careers", "Government technology and operations services.", "EASY"),
                p("Unisys", "unisys.com", "https://jobs.unisys.com/", "Global IT solutions, cloud, and security.", "EASY"),
                p("Kyndryl", "kyndryl.com", "https://www.kyndryl.com/in/en/careers", "Enterprise IT infrastructure services (spun off from IBM).", "MEDIUM"),
                p("Tietoevry", "tietoevry.com", "https://www.tietoevry.com/en/careers/", "Nordic digital engineering and IT services.", "MEDIUM"),
                p("Indra", "indracompany.com", "https://www.indracompany.com/en/indra/careers", "Global IT consulting and defense/transport systems.", "MEDIUM"),
                p("ALTEN", "alten.com", "https://www.alten.com/careers/", "Engineering and IT services consulting.", "EASY"),
                p("Capgemini Engineering", "capgemini.com", "https://www.capgemini.com/careers/", "Engineering and R&D services.", "MEDIUM"),
                p("Reply", "reply.com", "https://www.reply.com/en/careers", "Consulting, systems integration, and digital services.", "MEDIUM"),
                p("BearingPoint", "bearingpoint.com", "https://www.bearingpoint.com/en/careers/", "Management and technology consultancy.", "MEDIUM"),
                p("Wavestone", "wavestone.com", "https://www.wavestone.com/en/careers/", "Management and digital transformation consulting.", "MEDIUM"),
                p("Sia Partners", "sia-partners.com", "https://www.sia-partners.com/en/careers", "Management and AI consulting.", "MEDIUM"),
                p("VVDN Technologies", "vvdntech.com", "https://www.vvdntech.com/careers", "Product engineering, embedded hardware, and cloud services.", "MEDIUM"),
                p("eInfochips", "einfochips.com", "https://www.einfochips.com/careers/", "Product engineering and semiconductor design services (Arrow).", "MEDIUM"),
                p("Quest Global", "quest-global.com", "https://www.quest-global.com/careers/", "Global engineering services across aerospace, auto, and hi-tech.", "MEDIUM"),
                p("Majesco", "majesco.com", "https://www.majesco.com/careers/", "Cloud insurance software and implementation services.", "EASY")
        );
    }

    public static List<CompanySeed> startupsTop100() {
        return List.of(
                p("Razorpay", "razorpay.com", "https://razorpay.com/jobs/", "India's leading online payments and business banking fintech.", "HARD"),
                p("Zerodha", "zerodha.com", "https://zerodha.com/careers/", "Bootstrapped discount brokerage and fintech engineering leader.", "HARD"),
                p("Groww", "groww.in", "https://groww.in/careers", "Retail investing and wealth management platform.", "MEDIUM"),
                p("CRED", "cred.club", "https://careers.cred.club/", "Members-only credit card and fintech rewards platform.", "HARD"),
                p("PhonePe", "phonepe.com", "https://www.phonepe.com/careers/", "UPI digital payments and financial services platform.", "HARD"),
                p("Paytm", "paytm.com", "https://paytm.com/careers/", "Digital payments, merchant commerce, and fintech.", "MEDIUM"),
                p("Swiggy", "swiggy.com", "https://careers.swiggy.com/", "On-demand food delivery and quick commerce (Instamart).", "HARD"),
                p("Zomato", "zomato.com", "https://www.zomato.com/careers", "Food delivery, restaurant discovery, and quick commerce.", "HARD"),
                p("Zepto", "zeptonow.com", "https://www.zeptonow.com/careers", "10-minute quick commerce delivery startup.", "HARD"),
                p("Blinkit", "blinkit.com", "https://blinkit.com/careers", "Instant grocery and essentials delivery platform.", "MEDIUM"),
                p("BigBasket", "bigbasket.com", "https://www.bigbasket.com/careers/", "Online grocery and daily essentials platform.", "MEDIUM"),
                p("Nykaa", "nykaa.com", "https://www.nykaa.com/careers", "Beauty, wellness, and fashion e-commerce platform.", "MEDIUM"),
                p("Meesho", "meesho.com", "https://www.meesho.io/jobs", "Value e-commerce and social commerce marketplace.", "HARD"),
                p("Udaan", "udaan.com", "https://udaan.com/careers", "B2B e-commerce trade platform in India.", "MEDIUM"),
                p("Delhivery", "delhivery.com", "https://www.delhivery.com/careers", "Tech-enabled logistics and supply-chain platform.", "MEDIUM"),
                p("Shiprocket", "shiprocket.in", "https://www.shiprocket.in/careers/", "E-commerce shipping and logistics aggregator.", "MEDIUM"),
                p("Shadowfax", "shadowfax.in", "https://www.shadowfax.in/careers", "Crowdsourced last-mile delivery technology.", "MEDIUM"),
                p("Porter", "porter.in", "https://porter.in/careers", "On-demand intra-city logistics marketplace.", "MEDIUM"),
                p("Ola Electric", "olaelectric.com", "https://www.olaelectric.com/careers", "Electric two-wheeler manufacturer and EV software.", "MEDIUM"),
                p("Ather Energy", "atherenergy.com", "https://www.atherenergy.com/careers", "Smart electric scooter and connected EV startup.", "MEDIUM"),
                p("BluSmart", "blu-smart.com", "https://blu-smart.com/careers", "All-electric ride-hailing and EV charging network.", "MEDIUM"),
                p("Rapido", "rapido.bike", "https://www.rapido.bike/Careers", "Bike taxi, auto, and urban mobility platform.", "MEDIUM"),
                p("Cars24", "cars24.com", "https://www.cars24.com/careers/", "Used car e-commerce and auto-tech platform.", "MEDIUM"),
                p("Spinny", "spinny.com", "https://www.spinny.com/careers/", "Full-stack used car retailing platform.", "MEDIUM"),
                p("CarDekho", "cardekho.com", "https://www.cardekho.com/careers", "Automotive search and fintech marketplace.", "MEDIUM"),
                p("Urban Company", "urbancompany.com", "https://www.urbancompany.com/careers", "At-home services marketplace across India and UAE.", "HARD"),
                p("Lenskart", "lenskart.com", "https://hiring.lenskart.com/", "Omnichannel eyewear and D2C retail tech.", "MEDIUM"),
                p("boAt", "boat-lifestyle.com", "https://www.boat-lifestyle.com/pages/careers", "Consumer audio and wearables D2C brand.", "EASY"),
                p("Mamaearth", "honasa.in", "https://honasa.in/careers", "D2C personal care brand (Honasa Consumer).", "EASY"),
                p("PhysicsWallah", "pw.live", "https://www.pw.live/careers", "Affordable edtech and test-prep platform.", "MEDIUM"),
                p("Unacademy", "unacademy.com", "https://unacademy.com/careers", "Online learning and competitive exam prep platform.", "MEDIUM"),
                p("upGrad", "upgrad.com", "https://www.upgrad.com/careers/", "Higher education and upskilling edtech platform.", "MEDIUM"),
                p("Scaler", "scaler.com", "https://www.scaler.com/careers/", "Tech upskilling and computer science edtech startup.", "HARD"),
                p("Simplilearn", "simplilearn.com", "https://www.simplilearn.com/careers", "Digital skills bootcamp and certification platform.", "EASY"),
                p("Eruditus", "eruditus.com", "https://www.eruditus.com/careers/", "Executive education platform partnering with global universities.", "MEDIUM"),
                p("Vedantu", "vedantu.com", "https://www.vedantu.com/careers", "Live online tutoring edtech startup.", "MEDIUM"),
                p("Postman", "postman.com", "https://www.postman.com/company/careers/", "API collaboration platform founded in India/US.", "HARD"),
                p("BrowserStack", "browserstack.com", "https://www.browserstack.com/careers", "Cloud web and mobile testing platform.", "HARD"),
                p("Chargebee", "chargebee.com", "https://www.chargebee.com/company/careers/", "Subscription billing and revenue growth SaaS.", "HARD"),
                p("Hasura", "hasura.io", "https://hasura.io/careers/", "GraphQL & instant data API engine.", "HARD"),
                p("Druva", "druva.com", "https://www.druva.com/company/careers", "Cloud data protection and SaaS backup.", "HARD"),
                p("Icertis", "icertis.com", "https://www.icertis.com/company/careers/", "Enterprise AI contract intelligence SaaS.", "MEDIUM"),
                p("Gupshup", "gupshup.io", "https://www.gupshup.io/careers", "Conversational messaging and AI chatbot platform.", "MEDIUM"),
                p("CleverTap", "clevertap.com", "https://clevertap.com/careers/", "Customer retention and mobile analytics SaaS.", "MEDIUM"),
                p("MoEngage", "moengage.com", "https://www.moengage.com/careers/", "Insights-led customer engagement platform.", "MEDIUM"),
                p("Yellow.ai", "yellow.ai", "https://yellow.ai/careers/", "Enterprise conversational AI automation startup.", "MEDIUM"),
                p("Haptik", "haptik.ai", "https://www.haptik.ai/careers", "Conversational AI assistant platform (Jio).", "MEDIUM"),
                p("Mindtickle", "mindtickle.com", "https://www.mindtickle.com/company/careers/", "Revenue enablement SaaS platform.", "HARD"),
                p("Whatfix", "whatfix.com", "https://whatfix.com/careers/", "Digital adoption platform (DAP) SaaS unicorn.", "MEDIUM"),
                p("Sprinto", "sprinto.com", "https://sprinto.com/careers/", "Automated security compliance SaaS for cloud companies.", "HARD"),
                p("Scrut Automation", "scrut.io", "https://www.scrut.io/careers", "Risk-first compliance automation platform.", "MEDIUM"),
                p("Perfios", "perfios.com", "https://www.perfios.com/careers/", "Real-time credit decisioning and fintech data SaaS.", "MEDIUM"),
                p("Juspay", "juspay.in", "https://juspay.in/careers", "Payments orchestration startup known for functional programming.", "HARD"),
                p("Cashfree Payments", "cashfree.com", "https://www.cashfree.com/careers/", "Payments and API banking platform.", "MEDIUM"),
                p("Pine Labs", "pinelabs.com", "https://www.pinelabs.com/careers", "Merchant commerce and POS fintech platform.", "MEDIUM"),
                p("BharatPe", "bharatpe.com", "https://bharatpe.com/careers", "Merchant QR payments and lending fintech.", "MEDIUM"),
                p("Acko", "acko.com", "https://www.acko.com/careers/", "Digital-first insurance tech startup.", "MEDIUM"),
                p("Digit Insurance", "godigit.com", "https://www.godigit.com/careers", "Cloud-native general insurance tech company.", "MEDIUM"),
                p("Policybazaar", "policybazaar.com", "https://www.policybazaar.com/careers/", "Online insurance aggregator and fintech.", "MEDIUM"),
                p("Paisabazaar", "paisabazaar.com", "https://www.paisabazaar.com/careers/", "Digital consumer credit and loan marketplace.", "EASY"),
                p("Slice", "sliceit.com", "https://www.sliceit.com/careers", "Consumer payments and banking fintech startup.", "MEDIUM"),
                p("Jupiter", "jupiter.money", "https://jupiter.money/careers/", "Digital banking and personal finance app.", "MEDIUM"),
                p("Fi Money", "fi.money", "https://fi.money/careers", "Neobank and smart money management platform.", "MEDIUM"),
                p("Navi", "navi.com", "https://navi.com/careers", "Digital lending, mutual funds, and insurance fintech.", "MEDIUM"),
                p("Khatabook", "khatabook.com", "https://khatabook.com/careers", "Digital ledger and merchant SaaS startup.", "MEDIUM"),
                p("OkCredit", "okcredit.in", "https://okcredit.in/careers", "Digital bookkeeping app for small businesses.", "MEDIUM"),
                p("Zolve", "zolve.com", "https://zolve.com/careers", "Cross-border neobank for students and professionals.", "HARD"),
                p("Rippling", "rippling.com", "https://www.rippling.com/careers", "Unified workforce HR, IT, and finance platform.", "HARD"),
                p("Deel", "deel.com", "https://www.deel.com/careers", "Global payroll and remote hiring platform.", "HARD"),
                p("Notion", "notion.so", "https://www.notion.so/careers", "Connected workspace for notes, docs, and projects.", "HARD"),
                p("Linear", "linear.app", "https://linear.app/careers", "High-speed software project planning tool.", "HARD"),
                p("Vercel", "vercel.com", "https://vercel.com/careers", "Frontend cloud and Next.js platform.", "HARD"),
                p("Supabase", "supabase.com", "https://supabase.com/careers", "Open-source Postgres developer platform.", "HARD"),
                p("Figma", "figma.com", "https://www.figma.com/careers/", "Collaborative interface design and prototyping tool.", "HARD"),
                p("Canva", "canva.com", "https://www.canva.com/careers/", "Visual communication and online design platform.", "HARD"),
                p("Perplexity AI", "perplexity.ai", "https://www.perplexity.ai/hub/careers", "AI-powered conversational answer engine.", "HARD"),
                p("Anthropic", "anthropic.com", "https://www.anthropic.com/careers", "AI safety and frontier language model company.", "HARD"),
                p("OpenAI", "openai.com", "https://openai.com/careers/", "AI research and deployment company.", "HARD"),
                p("Scale AI", "scale.com", "https://scale.com/careers", "AI data infrastructure and evaluation platform.", "HARD"),
                p("Hugging Face", "huggingface.co", "https://huggingface.co/jobs", "Open-source AI model hub and ML tooling.", "HARD"),
                p("Cohere", "cohere.com", "https://cohere.com/careers", "Enterprise large language models and retrieval AI.", "HARD"),
                p("Mistral AI", "mistral.ai", "https://mistral.ai/careers/", "Frontier open-weight and enterprise AI models.", "HARD"),
                p("ElevenLabs", "elevenlabs.io", "https://elevenlabs.io/careers", "AI voice synthesis and audio technology.", "HARD"),
                p("Runway", "runwayml.com", "https://runwayml.com/careers", "Generative AI video and creative tools.", "HARD"),
                p("Cursor", "cursor.com", "https://www.cursor.com/careers", "AI-native code editor built by Anysphere.", "HARD"),
                p("Replit", "replit.com", "https://replit.com/site/careers", "Browser-based AI coding and deployment platform.", "HARD"),
                p("Retool", "retool.com", "https://retool.com/careers", "Developer platform for building internal software quickly.", "HARD"),
                p("Airtable", "airtable.com", "https://www.airtable.com/careers", "Low-code relational database and app platform.", "HARD"),
                p("Plaid", "plaid.com", "https://plaid.com/careers/", "Fintech data network connecting bank accounts to apps.", "HARD"),
                p("Brex", "brex.com", "https://www.brex.com/careers", "Corporate cards and spend management fintech.", "HARD"),
                p("Ramp", "ramp.com", "https://ramp.com/careers", "Finance automation and corporate spend platform.", "HARD"),
                p("Mercury", "mercury.com", "https://mercury.com/jobs", "Banking stack for startups and founders.", "HARD"),
                p("Gusto", "gusto.com", "https://gusto.com/about/careers", "Cloud payroll, benefits, and HR platform.", "MEDIUM"),
                p("Toast", "pos.toasttab.com", "https://careers.toasttab.com/", "Restaurant point-of-sale and management SaaS.", "MEDIUM"),
                p("Klarna", "klarna.com", "https://www.klarna.com/careers/", "Global payments and AI shopping assistant.", "HARD"),
                p("Revolut", "revolut.com", "https://www.revolut.com/careers/", "Global digital banking and super-app fintech.", "HARD"),
                p("Monzo", "monzo.com", "https://monzo.com/careers/", "Cloud-native digital bank in the UK.", "HARD"),
                p("Wise", "wise.com", "https://wise.jobs/", "Global cross-border money transfer platform.", "HARD"),
                p("Practo", "practo.com", "https://www.practo.com/company/careers", "Digital healthcare consultations and clinic SaaS.", "MEDIUM"),
                p("PharmEasy", "pharmeasy.in", "https://pharmeasy.in/careers", "Online pharmacy and diagnostics healthtech.", "MEDIUM")
        );
    }

    private static CompanySeed p(String name, String domain, String careersUrl, String desc, String diff) {
        return new CompanySeed(name, domain, careersUrl, desc, diff);
    }
}
