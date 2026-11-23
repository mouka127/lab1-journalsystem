package se.kth.journal.user.web;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import se.kth.journal.user.dto.PatientDTO;
import se.kth.journal.user.dto.PractitionerDTO;
import se.kth.journal.user.dto.UserDTO;
import se.kth.journal.user.service.PatientQueryService;
import se.kth.journal.user.service.UserService;

/**
 * Intern katalog som de andra tjänsterna använder för att slå upp namn och roller.
 * Patientuppslaget här tar inte med journaldata, så anropet inte beror på clinical-service.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("api/directory")
public class DirectoryController {
    private final PatientQueryService patientQueryService;
    private final UserService userService;

    @GetMapping("/patients/{id}")
    public PatientDTO patient(@PathVariable int id) {
        return patientQueryService.getPatientIdentity(id);
    }

    @GetMapping("/practitioners/{id}")
    public PractitionerDTO practitioner(@PathVariable int id) {
        return patientQueryService.getPractitionerById(id);
    }

    @GetMapping("/users/{id}")
    public UserDTO user(@PathVariable int id) {
        return userService.findUserById(id);
    }
}
