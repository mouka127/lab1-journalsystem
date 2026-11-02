package se.kth.journal.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import se.kth.journal.dto.CreateConditionDTO;
import se.kth.journal.dto.CreateEncounterDTO;
import se.kth.journal.dto.CreateObservationDTO;
import se.kth.journal.service.PractitionerService;

@CrossOrigin
@RestController
@RequiredArgsConstructor
@RequestMapping("api")
public class PractitionerController {
    private final PractitionerService practitionerService;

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
}
