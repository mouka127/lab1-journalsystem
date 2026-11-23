package se.kth.journal.user.web;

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
public class PatientController {
    private final PatientQueryService patientQueryService;

    @GetMapping("/all")
    public ResponseEntity<List<PatientDTO>> getAllPatients() {
        return ResponseEntity.ok(patientQueryService.getAllPatients());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PatientDTO> getPatientById(@PathVariable int id) {
        return ResponseEntity.ok(patientQueryService.getPatientById(id));
    }
}
