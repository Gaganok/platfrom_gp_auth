package org.mega.fair.game.domain;

import java.time.OffsetDateTime;
import java.util.UUID;

public record GameSession(String gameId, String token, String playerId, OffsetDateTime createdAt) {

  public static GameSession init(String gameId, String playerId) {
    return new GameSession(gameId, UUID.randomUUID().toString(), playerId, OffsetDateTime.now());
  }
}
