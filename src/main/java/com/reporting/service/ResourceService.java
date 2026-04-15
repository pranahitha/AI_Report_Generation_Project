package com.reporting.service;
import com.reporting.model.Resource;
import com.reporting.repository.ResourceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
@Service
@RequiredArgsConstructor
public class ResourceService {
    
    private final ResourceRepository resourceRepository;
    
    public List<Resource> getAllResources() {
        return resourceRepository.findAll();
    }
    
    public List<Resource> getResourcesByProject(Long projectId) {
        return resourceRepository.findByProjectId(projectId);
    }
    
    public Resource createResource(Resource resource) {
        return resourceRepository.save(resource);
    }
    
    public Resource updateResource(Long id, Resource updates) {
        Resource existing = resourceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Resource not found"));
        existing.setName(updates.getName());
        existing.setRole(updates.getRole());
        existing.setAllocatedHours(updates.getAllocatedHours());
        existing.setUsedHours(updates.getUsedHours());
        existing.setAvailability(updates.getAvailability());
        return resourceRepository.save(existing);
    }
    
    public Map<String, Object> getUtilizationStats() {
        List<Resource> all = resourceRepository.findAll();
        
        int totalAllocated = all.stream().mapToInt(Resource::getAllocatedHours).sum();
        int totalUsed = all.stream().mapToInt(Resource::getUsedHours).sum();
        
        Map<Resource.AvailabilityStatus, Long> byAvailability = all.stream()
            .collect(Collectors.groupingBy(Resource::getAvailability, Collectors.counting()));
        
        Map<String, Long> byRole = all.stream()
            .collect(Collectors.groupingBy(Resource::getRole, Collectors.counting()));
        
        return Map.of(
            "totalResources", all.size(),
            "totalAllocatedHours", totalAllocated,
            "totalUsedHours", totalUsed,
            "utilizationRate", totalAllocated > 0 ? (double) totalUsed / totalAllocated * 100 : 0,
            "byAvailability", byAvailability,
            "byRole", byRole
        );
    }
}