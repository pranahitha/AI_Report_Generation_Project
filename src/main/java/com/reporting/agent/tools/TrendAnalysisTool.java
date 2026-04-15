package com.reporting.agent.tools;
import com.reporting.repository.ReportRepository;
import dev.langchain4j.agent.tool.Tool;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;
import java.util.*;
@Component
@RequiredArgsConstructor
public class TrendAnalysisTool {
    
    private final ReportRepository reportRepository;
    
    @Tool("Analyzes historical trends for a project over a specified period")
    public Map<String, Object> analyzeTrends(Long projectId, int daysBack) {
        LocalDateTime since = LocalDateTime.now().minusDays(daysBack);
        
        // Simulated trend analysis - in production, query historical data
        Map<String, Object> trends = new HashMap<>();
        trends.put("period", daysBack + " days");
        trends.put("budgetTrend", "INCREASING"); // Would calculate from historical data
        trends.put("completionVelocity", 2.5); // % per week
        trends.put("resourceTrend", "STABLE");
        trends.put("riskIndicators", List.of(
            "Budget utilization approaching 80%",
            "2 resources overallocated"
        ));
        trends.put("positiveIndicators", List.of(
            "Completion rate ahead of schedule",
            "No blockers reported this week"
        ));
        
        return trends;
    }
    
    @Tool("Predicts project completion based on current velocity")
    public Map<String, Object> predictCompletion(Long projectId) {
        Map<String, Object> prediction = new HashMap<>();
        prediction.put("estimatedCompletionDate", "2024-03-15");
        prediction.put("confidence", 75);
        prediction.put("risks", List.of(
            "Resource availability may impact timeline",
            "Dependencies on external deliverables"
        ));
        return prediction;
    }
}