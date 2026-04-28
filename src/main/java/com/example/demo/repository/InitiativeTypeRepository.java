package com.example.demo.repository;

import com.example.demo.model.InitiativeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface InitiativeTypeRepository extends JpaRepository<InitiativeType, Long> {
    Optional<InitiativeType> findByName(String name);
}
