package com.taskmgmt.repository;

import com.taskmgmt.entity.StatusChangeLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StatusChangeLogRepository extends JpaRepository<StatusChangeLog, Long> {

    List<StatusChangeLog> findByTaskIdOrderByChangedAtDesc(Long taskId);
}
