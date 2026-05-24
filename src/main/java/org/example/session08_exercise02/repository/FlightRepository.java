package org.example.session08_exercise02.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.example.session08_exercise02.model.entity.Flight;

import java.util.Optional;

@Repository
public interface FlightRepository extends JpaRepository<Flight, Long> {
    Optional<Flight> findByFlightNumber(String flightNumber);

    @Query("SELECT (TIMESTAMPDIFF(HOUR, CURRENT_TIMESTAMP, f.departureTime) < 24) FROM Flight f WHERE f.id = :flightId")
    boolean isDepartureWithin24Hours(@Param("flightId") Long flightId);
}