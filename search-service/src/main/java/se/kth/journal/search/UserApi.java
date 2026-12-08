package se.kth.journal.search;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import java.util.List;

@Path("api")
@RegisterRestClient(configKey = "userapi")
public interface UserApi {

    @GET
    @Path("patients/all")
    List<PatientSummary> allPatients();

    @GET
    @Path("practitioners/all")
    List<PractitionerSummary> allPractitioners();
}
