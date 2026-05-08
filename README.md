# Game Provider Integration - Authentication & Launch Flow

## Overview

This document outlines the secure authentication and game launch process between the **Platform** and the **Game Provider**.
The flow is based on a redirect mechanism using tokens and nonces to ensure security and prevent unauthorized access. Player authentication is handled exclusively by the Platform.

---

## Detailed Authentication & Launch Flow

### 1. Player Authentication on Platform

1. The player logs into the Casino/Platform website.
2. The Platform creates an authenticated session, including:
   - A platform session
   - A JWT session cookie
3. At this stage, the Game Provider has no knowledge of the player or their session.

### 2. Player Selects a Game

When the player clicks on a game from the lobby or listing page, the Frontend sends a `POST /listing/select` request to the Platform Backend.  
The Platform Backend then initiates a secure internal handshake with the Game Provider to obtain access to the selected game. 

This launch request includes the following key information:
- `playerId`
- `gameId`
- Game Provider authentication token (passed in the `Authorization` header)

### 3. Game Provider Validates Platform Request

The Game Provider validates the incoming request using:

- Request signature
- Trusted platform identity
- Timestamp freshness
- Secure HTTPS/TLS connection
- Origin header validation
- Optional IP whitelisting

*(Current implementation uses simplified token validation via Authorization header.)*

### 4. Game Provider Creates Temporary Launch State

Upon successful validation, the Game Provider:

- Generates a **Nonce** (one-time use value for game access)
- Generates an internal **Token** (game session token for the player)
- Creates a temporary launch state (marked as "invited" and separated from active sessions)
- Prepares the game launch URL with the token appended

### 5. Game Provider Returns Launch Response

- The Game Provider returns the launch URL and nonce to the Platform.
- The Platform includes the launch URL in its response to the Frontend.
- The Platform also sets the nonce as a cookie in the response.
- The browser then redirects to the Game Provider’s launch URL.

### 6. Game Provider Validates Launch Request

On receiving the browser redirect, the Game Provider validates:

- The token exists and is not expired
- The token has not been used yet
- The nonce matches the associated launch state
- Acceptable Origin/Referer
- Replay protection checks

If validation succeeds:

- The launch token is marked as used
- The nonce is invalidated
- The temporary launch state is removed

This guarantees **one-time use only**.

### 7. Internal Game Session Creation

The Game Provider creates a dedicated internal game session for the player.  

This session:
- Separates the game environment from the Platform
- Tracks the player’s activity during the game
- Can be stored in a cookie and used for authenticating subsequent REST/WebSocket requests within the game

### 8. Player Enters the Game

After successful validation and session creation, the player is redirected to the game page and can begin playing.

> **Note**: Refreshing the game page will invalidate the current session. The player must return to the Platform and select the game again to start a new session.

---

## Security Considerations

- Combination of token and nonce provides strong protection against replay and unauthorized access.
- All tokens and nonces are short-lived and single-use.
- Validation of Origin, Referer, and other headers helps prevent CSRF-style attacks.
- All communication occurs over HTTPS.
- Temporary launch states are isolated from active game sessions.

---

## Sequence Summary

| Step | Actor                  | Action                                      | Key Elements                     |
|------|------------------------|---------------------------------------------|----------------------------------|
| 1    | Player                 | Logs into Platform                          | Platform session + JWT/cookie    |
| 2    | Player → Platform      | Selects game                                | `POST /listing/select`           |
| 3    | Platform → GP          | Sends launch request                        | playerId, gameId, Auth token     |
| 4    | Game Provider          | Validates request & creates launch state    | Nonce + Token generation         |
| 5    | Game Provider → Platform | Returns launch URL + nonce                | Platform sets nonce cookie       |
| 6    | Browser → GP           | Redirect to launch URL                      | Token in URL, nonce in cookie    |
| 7    | Game Provider          | Validates token & nonce                     | One-time consumption             |
| 8    | Game Provider          | Creates internal game session               | Player authenticated in game     |
| 9    | Player                 | Enters game                                 | Game session active              |

---

## Usage

To test locally:

1. Start the application.
2. Navigate to `http://localhost:8080/sign` in your browser.
3. Log in using the following hardcoded credentials:

   - **Email**: `homer.simpson@gmail.com`
   - **Password**: `password`

4. Once logged in, select any game from the listing page to trigger the launch flow.

---

## Running the application in dev mode

You can run your application in dev mode that enables live coding using:

```shell script
./mvnw quarkus:dev
```

> **_NOTE:_**  Quarkus now ships with a Dev UI, which is available in dev mode only at <http://localhost:8080/q/dev/>.

---