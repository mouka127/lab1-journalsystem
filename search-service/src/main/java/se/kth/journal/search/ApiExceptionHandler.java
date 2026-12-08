package se.kth.journal.search;

import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.core.Response;
import org.jboss.resteasy.reactive.ClientWebApplicationException;
import org.jboss.resteasy.reactive.server.ServerExceptionMapper;

import java.util.NoSuchElementException;

public class ApiExceptionHandler {

    @ServerExceptionMapper
    public Response notFound(NoSuchElementException e) {
        return Response.status(Response.Status.NOT_FOUND).build();
    }

    @ServerExceptionMapper
    public Response badRequest(IllegalArgumentException e) {
        return Response.status(Response.Status.BAD_REQUEST).build();
    }

    @ServerExceptionMapper
    public Response upstreamFailed(ClientWebApplicationException e) {
        return Response.status(Response.Status.BAD_GATEWAY).build();
    }

    @ServerExceptionMapper
    public Response upstreamUnreachable(ProcessingException e) {
        return Response.status(Response.Status.BAD_GATEWAY).build();
    }
}
