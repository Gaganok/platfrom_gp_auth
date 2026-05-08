package org.mega.fair.platform.service;

import io.smallrye.jwt.build.Jwt;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.WebApplicationException;

import java.time.Duration;

@ApplicationScoped
public class MockAuthService implements AuthService {

  @Override
  public String signIn(String email, String password) {
    if (email.equals("homer.simpson@gmail.com") && password.equals("password")) {
      return generatePlatformToken();
    }

    throw new WebApplicationException("Invalid credentials", 401);
  }

  private static String generatePlatformToken() {
    return Jwt.issuer("platform-app")
        .subject("homer_id")
        .groups("player")
        .expiresIn(Duration.ofDays(1))
        .sign();
  }
}
