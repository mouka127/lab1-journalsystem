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

import javax.xml.stream.events.EndDocument;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class PatientService {
    private final PatientRepository patientRepository;
    private final ConditionRepository conditionRepository;
    private final EncounterRepository encounterRepository;

    public List<PatientDTO> getAllPatients(){
        List<PatientDTO> dtos = new ArrayList<>();
        for (Patient patient: patientRepository.findAll()){
            dtos.add(Mapper.fromPatientToDTO(patient));
        }
        return dtos;
    }

    public PatientDTO getPatientById(int id){
        Patient patient = patientRepository.findById(id).orElse(null);

        List<Condition> conditions = conditionRepository.findByPatient_Id(id);
        List<Encounter> encounters = encounterRepository.findByPatient_IdOrderByDateTimeDesc(id);

        return Mapper.fromPatientToDTO(patient, conditions, encounters);
    }

    public List<EncounterDTO> getEncountersByPatient(int id){
        if (!patientRepository.existsById(id)){
            throw new NoSuchElementException("Patient finns int");
        }
        List<EncounterDTO> dtos = new ArrayList<>();
        for (Encounter encounter: encounterRepository.findByPatient_IdOrderByDateTimeDesc(id)){
            dtos.add(Mapper.fromEncounterToDTO(encounter));
        }
        return dtos;
    }

    public List<ConditionDTO> getConditionsByPatient(int id){
        if (!patientRepository.existsById(id)){
            throw new NoSuchElementException("Patient finns inte");
        }
        List<ConditionDTO> dtos = new ArrayList<>();
        for (Condition condition : conditionRepository.findByPatient_Id(id)){
            dtos.add(Mapper.fromConditionToDTO(condition));
        }
        return dtos;
    }
}
