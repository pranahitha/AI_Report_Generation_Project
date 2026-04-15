package com.reporting.model;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
@Entity
@Table(name = "reports")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Report {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String title;
    
    @Enumerated(EnumType.STRING)
    private ReportType type;
    
    @Column(columnDefinition = "TEXT")
    private String content;
    
    @Column(columnDefinition = "TEXT")
    private String summary;
    
    @Column(columnDefinition = "jsonb")
    private String metricsJson;
    
    private LocalDateTime generatedAt;
    private Boolean automated;
    
    @ManyToOne
    @JoinColumn(name = "project_id")
    private Project project;
    
    public enum ReportType {
        DAILY_STANDUP, WEEKLY_SUMMARY, MONTHLY_REVIEW, 
        RESOURCE_UTILIZATION, BUDGET_ANALYSIS, RISK_ASSESSMENT
    }
}