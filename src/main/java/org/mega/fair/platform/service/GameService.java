package org.mega.fair.platform.service;

import io.smallrye.mutiny.Uni;
import org.mega.fair.platform.domain.GameAccess;

public interface GameService {
  Uni<GameAccess> getGameAccess(String gameId, String playerId);
}
