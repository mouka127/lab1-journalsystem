package se.kth.journal.clinical.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import se.kth.journal.clinical.dto.*;
import se.kth.journal.clinical.service.ClinicalService;

import java.util.List;

@CrossOrigin
@RestController
@RequiredArgsConstructor
@RequestMapping("api")
@Tag(name = "Journal")
public class ClinicalController {
    private final ClinicalService clinicalService;

    @PostMapping("/encounters/new")
    @Operation(summary = "Skapa en träff")
    public ResponseEntity<Integer> createEncounter(@RequestBody CreateEncounterDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(clinicalService.createEncounter(dto));
    }

    @GetMapping("/encounters/all")
    public List<EncounterDTO> allEncounters() {
        return clinicalService.getAllEncounters();
    }

    @GetMapping("/encounters/{id}")
    public EncounterDTO getEncounterById(@PathVariable int id) {
        return clinicalService.getEncounterById(id);
    }

    @PostMapping("/observations/new")
    @Operation(summary = "Skriv en observation på en träff")
    public ResponseEntity<Integer> createObservation(@RequestBody CreateObservationDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(clinicalService.createObservation(dto));
    }

    @GetMapping("/observations/{id}")
    public ObservationDTO getObservationById(@PathVariable int id) {
        return clinicalService.getObservationById(id);
    }

    @PostMapping("/conditions/new")
    @Operation(summary = "Fastställ en diagnos")
    public ResponseEntity<Integer> createCondition(@RequestBody CreateConditionDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(clinicalService.createCondition(dto));
    }

    @GetMapping("/conditions/all")
    public List<ConditionDTO> allConditions() {
        return clinicalService.getAllConditions();
    }

    @GetMapping("/conditions/{id}")
    public ConditionDTO getConditionById(@PathVariable int id) {
        return clinicalService.getConditionById(id);
    }

    @GetMapping("/patients/{id}/encounters")
    public List<EncounterDTO> encountersForPatient(@PathVariable int id) {
        return clinicalService.getEncountersByPatient(id);
    }

    @GetMapping("/patients/{id}/conditions")
    public List<ConditionDTO> conditionsForPatient(@PathVariable int id) {
        return clinicalService.getConditionsByPatient(id);
    }

    @GetMapping("/patients/{id}/journal")
    @Operation(summary = "Hämta patientens journal")
    public JournalViewDTO journal(@PathVariable int id) {
        return clinicalService.journal(id);
    }
}