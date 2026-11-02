package se.kth.journal.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import se.kth.journal.entity.Observation;

public interface ObservationRepository extends JpaRepository<Observation, Integer> {
}
