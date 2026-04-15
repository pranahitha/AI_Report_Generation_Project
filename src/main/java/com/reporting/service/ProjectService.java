package com.reporting.service;
import com.reporting.model.Project;
import com.reporting.repository.ProjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
@Service
@RequiredArgsConstructor
public class ProjectService {
    
    private final ProjectRepository projectRepository;
    
    public List<Project> getAllProjects() {
        return projectRepository.findAll();
    }
    
    public Project getProject(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Project not found: " + id));
    }
    
    @Transactional
    public Project createProject(Project project) {
        return projectRepository.save(project);
    }
    
    @Transactional
    public Project updateProject(Long id, Project updates) {
        Project existing = getProject(id);
        existing.setName(updates.getName());
        existing.setDescription(updates.getDescription());
        existing.setStatus(updates.getStatus());
        existing.setBudget(updates.getBudget());
        existing.setSpentBudget(updates.getSpentBudget());
        existing.setCompletionPercentage(updates.getCompletionPercentage());
        existing.setEndDate(updates.getEndDate());
        return projectRepository.save(existing);
    }
    
    public List<Project> getProjectsByStatus(Project.ProjectStatus status) {
        return projectRepository.findByStatus(status);
    }
    
    public DashboardStats getDashboardStats() {
        List<Project> all = projectRepository.findAll();
        
        return new DashboardStats(
            all.size(),
            all.stream().filter(p -> p.getStatus() == Project.ProjectStatus.IN_PROGRESS).count(),
            all.stream().filter(p -> p.getStatus() == Project.ProjectStatus.COMPLETED).count(),
            all.stream().mapToDouble(p -> p.getBudget() != null ? p.getBudget() : 0).sum(),
            all.stream().mapToDouble(p -> p.getSpentBudget() != null ? p.getSpentBudget() : 0).sum(),
            all.stream().mapToInt(p -> p.getCompletionPercentage() != null ? p.getCompletionPercentage() : 0)
                .average().orElse(0)
        );
    }
    
    public record DashboardStats(
        long totalProjects,
        long activeProjects,
        long completedProjects,
        double totalBudget,
        double totalSpent,
        double avgCompletion
    ) {}
}