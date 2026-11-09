package se.kth.journal.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import se.kth.journal.dto.*;
import se.kth.journal.service.PractitionerService;
import se.kth.journal.service.UserService;

import java.util.List;
import java.util.NoSuchElementException;

@CrossOrigin
@RestController
@RequiredArgsConstructor
@RequestMapping("api")
public class PractitionerController {
    private final PractitionerService practitionerService;
    private final UserService userService;

    @PostMapping("/encounters/new")
    public ResponseEntity<Integer> createEncounter(@RequestBody CreateEncounterDTO dto){
        return ResponseEntity.status(HttpStatus.CREATED).body(practitionerService.createEncounter(dto));
    }

    @PostMapping("/observations/new")
    public ResponseEntity<Integer> createObservation(@RequestBody CreateObservationDTO dto){
        return ResponseEntity.status(HttpStatus.CREATED).body(practitionerService.createObservation(dto));
    }

    @PostMapping("/conditions/new")
    public ResponseEntity<Integer> createCondition(@RequestBody CreateConditionDTO dto){
        return ResponseEntity.status(HttpStatus.CREATED).body(practitionerService.createCondition(dto));
    }

    @GetMapping("/practitioners/all")
    public ResponseEntity<List<PractitionerDTO>> getAllPractitioners(){
        return ResponseEntity.ok(practitionerService.getAllPractitioners());
    }

    @GetMapping("/patients/{id}")
    public ResponseEntity<PatientInfoDTO> getPatient(@PathVariable int id){
        try {
            return ResponseEntity.ok(userService.getPatientInfo(id));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
