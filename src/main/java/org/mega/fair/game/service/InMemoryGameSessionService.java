package org.mega.fair.game.service;

import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.WebApplicationException;
import org.mega.fair.game.domain.GameSession;

import java.util.HashMap;
import java.util.Map;

import static java.util.Optional.ofNullable;

@ApplicationScoped
public class InMemoryGameSessionService implements GameSessionService {

  private final Map<String, GameSession> sessionInvite;
  private final Map<String, GameSession> sessions;

  public InMemoryGameSessionService() {
    this.sessionInvite = new HashMap<>();
    this.sessions = new HashMap<>();
  }

  @Override
  public Uni<Void> recordInvite(String nonce, GameSession session) {
    this.sessionInvite.put(nonce, session);
    return Uni.createFrom().voidItem();
  }

  @Override
  public Uni<GameSession> useInvite(String nonce, String token) {
    return ofNullable(this.sessionInvite.remove(nonce))
        .filter(session -> session.token().equals(token))
        .map(Uni.createFrom()::item)
        .orElseGet(() -> Uni.createFrom().failure(new WebApplicationException("No invite found for nonce", 400)));
  }

  @Override
  public Uni<Void> recordSession(String playerId, GameSession session) {
    this.sessions.put(playerId, session);
    return Uni.createFrom().voidItem();
  }

  @Override
  public Uni<GameSession> findSessionBy(String playerId) {
    return ofNullable(this.sessions.get(playerId))
        .map(Uni.createFrom()::item)
        .orElseGet(() -> Uni.createFrom().failure(new WebApplicationException("No session found for player", 401)));
  }
}
