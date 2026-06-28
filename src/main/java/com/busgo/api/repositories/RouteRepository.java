package com.busgo.api.repositories;

import com.busgo.api.models.Route;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RouteRepository extends JpaRepository<Route, Long> {
    Optional<Route> findBySourceAndDestination(String source, String destination);
    boolean existsBySourceAndDestination(String source, String destination);
    List<Route> findBySourceContainingIgnoreCase(String source);
    List<Route> findByDestinationContainingIgnoreCase(String destination);
}
