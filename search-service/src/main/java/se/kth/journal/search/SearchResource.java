package se.kth.journal.search;

import io.smallrye.mutiny.Uni;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import se.kth.journal.search.model.Views.ConditionView;
import se.kth.journal.search.model.Views.EncounterHit;
import se.kth.journal.search.model.Views.EncounterView;
import se.kth.journal.search.model.Views.PatientHit;
import se.kth.journal.search.model.Views.PatientSummary;
import se.kth.journal.search.model.Views.PractitionerSummary;

import java.util.Arrays;
import java.util.List;

@Path("/api/search")
@Produces(MediaType.APPLICATION_JSON)
public class SearchResource {

    @RestClient
    UserApi users;

    @RestClient
    ClinicalApi clinical;

    @GET
    @Path("/patients")
    public Uni<List<PatientHit>> patients(
            @QueryParam("name") String name,
            @QueryParam("condition") String condition,
            @QueryParam("personalNumber") String personalNumber,
            @QueryParam("email") String email,
            @QueryParam("location") String location,
            @QueryParam("q") String freeText
    ) {
        return load().map(data -> SearchLogic.filterPatients(
                data.patients(),
                data.conditions(),
                data.encounters(),
                name,
                condition,
                personalNumber,
                email,
                location,
                freeText
        ));
    }

    @GET
    @Path("/practitioners")
    public Uni<List<PractitionerSummary>> practitioners(@QueryParam("name") String name) {
        return load().map(data -> SearchLogic.filterPractitioners(data.practitioners(), name));
    }

    @GET
    @Path("/practitioners/{id}/patients")
    public Uni<List<PatientHit>> practitionerPatients(@PathParam("id") int id) {
        return load().map(data -> SearchLogic.patientsForPractitioner(
                id,
                data.patients(),
                data.conditions(),
                data.encounters()
        ));
    }

    @GET
    @Path("/practitioners/{id}/encounters")
    public Uni<List<EncounterHit>> practitionerEncounters(
            @PathParam("id") int id,
            @QueryParam("date") String date
    ) {
        return load().map(data -> SearchLogic.encountersOnDay(id, date, data.encounters()));
    }

    private Uni<Catalog> load() {
        return Uni.combine().all()
                .unis(
                        users.patients().map(SearchResource::list),
                        users.practitioners().map(SearchResource::list),
                        clinical.conditions().map(SearchResource::list),
                        clinical.encounters().map(SearchResource::list)
                )
                .with(Catalog::new);
    }

    private static <T> List<T> list(T[] values) {
        if (values == null) {
            return List.of();
        }
        return Arrays.asList(values);
    }

    private record Catalog(
            List<PatientSummary> patients,
            List<PractitionerSummary> practitioners,
            List<ConditionView> conditions,
            List<EncounterView> encounters
    ) {
    }
}
