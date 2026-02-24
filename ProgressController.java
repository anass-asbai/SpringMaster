package com.springmaster.controller;

import com.springmaster.entity.*;
import com.springmaster.repository.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/progress")
@RequiredArgsConstructor
public class ProgressController {

    private final UserProgressRepository progressRepo;
    private final UserRepository userRepo;

    @Data
    static class MarkDoneRequest {
        @NotBlank String lessonId;
        @NotBlank String moduleId;
        Integer quizScore;
    }

    // GET /api/progress — full progress summary for logged-in user
    @GetMapping
    public ResponseEntity<?> getProgress(Authentication auth) {
        User user = userRepo.findByUsername(auth.getName()).orElseThrow();
        List<UserProgress> all = progressRepo.findByUserAndCompleted(user, true);

        List<String> completedIds = all.stream()
                .map(UserProgress::getLessonId)
                .collect(Collectors.toList());

        Map<String, Long> byModule = all.stream()
                .collect(Collectors.groupingBy(UserProgress::getModuleId, Collectors.counting()));

        long total = completedIds.size();
        int totalLessons = 1024;
        double pct = Math.round((double) total / totalLessons * 1000.0) / 10.0;

        return ResponseEntity.ok(Map.of(
                "totalCompleted", total,
                "totalLessons", totalLessons,
                "percentage", pct,
                "completedLessonIds", completedIds,
                "completedByModule", byModule
        ));
    }

    // POST /api/progress/complete — mark a lesson as done
    @PostMapping("/complete")
    public ResponseEntity<?> markComplete(@Valid @RequestBody MarkDoneRequest req,
                                          Authentication auth) {
        User user = userRepo.findByUsername(auth.getName()).orElseThrow();

        Optional<UserProgress> existing = progressRepo.findByUserAndLessonId(user, req.lessonId);
        UserProgress progress;

        if (existing.isPresent()) {
            progress = existing.get();
            progress.setCompleted(true);
            progress.setCompletedAt(LocalDateTime.now());
            if (req.quizScore != null) progress.setQuizScore(req.quizScore);
        } else {
            progress = UserProgress.builder()
                    .user(user)
                    .lessonId(req.lessonId)
                    .moduleId(req.moduleId)
                    .completed(true)
                    .quizScore(req.quizScore)
                    .build();
        }
        progressRepo.save(progress);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "lessonId", req.lessonId,
                "message", "Lesson marked as complete!"
        ));
    }

    // DELETE /api/progress/{lessonId} — unmark a lesson
    @DeleteMapping("/{lessonId}")
    public ResponseEntity<?> unmark(@PathVariable String lessonId, Authentication auth) {
        User user = userRepo.findByUsername(auth.getName()).orElseThrow();
        progressRepo.findByUserAndLessonId(user, lessonId).ifPresent(p -> {
            p.setCompleted(false);
            progressRepo.save(p);
        });
        return ResponseEntity.ok(Map.of("success", true, "lessonId", lessonId));
    }

    // POST /api/progress/sync — bulk sync (for offline usage)
    @PostMapping("/sync")
    public ResponseEntity<?> syncProgress(@RequestBody Map<String, Object> body,
                                          Authentication auth) {
        User user = userRepo.findByUsername(auth.getName()).orElseThrow();

        @SuppressWarnings("unchecked")
        List<Map<String, String>> lessons = (List<Map<String, String>>) body.get("completedLessons");
        if (lessons != null) {
            for (Map<String, String> l : lessons) {
                String lessonId = l.get("lessonId");
                String moduleId = l.get("moduleId");
                if (lessonId != null && moduleId != null &&
                        !progressRepo.existsByUserAndLessonId(user, lessonId)) {
                    progressRepo.save(UserProgress.builder()
                            .user(user).lessonId(lessonId).moduleId(moduleId).completed(true)
                            .build());
                }
            }
        }
        return ResponseEntity.ok(Map.of("success", true, "message", "Progress synced"));
    }
}
