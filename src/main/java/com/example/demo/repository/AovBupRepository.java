package com.example.demo.repository;

import com.example.demo.model.AovBup;
import com.example.demo.model.Country;
import com.example.demo.model.Vertical;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AovBupRepository extends JpaRepository<AovBup, Long> {
    Optional<AovBup> findByCountryAndVerticalAndMonthYear(Country country, Vertical vertical, String monthYear);
}
