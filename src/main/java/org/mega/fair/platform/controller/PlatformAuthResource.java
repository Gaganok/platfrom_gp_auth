package org.mega.fair.platform.controller;

import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import io.smallrye.mutiny.Uni;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.NewCookie;
import jakarta.ws.rs.core.Response;
import org.mega.fair.platform.service.AuthService;

import static jakarta.ws.rs.core.NewCookie.SameSite.STRICT;

@Path("/sign")
public class PlatformAuthResource {

  private final Template login;
  private final AuthService authService;

  public PlatformAuthResource(Template login, AuthService authService) {
    this.login = login;
    this.authService = authService;
  }

  @POST
  public Uni<Response> sign(SignRequest request) {
    return Uni.createFrom().item(authService.signIn(request.email, request.password))
        .map(token -> Response.ok().cookie(jwtCookie(token)).build());
  }

  @GET
  @Produces(MediaType.TEXT_HTML)
  public TemplateInstance get(@QueryParam("name") String name) {
    return login.data("name", name);
  }

  private static NewCookie jwtCookie(String token) {
    return new NewCookie.Builder("platform_token")
        .value(token)
        .path("/")
        .maxAge(8 * 3600)
        .secure(true)
        .httpOnly(true)
        .sameSite(STRICT)
        .build();
  }

  public record SignRequest(String email, String password) {
  }
}
