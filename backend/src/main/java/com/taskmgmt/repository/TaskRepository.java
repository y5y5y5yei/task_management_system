package com.taskmgmt.repository;

import com.taskmgmt.entity.Task;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long>, JpaSpecificationExecutor<Task> {

    List<Task> findByAssigneeId(Long assigneeId);

    List<Task> findByCreatorId(Long creatorId);

    long countByStatus(Task.Status status);

    long countByPriority(Task.Priority priority);

    // 逾期未完成任务
    @Query("SELECT t FROM Task t WHERE t.deadline < :today AND t.status NOT IN :doneStatuses")
    List<Task> findOverdueTasks(@Param("today") LocalDate today, @Param("doneStatuses") List<Task.Status> doneStatuses);

    // 临近截止日期的任务（3天内）
    @Query("SELECT t FROM Task t WHERE t.deadline BETWEEN :today AND :threeDaysLater AND t.status NOT IN :doneStatuses")
    List<Task> findNearDeadlineTasks(@Param("today") LocalDate today, @Param("threeDaysLater") LocalDate threeDaysLater, @Param("doneStatuses") List<Task.Status> doneStatuses);

    // 导师维度：查看其创建的或其实习生被指派的任务
    @Query("SELECT t FROM Task t WHERE t.creatorId = :mentorId OR t.assigneeId IN :internIds")
    Page<Task> findMentorVisibleTasks(@Param("mentorId") Long mentorId, @Param("internIds") List<Long> internIds, Pageable pageable);

    // 按创建人统计完成率
    @Query("SELECT t.assigneeId, COUNT(t), SUM(CASE WHEN t.status = 'DONE' THEN 1 ELSE 0 END) FROM Task t WHERE t.assigneeId IS NOT NULL GROUP BY t.assigneeId")
    List<Object[]> countCompletionByAssignee();
}
