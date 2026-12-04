package org.pvtg10.pvtg10.GsonClasses;

import org.pvtg10.pvtg10.GsonClasses.Parameter;

import java.util.List;

public class TimeSeries {
    private String validTime;
    private List<Parameter> parameters;

    public String getTime(){
        return validTime;
    }
    public List<Parameter> getParameters(){
        return parameters;
    }
}
