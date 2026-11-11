package se.kth.journal.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import se.kth.journal.dto.*;
import se.kth.journal.entity.Encounter;
import se.kth.journal.entity.Observation;
import se.kth.journal.entity.Practitioner;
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

    @GetMapping("/encounters/{id}")
    public ResponseEntity<EncounterDTO> getEncounterById(@PathVariable int id){
        try {
            return ResponseEntity.ok().body(practitionerService.getEncounterById(id));
        } catch (NoSuchElementException e){
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/observations/new")
    public ResponseEntity<Integer> createObservation(@RequestBody CreateObservationDTO dto){
        return ResponseEntity.status(HttpStatus.CREATED).body(practitionerService.createObservation(dto));
    }

    @GetMapping("/observations/{id}")
    public ResponseEntity<ObservationDTO> getObservationById(@PathVariable int id){
        try {
            return ResponseEntity.ok().body(practitionerService.getObservationById(id));
        } catch (NoSuchElementException e){
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/conditions/new")
    public ResponseEntity<Integer> createCondition(@RequestBody CreateConditionDTO dto){
        return ResponseEntity.status(HttpStatus.CREATED).body(practitionerService.createCondition(dto));
    }

    @GetMapping("/conditions/{id}")
    public ResponseEntity<ConditionDTO> getConditionById(@PathVariable int id){
        try {
            return ResponseEntity.ok().body(practitionerService.getConditionById(id));
        } catch (NoSuchElementException e){
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/practitioners/{id}")
    public ResponseEntity<PractitionerDTO> getPractitionerById(@PathVariable int id){
        try {
            return ResponseEntity.ok().body(practitionerService.getPractitionerById(id));
        } catch (IllegalArgumentException e){
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/practitioners/all")
    public ResponseEntity<List<PractitionerDTO>> getAllPractitioners(){
        return ResponseEntity.ok(practitionerService.getAllPractitioners());
    }
}
