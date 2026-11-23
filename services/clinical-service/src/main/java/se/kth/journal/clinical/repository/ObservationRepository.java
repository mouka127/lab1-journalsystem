package se.kth.journal.clinical.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import se.kth.journal.clinical.entity.Observation;

import java.util.List;

public interface ObservationRepository extends JpaRepository<Observation, Integer> {
    List<Observation> findByEncounter_Id(int encounterId);
}
