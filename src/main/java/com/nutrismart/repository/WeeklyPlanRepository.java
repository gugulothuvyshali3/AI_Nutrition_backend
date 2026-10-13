package com.nutrismart.repository;

import com.nutrismart.model.WeeklyPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WeeklyPlanRepository extends JpaRepository<WeeklyPlan, Long> {

    List<WeeklyPlan> findByStudentIdOrderByIdDesc(Long studentId);

    Optional<WeeklyPlan> findFirstByStudentIdOrderByIdDesc(Long studentId);
}
