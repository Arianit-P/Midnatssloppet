package org.pvtg10.pvtg10.GsonClasses;
import java.util.List;

public class Parameter {
    private String name;
    private String levelType;
    private int level;
    private String unit;
    private List<Double> values; // or List<Integer> based on the actual type expected


    public String getName(){
        return name;
    }

    public Double getValues(){
        return values.get(0);
    }

    @Override
    public String toString() {
        return String.format("Name: %s Unit: %s level: %f", name, unit, values.get(0));
    }
}