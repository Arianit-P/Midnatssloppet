package org.pvtg10.pvtg10.GsonClasses;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class WeatherData {

    private List<TimeSeries> timeSeries;

    public List<TimeSeries> getTimeseries(){
        return timeSeries;
    }

    public TimeSeries getTimeSerie(LocalDateTime dateTime){
        LocalDateTime roundedTime = roundToNearestHour(dateTime);

        OffsetDateTime offsetDateTime = roundedTime.atOffset(ZoneOffset.UTC);
        String formattedDateTime = offsetDateTime.format(DateTimeFormatter.ISO_INSTANT);

        for(TimeSeries time: timeSeries){
            if(time.getTime().equals(formattedDateTime)){
                return time;
            }
        }
        return null;
    }

    private static LocalDateTime roundToNearestHour(LocalDateTime time) {
        if (time.getMinute() >= 30) {
            // Round up to the next hour
            return time.plusHours(1).withMinute(0).withSecond(0).withNano(0);
        } else {
            // Round down to the current hour
            return time.withMinute(0);
        }
    }

}
