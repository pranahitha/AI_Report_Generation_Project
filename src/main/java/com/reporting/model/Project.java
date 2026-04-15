package com.reporting.model;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.util.List;
@Entity
@Table(name = "projects")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Project {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String name;
    private String description;
    
    @Enumerated(EnumType.STRING)
    private ProjectStatus status;
    
    private LocalDate startDate;
    private LocalDate endDate;
    private Double budget;
    private Double spentBudget;
    private Integer completionPercentage;
    
    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL)
    private List<Resource> resources;
    
    public enum ProjectStatus {
        PLANNING, IN_PROGRESS, ON_HOLD, COMPLETED, CANCELLED
    }
}