package com.reporting.repository;

import com.reporting.model.ReportTask;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReportTaskRepository extends JpaRepository<ReportTask, Long> {
    List<ReportTask> findByActiveTrue();
}