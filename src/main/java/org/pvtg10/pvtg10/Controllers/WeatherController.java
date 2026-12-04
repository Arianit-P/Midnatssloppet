package org.pvtg10.pvtg10.Controllers;


import com.google.gson.*;
import org.pvtg10.pvtg10.GsonClasses.Parameter;
import org.pvtg10.pvtg10.GsonClasses.TimeSeries;
import org.pvtg10.pvtg10.GsonClasses.WeatherData;
import org.pvtg10.pvtg10.WeatherNotifications;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.net.URISyntaxException;
import java.util.List;

import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/weather")
public class WeatherController {

    @Autowired
    WeatherNotifications weatherNotifications;


    @GetMapping("/forecast")
    public @ResponseBody String getWeather() throws URISyntaxException {
        weatherNotifications.buildNotification();

        return "";
    }
}
