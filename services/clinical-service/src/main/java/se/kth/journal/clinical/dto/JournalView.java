package se.kth.journal.clinical.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class JournalView {
    private List<ConditionDTO> conditions = new ArrayList<>();
    private List<EncounterDTO> encounters = new ArrayList<>();
}
