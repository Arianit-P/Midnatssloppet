package org.pvtg10.pvtg10.Controllers;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

@RestController
@RequestMapping("/strava")
public class StravaController {

    private String token = "2bc4e9f0cbb9768ec419f87442cde6bec599b034";

    @GetMapping("/segment")
    public @ResponseBody String test() throws URISyntaxException {
        HttpClient client = HttpClient.newHttpClient();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(new URI("https://www.strava.com/api/v3/segments/explore?bounds=37.821362,-122.505373,37.842038,-122.465977&activity_type=running&min_cat=1&max_cat=5"))
                .header("Authorization",  "Bearer " + token)
                .build();
        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            return response.body();

            // If you need to return this from main, consider moving this code into a method that returns the String
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
        return "error";
    }


}
