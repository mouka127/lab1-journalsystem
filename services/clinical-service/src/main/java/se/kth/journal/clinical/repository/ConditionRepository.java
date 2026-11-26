package se.kth.journal.clinical.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import se.kth.journal.clinical.entity.Condition;

import java.util.List;

public interface ConditionRepository extends JpaRepository<Condition, Integer> {
    List<Condition> findByPatientId(int patientId);
}
