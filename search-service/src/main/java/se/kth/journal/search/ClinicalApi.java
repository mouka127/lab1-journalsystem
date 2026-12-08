package se.kth.journal.search;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import java.util.List;

@Path("api")
@RegisterRestClient(configKey = "clinicalapi")
public interface ClinicalApi {

    @GET
    @Path("conditions/all")
    List<ClinicalCondition> allConditions();

    @GET
    @Path("encounters/all")
    List<ClinicalEncounter> allEncounters();
}
