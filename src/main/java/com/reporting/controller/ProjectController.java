package com.reporting.controller;
import com.reporting.model.Project;
import com.reporting.service.ProjectService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
@CrossOrigin(origins = "[localhost](http://localhost:4200)")
public class ProjectController {
    
    private final ProjectService projectService;
    
    @GetMapping
    public List<Project> getAllProjects() {
        return projectService.getAllProjects();
    }
    
    @GetMapping("/{id}")
    public Project getProject(@PathVariable Long id) {
        return projectService.getProject(id);
    }
    
    @PostMapping
    public Project createProject(@RequestBody Project project) {
        return projectService.createProject(project);
    }
    
    @PutMapping("/{id}")
    public Project updateProject(@PathVariable Long id, @RequestBody Project project) {
        return projectService.updateProject(id, project);
    }
    
    @GetMapping("/status/{status}")
    public List<Project> getByStatus(@PathVariable Project.ProjectStatus status) {
        return projectService.getProjectsByStatus(status);
    }
    
    @GetMapping("/dashboard/stats")
    public ResponseEntity<ProjectService.DashboardStats> getDashboardStats() {
        return ResponseEntity.ok(projectService.getDashboardStats());
    }
}