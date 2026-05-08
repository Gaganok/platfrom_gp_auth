package org.mega.fair.game.configuration;

import io.quarkus.security.identity.IdentityProviderManager;
import io.quarkus.security.identity.SecurityIdentity;
import io.quarkus.security.runtime.QuarkusSecurityIdentity;
import io.quarkus.vertx.http.runtime.security.ChallengeData;
import io.quarkus.vertx.http.runtime.security.HttpAuthenticationMechanism;
import io.smallrye.mutiny.Uni;
import io.vertx.ext.web.RoutingContext;
import jakarta.enterprise.context.ApplicationScoped;
import org.mega.fair.game.domain.GameSession;
import org.mega.fair.game.service.GameSessionService;

@ApplicationScoped
public class GameAuthMechanism implements HttpAuthenticationMechanism {

  private final GameSessionService sessionService;

  public GameAuthMechanism(GameSessionService sessionService) {
    this.sessionService = sessionService;
  }

  @Override
  public Uni<SecurityIdentity> authenticate(RoutingContext context, IdentityProviderManager identityProviderManager) {
    if (!context.request().path().startsWith("/game")) {
      return Uni.createFrom().nullItem();
    }

    var param = context.request().getParam("token");
    var cookie = context.request().getCookie("provider-nonce");

    if (cookie == null || param == null) {
      return Uni.createFrom().nullItem();
    }

    return sessionService.useInvite(cookie.getValue(), param)
        .call(session -> sessionService.recordSession(session.playerId(), session))
        .map(GameAuthMechanism::toIdentity)
        .onFailure().recoverWithUni(__ -> Uni.createFrom().nullItem());
  }

  @Override
  public Uni<ChallengeData> getChallenge(RoutingContext context) {
    return Uni.createFrom().nullItem();
  }

  private static SecurityIdentity toIdentity(GameSession gameSession) {
    return new QuarkusSecurityIdentity.Builder()
        .setPrincipal(gameSession::playerId)
        .build();
  }
}
