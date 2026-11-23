package se.kth.journal.clinical.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import se.kth.journal.clinical.entity.Encounter;

import java.util.List;

public interface EncounterRepository extends JpaRepository<Encounter, Integer> {
    List<Encounter> findByPatientIdOrderByDateTimeDesc(int patientId);
}
