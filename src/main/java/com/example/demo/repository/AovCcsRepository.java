package com.example.demo.repository;

import com.example.demo.model.AovCcs;
import com.example.demo.model.Country;
import com.example.demo.model.Vertical;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AovCcsRepository extends JpaRepository<AovCcs, Long> {
    Optional<AovCcs> findByCountryAndVerticalAndMonthYear(Country country, Vertical vertical, String monthYear);
}
