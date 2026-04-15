package com.reporting.model;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
@Entity
@Table(name = "resources")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Resource {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String name;
    private String email;
    private String role;
    private Double hourlyRate;
    private Integer allocatedHours;
    private Integer usedHours;
    
    @Enumerated(EnumType.STRING)
    private AvailabilityStatus availability;
    
    @ManyToOne
    @JoinColumn(name = "project_id")
    private Project project;
    
    public enum AvailabilityStatus {
        AVAILABLE, PARTIALLY_AVAILABLE, UNAVAILABLE
    }
}