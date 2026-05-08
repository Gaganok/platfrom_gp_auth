package org.mega.fair.platform.controller;

import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import io.quarkus.security.Authenticated;
import io.quarkus.security.identity.SecurityIdentity;
import io.smallrye.mutiny.Uni;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.NewCookie;
import jakarta.ws.rs.core.Response;
import org.mega.fair.platform.service.GameService;

import java.util.Set;

import static java.util.Objects.requireNonNull;

@Path("/listing")
@Authenticated
public class GameListingResource {

  private final Template listing;
  private final GameService gameService;
  private final SecurityIdentity securityIdentity;

  public GameListingResource(Template listing, GameService gameService, SecurityIdentity securityIdentity) {
    this.listing = requireNonNull(listing, "listing page is required");
    this.gameService = gameService;
    this.securityIdentity = securityIdentity;
  }

  @GET
  @Produces(MediaType.TEXT_HTML)
  public TemplateInstance gameListingPage() {
    return listing.data("gameList", listings());
  }

  @POST
  @Path("/select")
  public Uni<Response> selectGame(GameSelection selection) {
    return gameService.getGameAccess(selection.gameId(), securityIdentity.getPrincipal().getName())
        .map(access -> Response.ok().entity(access).cookie(gameAccessCookie(access.nonce())).build());
  }

  private Set<GameListing> listings() {
    return Set.of(
        new GameListing("bonanza_id", "Diner Bonanza", "Meets Gameplay Extravaganza", "https://megafair.com/wp-content/uploads/2026/03/Diner_Bonanza_MEGAFAIR_logo_224x224.jpg"),
        new GameListing("atlantis_id", "Atlantis Coins", "The Guardian Watches", "https://megafair.com/wp-content/uploads/2026/04/Atlantis_coins_MEGAFAIR_224x224-1.jpg"),
        new GameListing("frogster_id", "Wild Frogsters", "Enzo explodes. The swamp pays up.", "https://megafair.com/wp-content/uploads/2026/02/icons3.jpg")
    );
  }

  private record GameListing(String id, String title, String description, String imgUrl) {
  }

  public record GameSelection(String gameId) {
  }

  private static NewCookie gameAccessCookie(String nonce) {
    return new NewCookie.Builder("provider-nonce")
        .value(nonce)
        .path("/")
        .maxAge(60)
        .secure(true)
        .httpOnly(true)
        .sameSite(NewCookie.SameSite.NONE)
        .build();
  }
}
