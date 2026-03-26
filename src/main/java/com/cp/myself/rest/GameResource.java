package com.cp.myself.rest;

import com.cp.myself.agent.BoardGameAgent;
import com.cp.myself.service.IngestionService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.jboss.resteasy.reactive.RestForm;
import org.jboss.resteasy.reactive.multipart.FileUpload; // Make sure to import this specific one

@Path("/game")
public class GameResource {

    @Inject
    IngestionService ingestionService;

    @Inject
    BoardGameAgent agent;

    @POST
    @Path("/upload")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    public String uploadRules(@RestForm("file") FileUpload fileUpload) {
        // Validation check
        if (fileUpload == null || fileUpload.uploadedFile() == null) {
            throw new BadRequestException("File is required");
        }

        // Quarkus has already saved the stream to a temp file for us.
        // We just pass that Path to our service.
        ingestionService.ingest(fileUpload.uploadedFile());
        
        return "Rules uploaded and indexed successfully!";
    }

    @GET
    @Path("/ask")
    @Produces(MediaType.TEXT_PLAIN)
    public String ask(@QueryParam("q") String question) {
        return agent.ask(question);
    }

    @GET
    @Path("/how-to-play")
    @Produces(MediaType.TEXT_PLAIN)
    public String howToPlay() {
        return agent.ask("Can you give me a quick 'how to play' guide?");
    }
}