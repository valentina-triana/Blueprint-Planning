package com.example.demo.repository;

import com.example.demo.model.Initiative;
import com.example.demo.model.InitiativeVerticalSplit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InitiativeVerticalSplitRepository extends JpaRepository<InitiativeVerticalSplit, Long> {

    List<InitiativeVerticalSplit> findByInitiative(Initiative initiative);
}
