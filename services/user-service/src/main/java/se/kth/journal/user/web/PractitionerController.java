package se.kth.journal.user.web;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import se.kth.journal.user.dto.PractitionerDTO;
import se.kth.journal.user.service.PatientQueryService;

import java.util.List;

@CrossOrigin
@RestController
@RequiredArgsConstructor
@RequestMapping("api/practitioners")
public class PractitionerController {
    private final PatientQueryService patientQueryService;

    @GetMapping("/all")
    public ResponseEntity<List<PractitionerDTO>> getAllPractitioners() {
        return ResponseEntity.ok(patientQueryService.getAllPractitioners());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PractitionerDTO> getPractitionerById(@PathVariable int id) {
        return ResponseEntity.ok(patientQueryService.getPractitionerById(id));
    }
}
