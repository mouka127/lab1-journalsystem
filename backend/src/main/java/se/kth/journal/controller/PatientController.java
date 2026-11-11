package se.kth.journal.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import se.kth.journal.dto.ConditionDTO;
import se.kth.journal.dto.EncounterDTO;
import se.kth.journal.dto.PatientDTO;
import se.kth.journal.service.PatientService;

import java.util.List;
import java.util.NoSuchElementException;

@CrossOrigin
@RestController
@RequiredArgsConstructor
@RequestMapping("api/patients")
public class PatientController {
    private final PatientService patientService;

    @GetMapping("/all")
    public ResponseEntity<List<PatientDTO>> getAllPatients(){
        return ResponseEntity.ok().body(patientService.getAllPatients());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PatientDTO> getPatientById(@PathVariable int id){
        try {
            return ResponseEntity.ok(patientService.getPatientById(id));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/{id}/encounters")
    public ResponseEntity<List<EncounterDTO>> getEncountersByPatient(@PathVariable int id){
        try {
            return ResponseEntity.ok().body(patientService.getEncountersByPatient(id));
        } catch (NoSuchElementException e){
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/{id}/conditions")
    public ResponseEntity<List<ConditionDTO>> getConditionsByPatient(@PathVariable int id){
        try {
            return ResponseEntity.ok().body(patientService.getConditionsByPatient(id));
        } catch (NoSuchElementException e){
            return ResponseEntity.badRequest().build();
        }
    }
}
