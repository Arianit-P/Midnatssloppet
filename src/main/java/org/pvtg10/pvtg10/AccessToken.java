package org.pvtg10.pvtg10;

import java.time.Instant;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class AccessToken {
    private TokenManager tokenManager = new TokenManager();
    private String tokenType;
    private String accessToken;
    private Instant expiresAt;
    private int expiresIn;
    private String refreshToken;
    private final String filePath = "accesstoken.txt";


    public AccessToken(String tokenType, String accessToken, Instant expiresAt, int expiresIn, String refreshToken) {
        this.tokenType = tokenType;
        this.accessToken = accessToken;
        this.expiresAt = expiresAt;
        this.expiresIn = expiresIn;
        this.refreshToken = refreshToken;
    }

    public AccessToken() {
        loadAccessToken();
    }


    private void loadAccessToken() {
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            tokenType = reader.readLine();
            accessToken = reader.readLine();
            long expiresAtEpochSeconds = Long.parseLong(reader.readLine());
            expiresAt = Instant.ofEpochSecond(expiresAtEpochSeconds);
            expiresIn = Integer.parseInt(reader.readLine());
            refreshToken = reader.readLine();
        } catch (IOException | NumberFormatException e) {
            System.err.println("Failed to load access token from file: " + e.getMessage());
        }
    }

    private void saveAccessToken() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write(tokenType);
            writer.newLine();
            writer.write(accessToken);
            writer.newLine();
            writer.write(String.valueOf(expiresAt.getEpochSecond()));
            writer.newLine();
            writer.write(String.valueOf(expiresIn));
            writer.newLine();
            writer.write(refreshToken);
        } catch (IOException e) {
            System.err.println("Failed to save access token to file: " + e.getMessage());
        }
    }

    private void getValidAccessToken() {
        AccessToken newToken = tokenManager.refreshAccessToken(refreshToken);
        accessToken = newToken.getAccessToken();
        expiresAt = newToken.getExpiresAt();
        expiresIn = newToken.getExpiresIn();
        refreshToken = newToken.getRefreshToken();
        tokenType = newToken.getTokenType();
        saveAccessToken();
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }

    private String getTokenType() {
        return this.tokenType;
    }

    public String getAccessToken() {
        if (expiresAt == null || accessToken == null || Instant.now().isAfter(expiresAt)) {

            if (refreshToken != null ) {
                getValidAccessToken();
            } else {
                System.err.println("No refresh token found, contact support");
            }
        }
        return accessToken;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public int getExpiresIn() {
        return expiresIn;
    }

    public String getRefreshToken() {
        return refreshToken;
    }
}