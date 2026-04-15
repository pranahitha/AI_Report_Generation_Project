package com.reporting.agent.tools;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.reporting.model.Report;
import com.reporting.repository.ReportRepository;
import dev.langchain4j.agent.tool.Tool;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;
import java.util.Map;
@Component
@RequiredArgsConstructor
public class ReportGeneratorTool {
    
    private final ReportRepository reportRepository;
    private final ObjectMapper objectMapper;
    
    @Tool("Saves a generated report to the database")
    public String saveReport(String title, String type, String content, 
                            String summary, Long projectId) {
        try {
            Report report = Report.builder()
                    .title(title)
                    .type(Report.ReportType.valueOf(type))
                    .content(content)
                    .summary(summary)
                    .generatedAt(LocalDateTime.now())
                    .automated(true)
                    .build();
            
            Report saved = reportRepository.save(report);
            return "Report saved with ID: " + saved.getId();
        } catch (Exception e) {
            return "Error saving report: " + e.getMessage();
        }
    }
    
    @Tool("Formats data into a structured report section")
    public String formatReportSection(String sectionTitle, Map<String, Object> data) {
        StringBuilder sb = new StringBuilder();
        sb.append("## ").append(sectionTitle).append("\n\n");
        
        data.forEach((key, value) -> {
            String formattedKey = key.replaceAll("([A-Z])", " $1").trim();
            formattedKey = Character.toUpperCase(formattedKey.charAt(0)) + formattedKey.substring(1);
            sb.append("- **").append(formattedKey).append("**: ").append(value).append("\n");
        });
        
        return sb.toString();
    }
}