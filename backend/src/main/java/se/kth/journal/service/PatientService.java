package se.kth.journal.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import se.kth.journal.dto.ConditionDTO;
import se.kth.journal.dto.EncounterDTO;
import se.kth.journal.dto.PatientDTO;
import se.kth.journal.entity.Condition;
import se.kth.journal.entity.Encounter;
import se.kth.journal.entity.Patient;
import se.kth.journal.repository.ConditionRepository;
import se.kth.journal.repository.EncounterRepository;
import se.kth.journal.repository.ObservationRepository;
import se.kth.journal.repository.PatientRepository;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PatientService {
    private final PatientRepository patientRepository;
    private final ConditionRepository conditionRepository;
    private final ObservationRepository observationRepository;
    private final EncounterRepository encounterRepository;

    public List<PatientDTO> getAllPatients(){
        List<Patient> patients = patientRepository.findAll();
        if (patients.isEmpty()){
            return new ArrayList<>();
        }
        List<PatientDTO> dtos = new ArrayList<>();
        for (Patient patient:patients){
            PatientDTO dto = Mapper.fromPatientToDTO(patient);
            dtos.add(dto);
        }
        return dtos;
    }

    public PatientDTO getPatientById(int id){
        Patient patient = patientRepository.findById(id).orElse(null);
        if (patient == null){
            throw new IllegalArgumentException("Not found");
        }
        return Mapper.fromPatientToDTO(patient);
    }

    public List<EncounterDTO> getEncountersByPatient(int id){
        Encounter encounter = encounterRepository.findById(id).orElse(null);
        if (encounter == null){
            throw new IllegalArgumentException("Not found");
        }
        return Mapper.fromEncounterToDTO(encounter);
    }

    public List<ConditionDTO> getConditionsByPatient(int id){
        Condition condition = conditionRepository.findById(id).orElse(null);
        if (condition == null){
            throw new IllegalArgumentException("Not found");
        }
        return Mapper.fromConditionToDTO(condition);
    }
}
