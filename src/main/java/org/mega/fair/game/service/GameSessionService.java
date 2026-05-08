package org.mega.fair.game.service;

import io.smallrye.mutiny.Uni;
import org.mega.fair.game.domain.GameSession;

public interface GameSessionService {
  Uni<Void> recordInvite(String nonce, GameSession session);

  Uni<GameSession> useInvite(String nonce, String token);

  Uni<Void> recordSession(String playerId, GameSession session);

  Uni<GameSession> findSessionBy(String playerId);
}
