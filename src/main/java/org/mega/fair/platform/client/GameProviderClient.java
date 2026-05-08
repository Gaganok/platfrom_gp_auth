package org.mega.fair.platform.client;

import io.smallrye.mutiny.Uni;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;
import org.mega.fair.platform.client.dto.GameAccessRequest;
import org.mega.fair.platform.client.dto.GameAccessResponse;

@Path("/access")
@RegisterRestClient(configKey = "game-provider")
public interface GameProviderClient {

  @POST
  Uni<GameAccessResponse> getGameAccess(@HeaderParam("Authorization") String authHeader, GameAccessRequest request);
}
