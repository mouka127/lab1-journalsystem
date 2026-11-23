package se.kth.journal.search;

import io.smallrye.mutiny.Uni;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;
import se.kth.journal.search.model.Views.ConditionView;
import se.kth.journal.search.model.Views.EncounterView;

@RegisterRestClient(configKey = "clinicalapi")
@Path("/api")
public interface ClinicalApi {

    @GET
    @Path("/conditions/all")
    Uni<ConditionView[]> conditions();

    @GET
    @Path("/encounters/all")
    Uni<EncounterView[]> encounters();
}
