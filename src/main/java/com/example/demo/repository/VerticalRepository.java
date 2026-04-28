package com.example.demo.repository;

import com.example.demo.model.Vertical;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface VerticalRepository extends JpaRepository<Vertical, Long> {
    Optional<Vertical> findByName(String name);
}
