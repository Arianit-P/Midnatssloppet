package org.pvtg10.pvtg10;


import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Segment {
    private int id;
    private String name;
    private int climbCategory;
    private String climbCategoryDesc;
    private double avgGrade;
    private double startLat;
    private double startLon;
    private double endLat;
    private double endLon;
    private double elevDifference;
    private double distance;

    private String city;
    private String country;
    private String createdAt;
    private String updatedAt;
    private double totalElevationGain;
    private String polyline;
    private int effortCount;
    private int athleteCount;
    private double distToSegFromOffice;

    private List<Point> points = new ArrayList<>();

    public Segment(JsonObject segmentObject) {
        this.id = segmentObject.get("id").getAsInt();
        this.name = segmentObject.get("name").getAsString();
        this.climbCategory = segmentObject.get("climb_category").getAsInt();
        this.climbCategoryDesc = segmentObject.get("climb_category_desc").getAsString();
        this.avgGrade = segmentObject.get("avg_grade").getAsDouble();

        JsonArray startLatlng = segmentObject.getAsJsonArray("start_latlng");
        this.startLat = startLatlng.get(0).getAsDouble();
        this.startLon = startLatlng.get(1).getAsDouble();

        JsonArray endLatlng = segmentObject.getAsJsonArray("end_latlng");
        this.endLat = endLatlng.get(0).getAsDouble();
        this.endLon = endLatlng.get(1).getAsDouble();

        this.elevDifference = segmentObject.get("elev_difference").getAsDouble();
        this.distance = segmentObject.get("distance").getAsDouble();
        this.polyline = segmentObject.get("points").getAsString();
    }

    public Segment(JsonObject segmentObject, int x) {
        this.id = getIntOrNull(segmentObject, "id");
        this.name = getStringOrNull(segmentObject, "name");
        this.distance = getDoubleOrNull(segmentObject, "distance");
        this.avgGrade = getDoubleOrNull(segmentObject, "average_grade");

        JsonArray startLatlng = segmentObject.getAsJsonArray("start_latlng");
        this.startLat = getDoubleOrNull(startLatlng, 0);
        this.startLon = getDoubleOrNull(startLatlng, 1);

        JsonArray endLatlng = segmentObject.getAsJsonArray("end_latlng");
        this.endLat = getDoubleOrNull(endLatlng, 0);
        this.endLon = getDoubleOrNull(endLatlng, 1);

        this.climbCategory = getIntOrNull(segmentObject, "climb_category");
        this.city = getStringOrNull(segmentObject, "city");
        this.country = getStringOrNull(segmentObject, "country");
        this.createdAt = getStringOrNull(segmentObject, "created_at");
        this.updatedAt = getStringOrNull(segmentObject, "updated_at");
        this.totalElevationGain = getDoubleOrNull(segmentObject, "total_elevation_gain");

        JsonObject mapObject = segmentObject.getAsJsonObject("map");
        this.polyline = getStringOrNull(mapObject, "polyline");

        this.effortCount = getIntOrNull(segmentObject, "effort_count");
        this.athleteCount = getIntOrNull(segmentObject, "athlete_count");
    }

    private Integer getIntOrNull(JsonObject obj, String key) {
        return obj.has(key) && !obj.get(key).isJsonNull() ? obj.get(key).getAsInt() : null;
    }

    private Double getDoubleOrNull(JsonObject obj, String key) {
        return obj.has(key) && !obj.get(key).isJsonNull() ? obj.get(key).getAsDouble() : null;
    }

    private Double getDoubleOrNull(JsonArray array, int index) {
        return array != null && array.size() > index && !array.get(index).isJsonNull() ? array.get(index).getAsDouble() : null;
    }

    private String getStringOrNull(JsonObject obj, String key) {
        return obj.has(key) && !obj.get(key).isJsonNull() ? obj.get(key).getAsString() : null;
    }

    // Getters and setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getClimbCategory() {
        return climbCategory;
    }

    public void setClimbCategory(int climbCategory) {
        this.climbCategory = climbCategory;
    }

    public String getClimbCategoryDesc() {
        return climbCategoryDesc;
    }

    public void setClimbCategoryDesc(String climbCategoryDesc) {
        this.climbCategoryDesc = climbCategoryDesc;
    }

    public double getAvgGrade() {
        return avgGrade;
    }

    public void setAvgGrade(double avgGrade) {
        this.avgGrade = avgGrade;
    }

    public double getStartLat() {
        return startLat;
    }

    public void setStartLat(double startLat) {
        this.startLat = startLat;
    }

    public double getStartLon() {
        return startLon;
    }

    public void setStartLon(double startLon) {
        this.startLon = startLon;
    }

    public double getEndLat() {
        return endLat;
    }

    public void setEndLat(double endLat) {
        this.endLat = endLat;
    }

    public double getEndLon() {
        return endLon;
    }

    public void setEndLon(double endLon) {
        this.endLon = endLon;
    }

    public double getElevDifference() {
        return elevDifference;
    }

    public void setElevDifference(double elevDifference) {
        this.elevDifference = elevDifference;
    }

    public double getDistance() {
        return distance;
    }

    public void setDistance(double distance) {
        this.distance = distance;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }

    public double getTotalElevationGain() {
        return totalElevationGain;
    }

    public void setTotalElevationGain(double totalElevationGain) {
        this.totalElevationGain = totalElevationGain;
    }

    public int getEffortCount() {
        return effortCount;
    }

    public void setEffortCount(int effortCount) {
        this.effortCount = effortCount;
    }

    public int getAthleteCount() {
        return athleteCount;
    }

    public void setAthleteCount(int athleteCount) {
        this.athleteCount = athleteCount;
    }

    public String getPolyline() {
        return polyline;
    }

    public void setPolyline(String polyline) {
        this.polyline = polyline;
    }

    public List<Point> getPoints() {return points; }

    public void setPoints(List<Point> points) {this.points = points;}

    public double getDistToSegFromOffice() {return distToSegFromOffice;}

    public void setDistToSegFromOffice(double distToSegFromOffice) {this.distToSegFromOffice = distToSegFromOffice;}

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof Segment segment) {
            return this.id == segment.id;
        }
        return false;
    }

    // toString method
    @Override
    public String toString() {
        return "SegmentData{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", climbCategory=" + climbCategory +
                ", climbCategoryDesc='" + climbCategoryDesc + '\'' +
                ", avgGrade=" + avgGrade +
                ", startLat=" + startLat +
                ", startLon=" + startLon +
                ", endLat=" + endLat +
                ", endLon=" + endLon +
                ", elevDifference=" + elevDifference +
                ", distance=" + distance +
                ", city='" + city + '\'' +
                ", country='" + country + '\'' +
                ", createdAt='" + createdAt + '\'' +
                ", updatedAt='" + updatedAt + '\'' +
                ", totalElevationGain=" + totalElevationGain +
                ", polyline=" + polyline +
                ", effortCount=" + effortCount +
                ", athleteCount=" + athleteCount +
                ", DistToSegemnt=" + distToSegFromOffice +
                '}';
    }
}