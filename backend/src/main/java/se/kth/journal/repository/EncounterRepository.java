package se.kth.journal.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import se.kth.journal.entity.Encounter;

public interface EncounterRepository extends JpaRepository<Encounter, Integer> {
}
