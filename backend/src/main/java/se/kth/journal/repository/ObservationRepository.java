package se.kth.journal.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import se.kth.journal.entity.Observation;

import java.util.List;

public interface ObservationRepository extends JpaRepository<Observation, Integer> {
    List<Observation> findByPatient_Id(int patientId);
}
