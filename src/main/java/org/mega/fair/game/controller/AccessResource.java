package org.mega.fair.game.controller;

import io.quarkus.security.Authenticated;
import io.smallrye.mutiny.Uni;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import org.mega.fair.game.domain.GameSession;
import org.mega.fair.game.service.GameSessionService;
import org.mega.fair.platform.client.dto.GameAccessRequest;
import org.mega.fair.platform.client.dto.GameAccessResponse;

import java.util.UUID;

@Path("/access")
@Authenticated
public class AccessResource {

  private final GameSessionService sessionService;

  public AccessResource(GameSessionService sessionService) {
    this.sessionService = sessionService;
  }

  @POST
  public Uni<GameAccessResponse> access(GameAccessRequest request) {
    var nonce = uuid();
    return Uni.createFrom().item(GameSession.init(request.gameId(), request.playerId()))
        .call(session -> sessionService.recordInvite(nonce, session))
        .map(session -> new GameAccessResponse(nonce, "http://localhost:8080/game?token=" + session.token()));
  }

  private String uuid() {
    return UUID.randomUUID().toString().replace("-", "");
  }
}
