package com.reporting.repository;

import com.reporting.model.Report;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReportRepository extends JpaRepository<Report, Long> {
    List<Report> findAllByOrderByGeneratedAtDesc();
    List<Report> findByProjectIdOrderByGeneratedAtDesc(Long projectId);
}