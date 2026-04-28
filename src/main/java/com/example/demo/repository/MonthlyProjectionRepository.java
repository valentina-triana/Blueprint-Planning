package com.example.demo.repository;

import com.example.demo.model.Initiative;
import com.example.demo.model.MonthlyProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MonthlyProjectionRepository extends JpaRepository<MonthlyProjection, Long> {

    List<MonthlyProjection> findByInitiative(Initiative initiative);

    List<MonthlyProjection> findByInitiativeIn(List<Initiative> initiatives);
}
