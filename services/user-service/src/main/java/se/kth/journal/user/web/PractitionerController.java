package se.kth.journal.user.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Personal")
public class PractitionerController {
    private final PatientQueryService patientQueryService;

    @GetMapping("/all")
    @Operation(summary = "Lista läkare och övrig personal")
    public ResponseEntity<List<PractitionerDTO>> getAllPractitioners() {
        return ResponseEntity.ok(patientQueryService.getAllPractitioners());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Hämta en medarbetare")
    public ResponseEntity<PractitionerDTO> getPractitionerById(@PathVariable int id) {
        return ResponseEntity.ok(patientQueryService.getPractitionerById(id));
    }
}