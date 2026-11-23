package se.kth.journal.user.dto;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class JournalView {
    private List<JsonNode> conditions = new ArrayList<>();
    private List<JsonNode> encounters = new ArrayList<>();
}
