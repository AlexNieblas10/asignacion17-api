/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/WebServices/GenericResource.java to edit this template
 */
package org.itson.api_matchmaker_galindocarlos.API;

import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.logging.Logger;
import org.itson.api_matchmaker_galindocarlos.DTOS.ProfileDTO;
import org.itson.api_matchmaker_galindocarlos.repos.ProfileRepo;

/**
 * REST Web Service
 *
 * @author Usuario
 */
@Path("perfiles")
@RequestScoped
public class PerfilesResource {

    @Context
    private UriInfo context;
    private static final Logger logger = Logger.getLogger(PerfilesResource.class.getName());
    private ProfileRepo profileRepo = new ProfileRepo();
    
    /**
     * Creates a new instance of PerfilesResource
     */
    public PerfilesResource() {
    }

    /**
     * Busca un perfil que coincida con los criterios de matchmaking
     * @param genero Género del perfil buscado
     * @param pais País del perfil buscado
     * @param edad Edad del perfil buscado
     * @return Response con el perfil encontrado o mensaje de error
     */
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getJSON(
            @QueryParam("genero") String genero,
            @QueryParam("pais") String pais,
            @QueryParam("edad") Integer edad) {

        logger.info("Matchmaking request - genero: " + genero + ", pais: " + pais + ", edad: " + edad);

        try {
            // Validar parámetros requeridos
            if(genero == null || genero.isEmpty()) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("{\"error\": \"genero query parameter is required\"}")
                        .build();
            }
            if(pais == null || pais.isEmpty()) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("{\"error\": \"pais query parameter is required\"}")
                        .build();
            }
            if(edad == null || edad <= 0) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("{\"error\": \"edad query parameter is required and must be > 0\"}")
                        .build();
            }

            // Buscar perfil que coincida con los criterios
            ProfileDTO matchedProfile = profileRepo.findMatchingProfile(genero, pais, edad);

            if(matchedProfile == null) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity("{\"message\": \"No matching profile found\"}")
                        .build();
            }

            return Response.ok(matchedProfile).build();

        } catch (Exception e) {
            logger.severe("Error finding match: " + e.getMessage());
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\": \"Internal server error\"}")
                    .build();
        }
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response postJSON(ProfileDTO content) {
        logger.info("Creating profile: " + content.toString());

        try {
            // Validar campos requeridos antes de llamar al repositorio
            if(content.getNombre() == null || content.getNombre().isEmpty()) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("{\"error\": \"nombre is required\"}")
                        .build();
            }
            if(content.getFechaNacimiento() == null) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("{\"error\": \"fechaNacimiento is required\"}")
                        .build();
            }
            if(content.getGenero() == null || content.getGenero().isEmpty()) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("{\"error\": \"genero is required\"}")
                        .build();
            }
            if(content.getPais() == null || content.getPais().isEmpty()) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("{\"error\": \"pais is required\"}")
                        .build();
            }
            if(content.getEdad() <= 0) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("{\"error\": \"edad must be greater than 0\"}")
                        .build();
            }

            profileRepo.createProfile(content);

            return Response.status(Response.Status.CREATED)
                    .entity("{\"message\": \"Profile created successfully\"}")
                    .build();

        } catch (Exception e) {
            logger.severe("Error creating profile: " + e.getMessage());
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\": \"Internal server error\"}")
                    .build();
        }
    }
}
