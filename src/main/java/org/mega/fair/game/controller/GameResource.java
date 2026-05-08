package org.mega.fair.game.controller;

import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import io.quarkus.security.Authenticated;
import io.quarkus.security.identity.SecurityIdentity;
import io.smallrye.mutiny.Uni;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.mega.fair.game.service.GameSessionService;

import java.util.Map;

@Path("/game")
@Authenticated
public class GameResource {

  private final GameSessionService sessionService;
  private final SecurityIdentity securityIdentity;
  private final Map<String, Template> gamePages;

  public GameResource(GameSessionService sessionService,
                      SecurityIdentity securityIdentity,
                      @Location("game/bonanza.qute.html") Template bonanza,
                      @Location("game/atlantis.qute.html") Template atlantis,
                      @Location("game/frogsters.qute.html") Template frogster) {
    this.sessionService = sessionService;
    this.securityIdentity = securityIdentity;
    this.gamePages = Map.of(
        "bonanza_id", bonanza,
        "atlantis_id", atlantis,
        "frogster_id", frogster);
  }

  @GET
  @Produces(MediaType.TEXT_HTML)
  public Uni<String> game() {
    return sessionService.findSessionBy(securityIdentity.getPrincipal().getName())
        .map(session -> gamePages.get(session.gameId())
            .data("playerId", session.playerId())
            .renderAsync())
        .flatMap(temp -> Uni.createFrom().completionStage(temp));
  }
}
