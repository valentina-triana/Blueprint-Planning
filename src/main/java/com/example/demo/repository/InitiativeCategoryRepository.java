package com.example.demo.repository;

import com.example.demo.model.InitiativeCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface InitiativeCategoryRepository extends JpaRepository<InitiativeCategory, Long> {
    Optional<InitiativeCategory> findByName(String name);
}
