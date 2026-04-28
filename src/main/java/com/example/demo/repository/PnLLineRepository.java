package com.example.demo.repository;

import com.example.demo.model.PnLLine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PnLLineRepository extends JpaRepository<PnLLine, Long> {
    Optional<PnLLine> findByName(String name);
}
