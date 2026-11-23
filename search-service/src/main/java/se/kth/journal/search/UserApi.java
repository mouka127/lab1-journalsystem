package se.kth.journal.search;

import io.smallrye.mutiny.Uni;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;
import se.kth.journal.search.model.Views.PatientSummary;
import se.kth.journal.search.model.Views.PractitionerSummary;

@RegisterRestClient(configKey = "userapi")
@Path("/api")
public interface UserApi {

    @GET
    @Path("/patients/all")
    Uni<PatientSummary[]> patients();

    @GET
    @Path("/practitioners/all")
    Uni<PractitionerSummary[]> practitioners();
}
