package se.kth.journal.clinical.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class EncounterDTO {
    private int id;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime dateTime;

    private String location;
    private String organization;
    private String practitionerName;
    private String patientName;
    private int patientId;
    private int practitionerId;
    private List<ObservationDTO> observations = new ArrayList<>();
}
