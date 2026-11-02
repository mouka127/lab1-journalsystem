package se.kth.journal.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import se.kth.journal.entity.Condition;

public interface ConditionRepository extends JpaRepository<Condition, Integer> {
}
