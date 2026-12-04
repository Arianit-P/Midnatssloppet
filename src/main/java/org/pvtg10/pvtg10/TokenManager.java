package org.pvtg10.pvtg10;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Instant;
import java.util.Map;


public class TokenManager {
    private String clientId = "125427";
    private String clientSecret =  "a5a89512d375c642ed420f2e8d76d61ca445f039";

    public AccessToken refreshAccessToken(String refreshToken) {
        try {
            String tokenEndpoint = "https://www.strava.com/api/v3/oauth/token";
            String requestBody = String.format("client_id=%s&client_secret=%s&grant_type=refresh_token&refresh_token=%s",
                    clientId, clientSecret, refreshToken);

            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(new URI(tokenEndpoint))
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                AccessToken newToken = parseJsonResponse(response.body());

                return newToken;
            } else {
                System.err.println("Failed to refresh access token. Status code: " + response.statusCode());
                System.err.println("Response body: " + response.body());
                return null;
            }
        } catch (URISyntaxException | IOException | InterruptedException e) {
            e.printStackTrace();
            System.err.println("Failed to refresh access token due to an exception: " + e.getMessage());
            return null;
        }
    }

    private AccessToken parseJsonResponse(String responseBody) {
        try {
            Gson gson = new Gson();
            JsonObject jsonResponse = gson.fromJson(responseBody, JsonObject.class);

            String tokenType = jsonResponse.get("token_type").getAsString();
            String newAccessToken = jsonResponse.get("access_token").getAsString();
            long expiresAtEpochSeconds = jsonResponse.get("expires_at").getAsLong();
            Instant expiresAt = Instant.ofEpochSecond(expiresAtEpochSeconds);
            int expiresIn = jsonResponse.get("expires_in").getAsInt();
            String newRefreshToken = jsonResponse.get("refresh_token").getAsString();

            return new AccessToken(tokenType, newAccessToken, expiresAt, expiresIn, newRefreshToken);
        } catch (Exception e) {
            System.err.println("Failed to parse JSON response: " + e.getMessage());
            return null;
        }
    }

}
