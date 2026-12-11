package com.prepmate.controller;

import com.prepmate.dto.RequestDtos.DailyTaskRequest;
import com.prepmate.model.AdminTask;
import com.prepmate.model.DailyTask;
import com.prepmate.model.StudentTaskCompletion;
import com.prepmate.repository.AdminTaskRepository;
import com.prepmate.repository.DailyTaskRepository;
import com.prepmate.repository.StudentTaskCompletionRepository;
import com.prepmate.service.GamificationService;
import com.prepmate.service.ProgressService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/tasks")
public class DailyTaskController {

    private final DailyTaskRepository repo;
    private final AdminTaskRepository adminTaskRepo;
    private final StudentTaskCompletionRepository completionRepo;
    private final ProgressService progressService;
    private final GamificationService gamificationService;

    public DailyTaskController(
            DailyTaskRepository repo,
            AdminTaskRepository adminTaskRepo,
            StudentTaskCompletionRepository completionRepo,
            ProgressService progressService,
            GamificationService gamificationService
    ) {
        this.repo = repo;
        this.adminTaskRepo = adminTaskRepo;
        this.completionRepo = completionRepo;
        this.progressService = progressService;
        this.gamificationService = gamificationService;
    }

    @GetMapping
    public List<DailyTask> list(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        return repo.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @PostMapping
    public DailyTask create(Authentication auth, @Valid @RequestBody DailyTaskRequest req) {
        Long userId = (Long) auth.getPrincipal();
        DailyTask task = new DailyTask();
        task.setUserId(userId);
        task.setTitle(req.title().trim());
        task.setCategory(req.category().trim().toUpperCase());
        task.setEstimatedMinutes(req.estimatedMinutes());
        task.setTaskDate(LocalDate.now());
        task.setCompleted(false);
        DailyTask saved = repo.save(task);
        progressService.recalculateReadiness(userId);
        return saved;
    }

    @PatchMapping("/{id}/toggle")
    public ResponseEntity<?> toggle(Authentication auth, @PathVariable Long id) {
        Long userId = (Long) auth.getPrincipal();
        return repo.findById(id)
                .filter(t -> t.getUserId().equals(userId))
                .map(t -> {
                    boolean nextCompleted = !Boolean.TRUE.equals(t.getCompleted());
                    t.setCompleted(nextCompleted);
                    DailyTask updated = repo.save(t);
                    if (nextCompleted) {
                        gamificationService.recordDailyActivity(userId, 10);
                    }
                    progressService.recalculateReadiness(userId);
                    return ResponseEntity.ok(updated);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(Authentication auth, @PathVariable Long id) {
        Long userId = (Long) auth.getPrincipal();
        return repo.findById(id)
                .filter(t -> t.getUserId().equals(userId))
                .map(t -> {
                    repo.delete(t);
                    progressService.recalculateReadiness(userId);
                    return ResponseEntity.noContent().build();
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // --- Admin-Assigned Tasks with Per-Student Completion Tracking ---
    @GetMapping("/assigned")
    public List<Map<String, Object>> listAssigned(Authentication auth) {
        Long studentId = (Long) auth.getPrincipal();
        List<AdminTask> assigned = adminTaskRepo.findByCompanyIdIsNullAndActiveTrueOrderByCreatedAtDesc();
        Map<Long, StudentTaskCompletion> completionMap = completionRepo.findByStudentId(studentId)
                .stream()
                .collect(Collectors.toMap(StudentTaskCompletion::getAdminTaskId, c -> c, (a, b) -> a));

        List<Map<String, Object>> result = new ArrayList<>();
        for (AdminTask t : assigned) {
            StudentTaskCompletion comp = completionMap.get(t.getId());
            boolean done = comp != null && Boolean.TRUE.equals(comp.getCompleted());
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", t.getId());
            row.put("title", t.getTitle());
            row.put("description", t.getDescription());
            row.put("category", t.getCategory());
            row.put("frequency", t.getFrequency());
            row.put("estimatedMinutes", t.getEstimatedMinutes());
            row.put("points", t.getPoints());
            row.put("dueDate", t.getDueDate());
            row.put("completed", done);
            row.put("completedAt", done ? comp.getCompletedAt() : null);
            result.add(row);
        }
        return result;
    }

    @PatchMapping("/assigned/{adminTaskId}/toggle")
    public ResponseEntity<?> toggleAssigned(Authentication auth, @PathVariable Long adminTaskId) {
        Long studentId = (Long) auth.getPrincipal();
        AdminTask task = adminTaskRepo.findById(adminTaskId).orElse(null);
        if (task == null) {
            return ResponseEntity.notFound().build();
        }

        Optional<StudentTaskCompletion> existing = completionRepo.findByStudentIdAndAdminTaskId(studentId, adminTaskId);
        boolean completedNow;
        if (existing.isPresent()) {
            StudentTaskCompletion comp = existing.get();
            completedNow = !Boolean.TRUE.equals(comp.getCompleted());
            comp.setCompleted(completedNow);
            comp.setCompletedDate(LocalDate.now());
            comp.setCompletedAt(Instant.now());
            completionRepo.save(comp);
        } else {
            StudentTaskCompletion comp = new StudentTaskCompletion();
            comp.setStudentId(studentId);
            comp.setAdminTaskId(adminTaskId);
            comp.setCompleted(true);
            comp.setCompletedDate(LocalDate.now());
            comp.setCompletedAt(Instant.now());
            completionRepo.save(comp);
            completedNow = true;
        }

        int taskPts = task.getPoints() != null ? task.getPoints() : 20;
        if (completedNow) {
            gamificationService.recordDailyActivity(studentId, taskPts);
        } else {
            gamificationService.recordDailyActivity(studentId, -taskPts);
        }
        progressService.recalculateReadiness(studentId);

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("id", task.getId());
        res.put("completed", completedNow);
        res.put("points", taskPts);
        return ResponseEntity.ok(res);
    }
}
