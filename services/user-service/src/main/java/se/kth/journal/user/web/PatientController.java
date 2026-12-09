package se.kth.journal.user.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import se.kth.journal.user.dto.PatientDTO;
import se.kth.journal.user.service.PatientQueryService;

import java.util.List;

@CrossOrigin
@RestController
@RequiredArgsConstructor
@RequestMapping("api/patients")
@Tag(name = "Patienter")
public class PatientController {
    private final PatientQueryService patientQueryService;

    @GetMapping("/all")
    @Operation(summary = "Lista alla patienter")
    public ResponseEntity<List<PatientDTO>> getAllPatients() {
        return ResponseEntity.ok(patientQueryService.getAllPatients());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Hämta en patient")
    public ResponseEntity<PatientDTO> getPatientById(@PathVariable int id) {
        return ResponseEntity.ok(patientQueryService.getPatientById(id));
    }
}