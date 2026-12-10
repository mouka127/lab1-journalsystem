package se.kth.journal.search;

import io.smallrye.mutiny.Uni;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import java.util.List;

@Path("api/search")
@Produces(MediaType.APPLICATION_JSON)
@Tag(name = "Sök")
public class SearchResource {

    @Inject
    SearchService searchService;

    @GET
    @Path("patients")
    @Operation(summary = "Sök patienter på namn, diagnos, personnummer, e-post eller plats")
    public Uni<List<PatientHit>> searchPatients(@QueryParam("name") String name,@QueryParam("condition") String condition,@QueryParam("personalNumber") String personalNumber,@QueryParam("email") String email,@QueryParam("location") String location,@QueryParam("q") String q) {
        return searchService.searchPatients(name, condition, personalNumber, email, location, q);
    }

    @GET
    @Path("practitioners")
    public Uni<List<PractitionerSummary>> searchPractitioners(@QueryParam("name") String name) {
        return searchService.searchPractitioners(name);
    }

    @GET
    @Path("practitioners/{practitionerId}/patients")
    @Operation(summary = "Patienter kopplade till en läkare")
    public Uni<List<PatientHit>> patientsForPractitioner(@PathParam("practitionerId") int practitionerId) {
        return searchService.patientsForPractitioner(practitionerId);
    }

    @GET
    @Path("practitioners/{practitionerId}/encounters")
    @Operation(summary = "En läkares träffar under en dag")
    public Uni<List<EncounterHit>> encountersOnDay(@PathParam("practitionerId") int practitionerId,
                                              @QueryParam("date") String date) {
        return searchService.encountersOnDay(practitionerId, date);
    }
}
