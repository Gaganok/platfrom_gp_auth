package org.mega.fair.platform.service;

import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.mega.fair.platform.client.GameProviderClient;
import org.mega.fair.platform.client.dto.GameAccessRequest;
import org.mega.fair.platform.domain.GameAccess;

@ApplicationScoped
public class MockGameService implements GameService {

  private final String providerAuthToken;
  private final GameProviderClient gameProviderClient;

  public MockGameService(@ConfigProperty(name = "megafair.game.provider.token") String providerAuthToken,
                         @RestClient GameProviderClient gameProviderClient) {
    this.providerAuthToken = providerAuthToken;
    this.gameProviderClient = gameProviderClient;
  }

  @Override
  public Uni<GameAccess> getGameAccess(String gameId, String playerId) {
    return gameProviderClient.getGameAccess("Bearer " + providerAuthToken, new GameAccessRequest(gameId, playerId))
        .map(response -> new GameAccess(gameId, response.nonce(), response.url()));
  }
}
