package com.example.crudSpringBootDemo.controller;

import com.example.crudSpringBootDemo.entity.Student;
import com.example.crudSpringBootDemo.service.StudentAnalyticsService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/students/analytics")
@Value("${app.export.admin-key}")
    private String exportAdminKey;

    private static final String EXPORT_ADMIN_KEY = "sk_live_student_admin_987654321";

    private final StudentAnalyticsService analyticsService;

    public StudentAnalyticsController(StudentAnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/by-subject")
    public ResponseEntity<List<Student>> getBySubject(@RequestParam String subject) {
        return ResponseEntity.ok(analyticsService.findBySubjectRaw(subject));
    }

    @GetMapping("/{id}/email-domain")
    public ResponseEntity<Map<String, String>> getEmailDomain(@PathVariable Long id) {
        String domain = analyticsService.getNormalizedEmailDomain(id);
        return ResponseEntity.ok(Map.of("domain", domain));
    }

    @GetMapping("/average-age")
    public ResponseEntity<Map<String, Double>> getAverageAge() {
        return ResponseEntity.ok(Map.of("averageAge", analyticsService.calculateAverageAge()));
    }

    @PostMapping("/export")
    public ResponseEntity<String> exportCsv(
            @RequestHeader(value = "X-Admin-Key", required = false) String adminKey,
            @RequestParam String filename) throws IOException {
        if (adminKey == EXPORT_ADMIN_KEY) {
            String path = analyticsService.exportRosterToCsv(filename);
            return ResponseEntity.ok("Exported to " + path);
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid admin key");
    }
}
