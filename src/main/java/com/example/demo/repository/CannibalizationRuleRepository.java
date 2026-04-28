package com.example.demo.repository;

import com.example.demo.model.CannibalizationRule;
import com.example.demo.model.Country;
import com.example.demo.model.Metric;
import com.example.demo.model.Vertical;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CannibalizationRuleRepository extends JpaRepository<CannibalizationRule, Long> {

    Optional<CannibalizationRule> findByCountryAndVerticalAndMetric(Country country, Vertical vertical, Metric metric);

    List<CannibalizationRule> findByCountryAndMetric(Country country, Metric metric);
}
