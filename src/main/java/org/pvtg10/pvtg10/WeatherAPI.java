package org.pvtg10.pvtg10;

import com.google.gson.Gson;
import org.pvtg10.pvtg10.GsonClasses.WeatherData;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Locale;

public class WeatherAPI {

    static final String SMHI_URL = "https://opendata-download-metfcst.smhi.se/api/category/pmp3g/version/2/geotype/point/lon/%.03f/lat/%.03f/data.json";

    public static WeatherData getWeatherJson(Double lon, Double lat) throws URISyntaxException {
        HttpClient client = HttpClient.newHttpClient();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(new URI(String.format(Locale.US, SMHI_URL, lon, lat)))
                .build();
        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            return parseJson(response.body());
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
        //NULL for now
        return null;
    }



    private static WeatherData parseJson(String json){
        Gson gson = new Gson();
        return gson.fromJson(json, WeatherData.class);
    }
}
