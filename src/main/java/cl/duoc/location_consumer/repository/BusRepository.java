package cl.duoc.location_consumer.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import cl.duoc.location_consumer.model.Bus;

@Repository
public interface BusRepository extends JpaRepository<Bus, Long> {
}