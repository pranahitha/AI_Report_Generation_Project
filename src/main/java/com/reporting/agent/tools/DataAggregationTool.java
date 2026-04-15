package com.reporting.agent.tools;
import com.reporting.model.Project;
import com.reporting.model.Resource;
import com.reporting.repository.ProjectRepository;
import com.reporting.repository.ResourceRepository;
import dev.langchain4j.agent.tool.Tool;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
@Component
@RequiredArgsConstructor
public class DataAggregationTool {
    
    private final ProjectRepository projectRepository;
    private final ResourceRepository resourceRepository;
    
    @Tool("Retrieves project metrics including budget, timeline, and completion status")
    public Map<String, Object> getProjectMetrics(Long projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found"));
        
        Map<String, Object> metrics = new HashMap<>();
        metrics.put("projectName", project.getName());
        metrics.put("status", project.getStatus().name());
        metrics.put("completionPercentage", project.getCompletionPercentage());
        metrics.put("totalBudget", project.getBudget());
        metrics.put("spentBudget", project.getSpentBudget());
        metrics.put("budgetUtilization", 
            project.getBudget() > 0 ? (project.getSpentBudget() / project.getBudget()) * 100 : 0);
        metrics.put("daysRemaining", calculateDaysRemaining(project));
        
        return metrics;
    }
    
    @Tool("Retrieves resource utilization data for a project or all projects")
    public Map<String, Object> getResourceUtilization(Long projectId) {
        List<Resource> resources = projectId != null 
            ? resourceRepository.findByProjectId(projectId)
            : resourceRepository.findAll();
        
        int totalAllocated = resources.stream()
            .mapToInt(Resource::getAllocatedHours).sum();
        int totalUsed = resources.stream()
            .mapToInt(Resource::getUsedHours).sum();
        
        long available = resources.stream()
            .filter(r -> r.getAvailability() == Resource.AvailabilityStatus.AVAILABLE)
            .count();
        
        Map<String, Object> utilization = new HashMap<>();
        utilization.put("totalResources", resources.size());
        utilization.put("totalAllocatedHours", totalAllocated);
        utilization.put("totalUsedHours", totalUsed);
        utilization.put("utilizationRate", 
            totalAllocated > 0 ? ((double) totalUsed / totalAllocated) * 100 : 0);
        utilization.put("availableResources", available);
        utilization.put("resourceBreakdown", buildResourceBreakdown(resources));
        
        return utilization;
    }
    
    @Tool("Gets all active projects summary")
    public List<Map<String, Object>> getAllProjectsSummary() {
        return projectRepository.findByStatusNot(Project.ProjectStatus.CANCELLED)
            .stream()
            .map(p -> {
                Map<String, Object> summary = new HashMap<>();
                summary.put("id", p.getId());
                summary.put("name", p.getName());
                summary.put("status", p.getStatus().name());
                summary.put("completion", p.getCompletionPercentage());
                summary.put("budgetHealth", calculateBudgetHealth(p));
                return summary;
            })
            .toList();
    }
    
    private long calculateDaysRemaining(Project project) {
        if (project.getEndDate() == null) return -1;
        return java.time.temporal.ChronoUnit.DAYS.between(
            java.time.LocalDate.now(), project.getEndDate());
    }
    
    private String calculateBudgetHealth(Project project) {
        if (project.getBudget() == null || project.getBudget() == 0) return "N/A";
        double ratio = project.getSpentBudget() / project.getBudget();
        if (ratio < 0.7) return "HEALTHY";
        if (ratio < 0.9) return "WARNING";
        return "CRITICAL";
    }
    
    private List<Map<String, Object>> buildResourceBreakdown(List<Resource> resources) {
        return resources.stream()
            .map(r -> {
                Map<String, Object> breakdown = new HashMap<>();
                breakdown.put("name", r.getName());
                breakdown.put("role", r.getRole());
                breakdown.put("utilization", r.getAllocatedHours() > 0 
                    ? ((double) r.getUsedHours() / r.getAllocatedHours()) * 100 : 0);
                breakdown.put("availability", r.getAvailability().name());
                return breakdown;
            })
            .toList();
    }
}
