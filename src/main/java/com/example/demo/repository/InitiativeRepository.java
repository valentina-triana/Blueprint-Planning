package com.example.demo.repository;

import com.example.demo.model.Country;
import com.example.demo.model.Initiative;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InitiativeRepository extends JpaRepository<Initiative, Long> {
    List<Initiative> findByCountry(Country country);
}
