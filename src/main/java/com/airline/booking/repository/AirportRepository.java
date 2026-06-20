package com.airline.booking.repository;

import com.airline.booking.model.Airport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

@Repository
public interface AirportRepository extends JpaRepository<Airport, Long> {
    Optional<Airport> findByCode(String code);

    List<Airport> findByCityIgnoreCase(String city);
    List<Airport> findByNameContainingIgnoreCase(String name);
    List<Airport> findByCountryIgnoreCase(String country);
    
    @Query("SELECT a FROM Airport a WHERE LOWER(a.code) LIKE LOWER(CONCAT('%', :query, '%')) " +
           "OR LOWER(a.city) LIKE LOWER(CONCAT('%', :query, '%')) " +
           "OR LOWER(a.name) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<Airport> searchByKeyword(@Param("query") String query);
}
