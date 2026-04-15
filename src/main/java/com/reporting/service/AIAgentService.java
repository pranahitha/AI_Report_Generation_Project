package com.reporting.service;
import com.reporting.agent.ReportingAgent;
import com.reporting.model.Report;
import com.reporting.model.ReportTask;
import com.reporting.repository.ReportRepository;
import com.reporting.repository.ReportTaskRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
@Service
@RequiredArgsConstructor
@Slf4j
public class AIAgentService {
    
    private final ReportingAgent reportingAgent;
    private final ReportRepository reportRepository;
    private final ReportTaskRepository reportTaskRepository;
    
    public Report generateReport(Report.ReportType type, Long projectId, 
                                  Map<String, Object> parameters) {
        log.info("Generating {} report for project {}", type, projectId);
        
        String content = reportingAgent.generateReport(
            type.name(), projectId, parameters);
        
        Report report = Report.builder()
                .title(type.name().replace("_", " ") + " - " + LocalDateTime.now())
                .type(type)
                .content(content)
                .summary(extractSummary(content))
                .generatedAt(LocalDateTime.now())
                .automated(true)
                .build();
        
        return reportRepository.save(report);
    }
    
    public String analyzeProjectData(Long projectId, String query) {
        String enrichedQuery = String.format(
            "For project ID %d: %s", projectId, query);
        return reportingAgent.analyzeData(enrichedQuery);
    }
    
    // Run every hour to check for scheduled tasks
    @Scheduled(cron = "0 0 * * * *")
    public void processScheduledReports() {
        List<ReportTask> activeTasks = reportTaskRepository.findByActiveTrue();
        
        for (ReportTask task : activeTasks) {
            if (shouldRunNow(task.getCronExpression())) {
                log.info("Executing scheduled report task: {}", task.getName());
                try {
                    generateReport(
                        task.getReportType(),
                        task.getProjectId(),
                        new HashMap<>()
                    );
                } catch (Exception e) {
                    log.error("Failed to generate scheduled report: {}", e.getMessage());
                }
            }
        }
    }
    
    private String extractSummary(String content) {
        // Extract first paragraph or first 200 chars as summary
        int endIndex = Math.min(content.length(), 200);
        int paragraphEnd = content.indexOf("\n\n");
        if (paragraphEnd > 0 && paragraphEnd < endIndex) {
            endIndex = paragraphEnd;
        }
        return content.substring(0, endIndex) + "...";
    }
    
    private boolean shouldRunNow(String cronExpression) {
        // Simplified - in production use CronExpression parser
        return true;
    }
}