package se.kth.journal.search;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

import java.util.List;

@Path("api/search")
@Produces(MediaType.APPLICATION_JSON)
public class SearchResource {

    @Inject
    SearchService searchService;

    @GET
    @Path("patients")
    public List<PatientHit> searchPatients(@QueryParam("name") String name,
                                           @QueryParam("condition") String condition,
                                           @QueryParam("personalNumber") String personalNumber,
                                           @QueryParam("email") String email,
                                           @QueryParam("location") String location,
                                           @QueryParam("q") String q) {
        return searchService.searchPatients(name, condition, personalNumber, email, location, q);
    }

    @GET
    @Path("practitioners")
    public List<PractitionerSummary> searchPractitioners(@QueryParam("name") String name) {
        return searchService.searchPractitioners(name);
    }

    @GET
    @Path("practitioners/{practitionerId}/patients")
    public List<PatientHit> patientsForPractitioner(@PathParam("practitionerId") int practitionerId) {
        return searchService.patientsForPractitioner(practitionerId);
    }

    @GET
    @Path("practitioners/{practitionerId}/encounters")
    public List<EncounterHit> encountersOnDay(@PathParam("practitionerId") int practitionerId,
                                              @QueryParam("date") String date) {
        return searchService.encountersOnDay(practitionerId, date);
    }
}
