package com.example.demo.repository;

import com.example.demo.model.CcsOrders;
import com.example.demo.model.Country;
import com.example.demo.model.Vertical;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CcsOrdersRepository extends JpaRepository<CcsOrders, Long> {
    List<CcsOrders> findByCountryAndVertical(Country country, Vertical vertical);
    List<CcsOrders> findByCountry(Country country);
}
