package com.app.book.resource;

import java.util.Map;
import java.util.Optional;
import java.util.Set;

import com.app.book.model.LoginRequest;
import com.app.book.model.User;
import com.app.book.service.TokenService;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/auth")
@ApplicationScoped
public class AuthResource {
	
    private final TokenService tokenService;
    
    private static final String ADMIN = "admin";

    // Mock Database
    private static final Map<String, User> userDb = Map.of(
    		ADMIN, new User(ADMIN, "pass123", Set.of(ADMIN)),
    		"guest", new User("guest", "pass456", Set.of("user"))
    );
    
    @Inject
    public AuthResource(TokenService tokenService) {
    	this.tokenService = tokenService;
    }

    @POST
    @Path("/login")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response login(LoginRequest request) {
        var user = userDb.get(request.username());
        if (Optional.ofNullable(user).map(User::password).filter(pass -> pass.equals(request.password()))
                .isPresent()) {
            var token = tokenService.generateToken(user);
            return Response.ok(Map.of("access_token", token)).build();
        }
        return Response.status(Response.Status.UNAUTHORIZED).build();
    }
}
