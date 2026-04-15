package com.reporting.model;
import jakarta.persistence.*;
import lombok.*;
@Entity
@Table(name = "report_tasks")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReportTask {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String name;
    private String cronExpression;
    
    @Enumerated(EnumType.STRING)
    private Report.ReportType reportType;
    
    private Long projectId; // null means all projects
    private Boolean active;
    private String recipients; // comma-separated emails
}