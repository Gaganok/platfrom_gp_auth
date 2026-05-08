package org.mega.fair.platform.configuration;

import io.quarkus.security.identity.IdentityProviderManager;
import io.quarkus.security.identity.SecurityIdentity;
import io.quarkus.security.runtime.QuarkusSecurityIdentity;
import io.quarkus.vertx.http.runtime.security.ChallengeData;
import io.quarkus.vertx.http.runtime.security.HttpAuthenticationMechanism;
import io.smallrye.jwt.auth.principal.JWTParser;
import io.smallrye.mutiny.Uni;
import io.vertx.ext.web.RoutingContext;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class PlatformJwtAuthMechanism implements HttpAuthenticationMechanism {

  private final JWTParser jwtParser;

  public PlatformJwtAuthMechanism(JWTParser jwtParser) {
    this.jwtParser = jwtParser;
  }

  @Override
  public Uni<SecurityIdentity> authenticate(RoutingContext context, IdentityProviderManager identityProviderManager) {
    var path = context.request().path();

    if (!path.startsWith("/sign") && !path.startsWith("/listing")) {
      return Uni.createFrom().nullItem();
    }

    var cookie = context.request().getCookie("platform_token");

    if (cookie == null) {
      return Uni.createFrom().nullItem();
    }

    try {
      var jwt = jwtParser.parseOnly(cookie.getValue());

      if (!jwt.getIssuer().equals("platform-app")) {
        return Uni.createFrom().nullItem();
      }

      var identity = QuarkusSecurityIdentity.builder()
          .setPrincipal(jwt)
          .addRoles(jwt.getGroups())
          .build();

      return Uni.createFrom().item(identity);

    } catch (Exception e) {
      return Uni.createFrom().failure(e);
    }
  }

  @Override
  public Uni<ChallengeData> getChallenge(RoutingContext context) {
    return Uni.createFrom().nullItem();
  }
}
