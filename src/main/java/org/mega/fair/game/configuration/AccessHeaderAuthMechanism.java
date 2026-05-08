package org.mega.fair.game.configuration;

import io.quarkus.security.identity.IdentityProviderManager;
import io.quarkus.security.identity.SecurityIdentity;
import io.quarkus.security.runtime.QuarkusSecurityIdentity;
import io.quarkus.vertx.http.runtime.security.ChallengeData;
import io.quarkus.vertx.http.runtime.security.HttpAuthenticationMechanism;
import io.smallrye.mutiny.Uni;
import io.vertx.ext.web.RoutingContext;
import jakarta.enterprise.context.ApplicationScoped;

import static java.util.Optional.ofNullable;

@ApplicationScoped
public class AccessHeaderAuthMechanism implements HttpAuthenticationMechanism {

  @Override
  public Uni<SecurityIdentity> authenticate(RoutingContext context, IdentityProviderManager identityProviderManager) {
    if (!context.request().path().startsWith("/access")) {
      return Uni.createFrom().nullItem();
    }

    return ofNullable(context.request().getHeader("Authorization"))
        .filter(header -> header.equals("Bearer sk_test_123456789abcdef"))
        .map(__ -> ((SecurityIdentity) new QuarkusSecurityIdentity.Builder().setPrincipal(() -> "anonymous").build()))
        .map(Uni.createFrom()::item)
        .orElseGet(Uni.createFrom()::nullItem);
  }

  @Override
  public Uni<ChallengeData> getChallenge(RoutingContext context) {
    return Uni.createFrom().nullItem();
  }
}
