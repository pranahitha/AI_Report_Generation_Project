package com.reporting.controller;
import com.reporting.model.Resource;
import com.reporting.service.ResourceService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
@RestController
@RequestMapping("/api/resources")
@RequiredArgsConstructor
@CrossOrigin(origins = "[localhost](http://localhost:4200)")
public class ResourceController {
    
    private final ResourceService resourceService;
    
    @GetMapping
    public List<Resource> getAllResources() {
        return resourceService.getAllResources();
    }
    
    @GetMapping("/project/{projectId}")
    public List<Resource> getByProject(@PathVariable Long projectId) {
        return resourceService.getResourcesByProject(projectId);
    }
    
    @PostMapping
    public Resource createResource(@RequestBody Resource resource) {
        return resourceService.createResource(resource);
    }
    
    @PutMapping("/{id}")
    public Resource updateResource(@PathVariable Long id, @RequestBody Resource resource) {
        return resourceService.updateResource(id, resource);
    }
    
    @GetMapping("/utilization")
    public Map<String, Object> getUtilizationStats() {
        return resourceService.getUtilizationStats();
    }
}