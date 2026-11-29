package se.kth.journal.user.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import se.kth.journal.user.dto.PatientDTO;
import se.kth.journal.user.dto.PractitionerDTO;
import se.kth.journal.user.entity.Patient;
import se.kth.journal.user.entity.Practitioner;
import se.kth.journal.user.repository.PatientRepository;
import se.kth.journal.user.repository.PractitionerRepository;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PatientQueryService {
    private final PatientRepository patientRepository;
    private final PractitionerRepository practitionerRepository;

    public List<PatientDTO> getAllPatients() {
        List<PatientDTO> dtos = new ArrayList<>();
        for (Patient patient : patientRepository.findAll()) {
            dtos.add(Mapper.fromPatientToDTO(patient));
        }
        return dtos;
    }

    public PatientDTO getPatientById(int id) {
        Patient patient = patientRepository.findById(id).orElseThrow();
        return Mapper.fromPatientToDTO(patient);
    }

    public PractitionerDTO getPractitionerById(int id) {
        Practitioner practitioner = practitionerRepository.findById(id).orElseThrow();
        return Mapper.fromPractitionerToDTO(practitioner);
    }

    public List<PractitionerDTO> getAllPractitioners() {
        List<PractitionerDTO> dtos = new ArrayList<>();
        for (Practitioner practitioner : practitionerRepository.findAll()) {
            dtos.add(Mapper.fromPractitionerToDTO(practitioner));
        }
        return dtos;
    }
}