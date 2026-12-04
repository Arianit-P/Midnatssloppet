package org.pvtg10.pvtg10;


import org.pvtg10.pvtg10.GsonClasses.Parameter;
import org.pvtg10.pvtg10.GsonClasses.TimeSeries;
import org.pvtg10.pvtg10.GsonClasses.WeatherData;
import org.pvtg10.pvtg10.Models.Company;
import org.pvtg10.pvtg10.Models.Session;
import org.pvtg10.pvtg10.Models.User;
import org.pvtg10.pvtg10.Services.SessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.net.URISyntaxException;
import java.time.*;
import java.util.List;

@Service
public class WeatherNotifications {

    private final SessionService sessionService;

    @Autowired
    public WeatherNotifications(SessionService sessionService) {
        this.sessionService = sessionService;
    }

    public void buildNotification() throws URISyntaxException {

        Double temperature = null;
        Double weatherIconNumber = null;

        for(Session session: getTomorrowSession()) {
            Company company = session.getCompany();
            WeatherData weatherData = WeatherAPI.getWeatherJson(18.0838,59.2822);

            //Formaterar om och gör till en sträng för att kunna jämföra timeseries från SMHI api
            TimeSeries timeSeries = weatherData.getTimeSerie(LocalDateTime.of(session.getDate(), session.getTime()));
            if(timeSeries != null){
                for (Parameter parameter : timeSeries.getParameters()) {
                    String parameterName = parameter.getName();
                    if (parameterName.equals("t")) {
                        temperature = parameter.getValues();
                    }
                    if (parameterName.equals("Wsymb2")) {
                        weatherIconNumber = parameter.getValues();
                    }
                }
            }
            String notificationMessage = buildString(temperature,weatherIconNumber, session.getTime());
            for(User user: session.getUsers()){
                sendNotification(user,notificationMessage);
            }
        }
    }

    private List<Session> getTomorrowSession(){
        return sessionService.getSessionByDate(LocalDate.now().plusDays(1));
    }

    private String buildString(Double temperature, Double weatherIconNumber, LocalTime time){ //Also needs time off session
        StringBuilder stringBuilder = new StringBuilder();

        stringBuilder.append("You are training tomorrow at ").append(time).append(" The temperature will be ").append(temperature).append(" ");
        if(temperature < 5){
            stringBuilder.append("So put on something warm");
        }
        else{
            stringBuilder.append("So dont forget your water bottle");
        }
        if(weatherIconNumber > 8 && weatherIconNumber < 20){
            stringBuilder.append(" And dont forget your rain jacket");
        }
        return stringBuilder.toString();
    }
    //Osäker om void
    private void sendNotification(User user, String notificationMessage){
        //Firebase stuff here

        System.out.println("Sending to:"  + user.getUsername() + " The message is: " + notificationMessage);
    }


}
