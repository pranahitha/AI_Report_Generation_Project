package com.reporting.controller;
import com.reporting.model.Report;
import com.reporting.model.ReportTask;
import com.reporting.repository.ReportRepository;
import com.reporting.repository.ReportTaskRepository;
import com.reporting.service.AIAgentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
@CrossOrigin(origins = "[localhost](http://localhost:4200)")
public class ReportController {
    
    private final AIAgentService aiAgentService;
    private final ReportRepository reportRepository;
    private final ReportTaskRepository reportTaskRepository;
    
    @PostMapping("/generate")
    public ResponseEntity<Report> generateReport(@RequestBody GenerateReportRequest request) {
        Report report = aiAgentService.generateReport(
            request.type(),
            request.projectId(),
            request.parameters() != null ? request.parameters() : Map.of()
        );
        return ResponseEntity.ok(report);
    }
    
    @PostMapping("/analyze")
    public ResponseEntity<AnalysisResponse> analyzeData(@RequestBody AnalysisRequest request) {
        String analysis = aiAgentService.analyzeProjectData(
            request.projectId(), 
            request.query()
        );
        return ResponseEntity.ok(new AnalysisResponse(analysis));
    }
    
    @GetMapping
    public List<Report> getAllReports() {
        return reportRepository.findAllByOrderByGeneratedAtDesc();
    }
    
    @GetMapping("/project/{projectId}")
    public List<Report> getReportsByProject(@PathVariable Long projectId) {
        return reportRepository.findByProjectIdOrderByGeneratedAtDesc(projectId);
    }
    
    @GetMapping("/{id}")
    public Report getReport(@PathVariable Long id) {
        return reportRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Report not found"));
    }
    
    // Scheduled task management
    @GetMapping("/tasks")
    public List<ReportTask> getAllTasks() {
        return reportTaskRepository.findAll();
    }
    
    @PostMapping("/tasks")
    public ReportTask createTask(@RequestBody ReportTask task) {
        return reportTaskRepository.save(task);
    }
    
    @PutMapping("/tasks/{id}/toggle")
    public ReportTask toggleTask(@PathVariable Long id) {
        ReportTask task = reportTaskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Task not found"));
        task.setActive(!task.getActive());
        return reportTaskRepository.save(task);
    }
    
    @DeleteMapping("/tasks/{id}")
    public void deleteTask(@PathVariable Long id) {
        reportTaskRepository.deleteById(id);
    }
    
    // DTOs
    record GenerateReportRequest(
        Report.ReportType type,
        Long projectId,
        Map<String, Object> parameters
    ) {}
    
    record AnalysisRequest(Long projectId, String query) {}
    record AnalysisResponse(String analysis) {}
}