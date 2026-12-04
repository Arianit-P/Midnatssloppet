package org.pvtg10.pvtg10;

import com.google.gson.*;
import org.pvtg10.pvtg10.Models.Session;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.concurrent.TimeUnit;

import static java.lang.Math.*;

public class SegmentsStrava {

    // input: Loacation (lat,long), warmup distance (m)
    // Output: Suggest loacation for the sessions (One/two for each workout)

    private double centerLat = 59.34071; //Sveavägen 82
    private double centerLon = 18.05922;
    private int maxWarmUp = 1600;
    private int[] segmentIdsML = {7913834, 7971554, 8399045, 7913825, 10389684, 7913837, 2137165, 16797299, 36700507, 6419430, 32424840, 11483745, 7913844, 32548383, 15980445, 15353301, 21758737, 16758200, 7926650};
    private String token;
    //private String token = "a6f4c670297eef8306966dca9968114c4723a7c1"; // Min privata
    private HashMap<Integer,Segment> segmentsFromStrava = new HashMap<>();
    private HashMap<Integer,Segment> mLSegments = new HashMap<>();
    private static final double DEFAULT_PRECISION = 1E5;
    private HashSet<Integer> haga = new HashSet<>();
    private HashSet<Integer> humlan = new HashSet<>();
    private HashSet<Integer> brunnsviken = new HashSet<>();
    private HashSet<Integer> vanis = new HashSet<>();
    private HashSet<Integer> liljanskogen = new HashSet<>();
    private HashSet<Integer> nDjurgårde = new HashSet<>();
    private HashSet<Integer> arenaStaden = new HashSet<>();
    private HashSet<Integer> sDjurgården = new HashSet<>();
    private HashSet<Integer> kungsholmen = new HashSet<>();
    private HashSet<Integer> badSegments = new HashSet<>();
    private ArrayList<Session> sessions = new ArrayList<>();

    public static void main(String[] args) {
        new SegmentsStrava().sessionMaker(59.34071,18.05922, 2000);
        //new SegmentsStrava().run();
    }

    public ArrayList<Session> sessionMaker(double lat, double lon, double maxWarmpUp) {
        this.centerLat = lat;
        this.centerLon = lon;
        this.maxWarmUp = maxWarmUp;

        // Prepare verified segments and check/update token
        setVerifeidSegments();
        AccessToken newToken = new AccessToken();
        token = newToken.getAccessToken();
        if(token == null) {
            System.err.println("Error 1 - No access token found");
        }

        // Get segments
        if (!run()) {
            System.err.println("Error 2");
        }

        // Map segments to workout
        mapSegmentToWorkout();
        System.out.println(sessions.size() + "\n");

        for( Session s : sessions) {
            System.out.println(s.toString() + "\n");
        }
        return sessions;
    }

    private void testToken() {
        //AccessToken newToken = new AccessToken("Bearer", null, null, 0 ,"91cf8dfc9d68e01d1ddedb9cd083500c19e8af05");
        AccessToken newToken = new AccessToken();
        token = newToken.getAccessToken();
        System.out.println(token);
        System.out.println(newToken.getRefreshToken());
        //run();
    }

    private void setVerifeidSegments() {
        int[] hagaSegment = {1380897,10930655,13026799};
        int[] humlanSegment = {19308129, 14118076,7125482};
        int[] vanisSegment = {7511825,11684772,27583753,9596056,5919360,24440994};
        int[] liljanSegment = {11915525, 22001734};
        int[] brunnsvikenSegment =  {17450521,24849470};
        int[] arenaStadenSegment = {17856533,36214758,21095795,21095708};
        int[] kungsholmenSegment = {8944902};


        addToHashSet(haga, hagaSegment);
        addToHashSet(humlan, humlanSegment);
        addToHashSet(vanis, vanisSegment);
        addToHashSet(liljanskogen, liljanSegment);
        addToHashSet(brunnsviken, brunnsvikenSegment);
        addToHashSet(arenaStaden, arenaStadenSegment);
        addToHashSet(kungsholmen, kungsholmenSegment);
    }

    private void addToHashSet(HashSet<Integer> set, int[] segments) {
        for (int segment : segments) {
            set.add(segment);
        }
    }

    private void testID() {
        try {
            getSegemntByID(7913834);

            for (Segment segment : mLSegments.values()) {
                getMetaDataForSegemnt(segment);
                System.out.println(segment.getPoints().toString());
            }
        } catch (URISyntaxException e) {
            e.printStackTrace();
        }

    }

    private boolean run() {
        //System.out.println("Testprogram for Strava segmentunit\n");
        //setVerifeidSegments();

        // Orignal är 200 på distances och 30 varv = nu är det bara en testfas.
        try {
            double distanceToincrease = 100;
            double distance = 200;
            double[] bearings = {45, 225, 15, 240, 60, 190};
            boolean limit = true;
            int k =0;

            for (int i = 0; i < bearings.length; i += 2) {

                for (int j = 0; j < 20; j++) {

                    double[] coordinatesSW = calculateCoordinates(centerLat, centerLon, distance, bearings[i+1]);
                    double[] coordinatesNE = calculateCoordinates(centerLat, centerLon, distance, bearings[i]);

                    limit = getSegments(coordinatesSW[0], coordinatesSW[1],coordinatesNE[0], coordinatesNE[1] );

                    if (!limit) {
                        break;
                    }

                    k ++;
                    distance += distanceToincrease;
                }

                if (!limit) {
                    System.err.println("Rate limit reached, try again later");
                    return false;
                }
                distance = 200;
            }

            mapSegmentToWorkout();

        } catch (URISyntaxException e) {
            e.printStackTrace();
        }
        return true;
    }


    /**
     * Calculates the coordinates of a location based on the given latitude, longitude,
     * distance, and bearing.
     *
     * @param lat       The latitude of the starting location in decimal degrees.
     * @param lon       The longitude of the starting location in decimal degrees.
     * @param distance  The distance to be traveled in meters.
     * @param bearing   The direction of travel in degrees clockwise from true north.
     * @return An array containing the latitude and longitude of the new location
     *         after traveling the specified distance in the specified direction.
     */
    private double[] calculateCoordinates(double lat, double lon, double distance, double bearing) {
        final double EARTH_RADIUS = 6371000;

        // Convert distance to radians
        double distRad = distance / EARTH_RADIUS;

        // Convert bearing to radians
        double bearingRad = toRadians(bearing);

        // Convert latitude and longitude to radians
        double latRad = toRadians(lat);
        double lonRad = toRadians(lon);

        // Calculate new latitude
        double newLat = asin(sin(latRad) * cos(distRad) + cos(latRad) * sin(distRad) * cos(bearingRad));

        // Calculate new longitude
        double newLon = lonRad + atan2(sin(bearingRad) * sin(distRad) * cos(latRad), cos(distRad) - sin(latRad) * sin(newLat));

        // Convert new latitude and longitude to degrees
        newLat = toDegrees(newLat);
        newLon = toDegrees(newLon);

        // Return the new coordinates
        return new double[] { newLat, newLon };
    }

    /**
     * Retrieves segment data from the Strava API based on the segment ID.
     *
     * @param segmentId The ID of the segment to retrieve.
     * @return {@code true} if segment data retrieval was successful, {@code false} otherwise.
     * @throws URISyntaxException If the URI is invalid.
     */
    private boolean getSegemntByID(int segmentId) throws URISyntaxException {
        String uriString = String.format(Locale.US, "https://www.strava.com/api/v3/segments/%d", segmentId);
        // Retrieve data from the API
        String responseData = APICallStrava(uriString);

        // Check if data retrieval was successful
        if (responseData != null && !responseData.equals("429")) {
            System.out.println("Response from Strava API: " + responseData);
            parseSegmentID(responseData);
            return true;
        } else {
            return false;
        }
    }

    /**
     * Retrieves segmentsFromStrava from the Strava API based on specified latitude and longitude coordinates.
     *
     * @param lat1 The latitude of the starting point.
     * @param long1 The longitude of the starting point.
     * @param lat2 The latitude of the ending point.
     * @param long2 The longitude of the ending point.
     * @return {@code true} if segment data retrieval was successful, {@code false} otherwise.
     * @throws URISyntaxException If the URI is invalid.
     */
    private boolean getSegments(double lat1, double long1 , double lat2, double long2 ) throws URISyntaxException {
        // Test to remove type in the url.
        String uriString = String.format(Locale.US, "https://www.strava.com/api/v3/segments/explore?bounds=%.6f,%.6f,%.6f,%.6f&activity_type=running", lat1, long1, lat2, long2);

        // Retrieve data from the API
        String responseData = APICallStrava(uriString);

        // Check if data retrieval was successful
        if (responseData != null && !responseData.equals("429")) {
            parseSegments(responseData);
            return true;
        } else {
            return false;
        }
    }

    /**
     * Calls the Strava API with the provided URI string to retrieve data.
     *
     * @param uriString The URI string for the API call.
     * @return The response data from the API call.
     * @throws URISyntaxException If the URI is invalid.
     */
    private String APICallStrava(String uriString) throws URISyntaxException {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(new URI(uriString))
                .header("Authorization",  "Bearer " + token)
                .build();
        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 429) {
                System.err.println("Rate limit exceeded. Waiting before retrying...");
                return "429";
            } else {
                return response.body();
            }
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Parses segmentsFromStrava data from the JSON response and stores it in a map.
     *
     * @param responseBody The JSON response containing segment data.
     */
    private void parseSegments(String responseBody){
        Gson gson = new Gson();
        JsonObject jsonObject = gson.fromJson(responseBody, JsonObject.class);

        try {
            JsonArray segmentsArray = jsonObject.getAsJsonArray("segments");

            for (JsonElement element : segmentsArray) {
                JsonObject segmentObject = element.getAsJsonObject();

                if (!segmentsFromStrava.containsKey(segmentObject.get("id").getAsInt())) {
                    Segment segment = new Segment(segmentObject);
                    segmentsFromStrava.put(segment.getId(), segment);
                }
            }
        } catch (NullPointerException e) {
            System.out.println("Segments array is null.");
        }
    }

    /**
     * Parses segment data from the JSON response and adds it to a map using segment ID as the key.
     *
     * @param responseBody The JSON response containing segment data.
     */
    private void parseSegmentID(String responseBody){
        System.out.println("Response from Strava API: " + responseBody);

        Gson gson = new Gson();
        JsonObject segmentObject = gson.fromJson(responseBody, JsonObject.class);

        try {
            // Check if the required fields are present and not null
            JsonElement idElement = segmentObject.get("id");
            if (idElement != null && !idElement.isJsonNull()) {
                int segmentId = idElement.getAsInt();
                if (!mLSegments.containsKey(segmentId)) {
                    Segment segment = new Segment(segmentObject, 1);
                    mLSegments.put(segmentId, segment);

                    System.out.println("\n" + segment.toString() + "\n");
                }
            } else {
                System.out.println("Segment ID is missing or null.");
            }
        } catch (JsonParseException e) {
            System.out.println("Error parsing JSON: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("An unexpected error occurred: " + e.getMessage());
        }
    }

    /**
     * This method decodes a polyline string and retrieves elevation data for the decoded points.
     *
     * If something goes wrong the elevation to -100.0 to indicate bad data.
     *
     * @param segment The segment to add string to add data to.
     * @return A list of points with decoded latitude, longitude, and elevation data.
     */
    private void getMetaDataForSegemnt(Segment segment) {
        List<Point> result = decodePolyline(segment.getPolyline(), DEFAULT_PRECISION);
        Point prev = null;

        int i = 0;

        for (Point p : result) {
            boolean success = getElevationOfPoint(p);

            if (prev != null ) {
                double distance = calcDistanceBetweenToPoints(prev.getLat(), prev.getLon(), p.getLat(), p.getLon());
                prev.setDistanceToNext(distance); // Set a fixed distance of 10
            }

            prev = p;

            if (!success) {
                p.setElevation(-100.0);
            }
            i++;
        }

        double total = 0;
        for (Point p : result) {
            System.out.println(p.toString());
            total += p.getDistanceToNext();

            System.out.println(total);
        }
        segment.setPoints(result);
    }

    /**
     * Decodes a polyline string with a specified precision.
     *
     * Precision should be something like 1E5 or 1E6. For OSRM routes found precision was 1E6, not the original default
     * 1E5.
     *
     * @param encoded   The polyline string to getMetaDataForSegemnt.
     * @param precision The precision used for decoding.
     * @return A list of points with decoded latitude and longitude.
     */
    private List<Point> decodePolyline(String encoded, double precision) {
        List<Point> track = new ArrayList<Point>();
        int index = 0;
        int lat = 0, lng = 0;

        while (index < encoded.length()) {
            int b, shift = 0, result = 0;
            do {
                b = encoded.charAt(index++) - 63;
                result |= (b & 0x1f) << shift;
                shift += 5;
            } while (b >= 0x20);
            int dlat = ((result & 1) != 0 ? ~(result >> 1) : (result >> 1));
            lat += dlat;

            shift = 0;
            result = 0;
            do {
                b = encoded.charAt(index++) - 63;
                result |= (b & 0x1f) << shift;
                shift += 5;
            } while (b >= 0x20);
            int dlng = ((result & 1) != 0 ? ~(result >> 1) : (result >> 1));
            lng += dlng;

            Point p = new Point((double) lat / precision, (double) lng / precision);
            track.add(p);
        }
        return track;
    }

    /**
     * Retrieves elevation data for a given point.
     *
     * @param point The point for which to retrieve elevation data.
     * @return {@code true} if elevation data retrieval was successful, {@code false} otherwise.
     */
    private boolean getElevationOfPoint(Point point) {
        try {
            String responseData = elevationAPICall(point.getLat(), point.getLon());

            // Check if data retrieval was successful
            if (responseData != null) {
                if (responseData.equals("429")) {
                    System.err.println("Rate limit exceeded. Unable to get elevation data.");
                    return false;
                } else {
                    double elevation = parseElevation(responseData);
                    point.setElevation(elevation);
                    return true;
                }
            } else {
                return false;
            }
        } catch (URISyntaxException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Calls an external API to retrieve elevation data for a specified latitude and longitude.
     *
     * @param lat1 The latitude of the point.
     * @param lon1 The longitude of the point.
     * @return Elevation data as a JSON string.
     * @throws URISyntaxException If the URI is invalid.
     */
    private String elevationAPICall(double lat1, double lon1) throws URISyntaxException {
        final int MAX_RETRIES = 5;
        final long RETRY_DELAY_SECONDS = 1;
        String uriString = String.format(Locale.US,"https://api.open-elevation.com/api/v1/lookup?locations=%.6f,%.6f", lat1, lon1);

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(new URI(uriString)).build();

        int retries = 0;
        while (retries < MAX_RETRIES) {
            try {
                HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

                if (response.statusCode() == 429) {
                    System.err.println("Rate limit exceeded. Waiting before retrying...");
                    TimeUnit.SECONDS.sleep(RETRY_DELAY_SECONDS);
                    retries++;
                    continue; // Retry the request
                } else {
                    return response.body();
                }
            } catch (IOException | InterruptedException e) {
                e.printStackTrace();
                return "error";
            }
        }
        return "429"; // Maximum retries reached
    }

    /**
     * Parses elevation data from a JSON string.
     *
     * @param response The JSON string containing elevation data.
     * @return The elevation value extracted from the JSON.
     */
    private double parseElevation(String response){
        try {
            Gson gson = new Gson();
            JsonObject jsonObject = gson.fromJson(response, JsonObject.class);
            JsonArray resultsArray = jsonObject.getAsJsonArray("results");
            if (resultsArray.size() > 0) {
                JsonObject firstResult = resultsArray.get(0).getAsJsonObject();
                return firstResult.get("elevation").getAsDouble();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return -100;
    }

    /**
     * Calculates the distance between two points on the Earth's surface using the Haversine formula.
     *
     * @param lat1 The latitude of the first point in decimal degrees.
     * @param lon1 The longitude of the first point in decimal degrees.
     * @param lat2 The latitude of the second point in decimal degrees.
     * @param lon2 The longitude of the second point in decimal degrees.
     * @return The distance between the two points in meters.
     */
    public static double calcDistanceBetweenToPoints(double lat1, double lon1, double lat2, double lon2) {
        // Convert latitude and longitude from degrees to radians
        double phi1 = toRadians(lat1);
        double phi2 = toRadians(lat2);
        double deltaPhi = toRadians(lat2 - lat1);
        double deltaLambda = toRadians(lon2 - lon1);

        // Haversine formula
        double radiusOfEarth = 6371000; // Radius of the Earth in meters
        double a = sin(deltaPhi / 2) * sin(deltaPhi / 2) +
                cos(phi1) * cos(phi2) *
                        sin(deltaLambda / 2) * sin(deltaLambda / 2);
        double c = 2 * atan2(sqrt(a), sqrt(1 - a));
        double distance = radiusOfEarth * c;

        return distance;
    }

    private void mapSegmentToWorkout() {
        HashSet<String> locations = new HashSet<>();
        HashSet<Segment> matchOne = new HashSet<>();
        HashSet<Segment> matchThree = new HashSet<>();
        HashSet<Segment> matchFour = new HashSet<>();
        HashSet<Segment> matchTen = new HashSet<>();
        HashSet<Segment> trash = new HashSet<>();


        // First filter and try to match segment after avg elev etc.
        for (Segment segment : segmentsFromStrava.values()) {
            double distToSeg = calcDistanceBetweenToPoints(centerLat, centerLon, segment.getStartLat(), segment.getStartLon());

            segment.setDistToSegFromOffice(distToSeg);
            //System.out.println("\n" + segment.toString());

            if (distToSeg <= maxWarmUp)  {
                if (segment.getAvgGrade() >= -1.0 && segment.getAvgGrade() <= 1.5 && segment.getDistance() > 110 && segment.getDistance() < 600) {
                    matchOne.add(segment);
                }
                if (segment.getAvgGrade() >= -1.0 && segment.getAvgGrade() <= 1.0 && segment.getElevDifference() < 2.0 && segment.getDistance() < 400) {
                    matchThree.add(segment);
                }
                if (segment.getAvgGrade() >= 3.5 && segment.getAvgGrade() < 12.0 && segment.getDistance() < 400) {
                    matchFour.add(segment);
                }

                String result = getLocationName(segment.getId());
                //System.out.println(result);
                if(result != null) {
                    locations.add(result);
                    double roundedDistance = Math.ceil(distToSeg / 100) * 100;
                    locations.add("approximately " + roundedDistance + "m from your location.");
                    locations.add("approximately " + roundedDistance + "m from your location. ");
                }
            }
        }

        workoutOneMapping(matchOne, locations.toString());
        workoutTwoMapping(Collections.emptySet(), locations.toString());
        workoutThreeMapping(matchThree, locations.toString());
        workoutFourMapping(matchFour, locations.toString());
        workoutFiveMapping(Collections.emptySet(), locations.toString());
        workoutSixMapping(Collections.emptySet(), locations.toString());
        workoutSevenMapping(Collections.emptySet(), locations.toString());
        workoutEightMapping(Collections.emptySet(), locations.toString());
        workoutNineMapping(Collections.emptySet(), locations.toString());
        workoutTenMapping(matchTen, locations.toString());
    }

    private String getLocationName(int segmentId) {
        if (haga.contains(segmentId)) {
            return "Haga Parken";
        } else if (humlan.contains(segmentId)) {
            return "Humlegården";
        } else if (brunnsviken.contains(segmentId)) {
            return "Brunnsviken";
        } else if (vanis.contains(segmentId)) {
            return "VanadisLunden";
        } else if (liljanskogen.contains(segmentId)) {
            return "Liljanskogen";
        } else if (nDjurgårde.contains(segmentId)) {
            return "Norra Djurgårde";
        } else if (arenaStaden.contains(segmentId)) {
            return "Råstasjön";
        } else if (sDjurgården.contains(segmentId)) {
            return "Södra Djurgården";
        } else if (kungsholmen.contains(segmentId)) {
            return "Kungsholmen";
        } else {
            return null; // ID not found in any set
        }
    }

    private void workoutOneMapping(Set<Segment> segments, String loc) {    // Start, första passet hitta en kort sträcka
        String sessionMessage = String.format(
                "\n\nWelcome to the first session of the Road to Midnattsloppet!\n\n" +
                        "The first kilometer of Midnattsloppet is the \"easy\" part of the race, with mostly flat running. " +
                        "Our elite runner, Emil Danilsson, opened the first kilometer with a pace of 2:51 per kilometer " +
                        "and ended with an average pace of 3:04. This trend was consistent for most of the runners, " +
                        "with the first kilometer being faster than the average pace for the whole race.\n" +
                        "To practice for this, we will do a session with shorter intervals to work on the overspeed."
        );

        //System.out.println(sessionMessage);
        Segment seg = null;
        StringBuilder sb = new StringBuilder();
        boolean goodMatch = false;
        for (Segment segment : segments) {
            String location = getLocationName(segment.getId());

            if (location != null ){
                sb.append("\n\nWe did find a verified segment nearby your location: ").append("In ").append(location);
                sb.append("is a segment called \"").append(segment.getName()).append("\" that's ").append(segment.getDistance());
                sb.append(" m long with an average elevation of ").append(segment.getAvgGrade()).append("%.").append("\nRun this segment 8-10 times with a jog/walk back to the start.");
                sb.append("\nHere is some more information on the segment: ").append("https://www.strava.com/segments/").append(segment.getId());
                sb.append("\nYou have approximately ").append(round(segment.getDistToSegFromOffice() / 100) * 100).append("m to the start of the segment");

                //System.out.println(sb.toString());
                goodMatch = true;
                seg = segment;
                break;
            }
        }

        if (goodMatch == false) {
            sb.append("\nUnfortunately, we weren't able to find any good segments for this session. However, we did find some good locations nearby you to run.\n");
            sb.append("\n").append(loc).append("\n");

            Segment segment = segments.iterator().next();

            sb.append("\n\nOne unverified segment nearby your location: ");
            sb.append(" That is a segment called \"").append(segment.getName()).append("\" that's ").append(segment.getDistance());
            sb.append(" m long with an average elevation of ").append(segment.getAvgGrade()).append("%.").append("\nRun this segment 8-10 times with a jog/walk back to the start.");
            sb.append("\nHere is some more information on the segment: ").append("https://www.strava.com/segments/").append(segment.getId());
            sb.append("\nYou have approximately ").append(round(segment.getDistToSegFromOffice() / 100) * 100).append("m to the start of the segment");
            seg = segment;
            //System.out.println(sb.toString());
        }

        createSession(1L, sessionMessage, sb.toString(), "10x90s med jogg/gång tillbaka", seg.getStartLat(), seg.getStartLon());
    }

    private void workoutTwoMapping(Set<Segment> segemnts, String loc) {
        //System.out.println("\n\nWorkout TWo - Not implemented");

        createSession(2L, "Not implemented", "Not implemented", "Not implemented", 0, 0);
    }

    private void workoutThreeMapping(Set<Segment> segemnts, String loc) {    // Rakan vid vattnet, en platt längre sträcke behövs
        //System.out.println("\n\nWorkout Three - Not implemented");

        createSession(3L, "Not implemented", "Not implemented", "Not implemented", 0, 0);
    }

    private void workoutFourMapping(Set<Segment> segments, String loc) {    // SofiaBacke, kort i brant backe
        String sessionMessage = "\n\nWelcome to Workout Four!\n\n" +
                "The first part of the track is mostly flat or downhill, so now get ready to tackle a different element of the Midnattsloppet. Introducing the famous Sofiahill - a tough 450m hill that will put your endurance to test.\n" +
                "To put it in perspective, our elite runner, Emil Danielsson, conquered this section with an average pace of 3:50 min/km. Compare that to his blazing 2:51 min/km pace for the first kilometer and a 3:04 min/km average pace for the entire race.\n" +
                "Today's challenge won't be easy, but it's essential preparation for tackling Sofiabacke at Midnattsloppet!\n" +
                "So let's lace up our shoes, hit the hills, and push ourselves to new heights!";

        //System.out.println(sessionMessage);
        StringBuilder sb = new StringBuilder();
        Segment seg = null;
        boolean goodMatch = false;
        for (Segment segment : segments) {

            String location = getLocationName(segment.getId());
            if (location != null ){
                sb.append("\n\nWe did find a verified segment nearby your location: ").append("In ").append(location);
                sb.append("is a segment called \"").append(segment.getName()).append("\" that's ").append(segment.getDistance());
                sb.append(" m long with an average elevation of ").append(segment.getAvgGrade()).append("%.").append("\nRun this segment 8-10 times with a jog/walk back to the start.");
                sb.append("\nHere is some more information on the segment: ").append("https://www.strava.com/segments/").append(segment.getId());
                sb.append("\nYou have approximately ").append(round(segment.getDistToSegFromOffice() / 100) * 100).append("m to the start of the segment");

                //System.out.println(sb.toString());
                goodMatch = true;
                seg = segment;
                break;
            }
        }

        if (goodMatch == false) {
            sb.append("\nUnfortunately, we weren't able to find any good segments for this session. However, we did find some good locations nearby you to run.\n");
            sb.append("\n").append(loc).append("\n");

            Segment segment = segments.iterator().next();

            sb.append("\n\nOne unverified segment nearby your location: ");
            sb.append(" is a segment called \"").append(segment.getName()).append("\" that's ").append(segment.getDistance());
            sb.append(" m long with an average elevation of ").append(segment.getAvgGrade()).append("%.").append("\nRun this segment 8-10 times with a jog/walk back to the start.");
            sb.append("\nHere is some more information on the segment: ").append("https://www.strava.com/segments/").append(segment.getId());
            sb.append("\nYou have approximately ").append(round(segment.getDistToSegFromOffice() / 100) * 100).append("m to the start of the segment");
            seg = segment;
            //System.out.println(sb.toString());

        }

        createSession(4L, sessionMessage, sb.toString(), "10x45s med jogg/gång tillbaka", seg.getStartLat(), seg.getStartLon());
    }

    private void workoutFiveMapping(Set<Segment> segemnts, String loc) {
        //System.out.println("\n\nWorkout Five " );
        boolean goodMatch = false;

        StringBuilder messageBuilder = new StringBuilder();
        if (goodMatch == false) {

            messageBuilder.append("\nUnfortunately, we weren't able to find any good segments for this session. However, we did find some good locations nearby you to run.\n");
            messageBuilder.append("\n").append(loc).append("\n");

            //System.out.println(messageBuilder.toString());
        }
        createSession(5L, "HT ", messageBuilder.toString(), "10x1000m 60s vila. 3.5 in max lactate", 0, 0);
    }

    private void workoutSixMapping(Set<Segment> segemnts, String loc) {
        //System.out.println("\n\nWorkout Six - Not implemented" );

        createSession(6L, "Not implemented", "Not implemented", "Not implemented", 0, 0);
    }

    private void workoutSevenMapping(Set<Segment> segemnts, String loc) {
        //System.out.println("\n\nWorkout Seven - Not implemented " );

        createSession(7L, "Not implemented", "Not implemented", "Not implemented", 0, 0);
    }

    private void workoutEightMapping(Set<Segment> segemnts, String loc) {
        //System.out.println("\n\nWorkout Eight - Not implemented" );

        createSession(8L, "Not implemented", "Not implemented", "Not implemented", 0, 0);
    }

    private void workoutNineMapping(Set<Segment> segemnts, String loc) {
        //System.out.println("\n\nWorkout Nine - Not implemented" );

        createSession(9L, "Not implemented", "Not implemented", "Not implemented", 0, 0);
    }

    private void workoutTenMapping(Set<Segment> segemnts, String loc) {
        //System.out.println("\n\nWorkout Ten - Not implemented" );

        createSession(10L, "Not implemented", "Not implemented", "Not implemented", 0, 0);
    }

    private void createSession(Long id, String sessionMessage, String sessionSegment, String sessionWorkout, double startLat, double startLon) {
        Session session = new Session();
        session.setId(id);
        session.setSessionMessage(sessionMessage);
        session.setSessionSegment(sessionSegment);
        session.setSessionWorkout(sessionWorkout);
        session.setStartLat(startLat);
        session.setStartLon(startLon);
        sessions.add(session);
    }


    // Behöver fixa så modellen tar mer höjd för avstånd för platser. Kanske lägga in en variabel i segemnt. Titta på det på måndag


    // Get some segmentsFromStrava from the Midnattlopps track, first k and 3/4 (The hill). To start with.

    // 16797299 - Sofiabacke 7926650 - Spurt  7913834 start 16758200 - Hela backen upp till Sofia


    // 7913834 , 7971554 , 8399045 , 7913825, 10389684, 7913837, 2137165, 16797299, 36700507, 6419430, 32424840, 11483745, 7913844, 32548383, 15980445, 15353301, 21758737, 16758200, 7926650

    // ED:s lopp 2022 - https://www.strava.com/activities/7633365855/segments


    // Bra segment - 1411807 (platt sen lätt uppför sista 30m)
    // 8944902 - (kungsholmen nära centralen längs vattnet.
    // 17450521 - Fint segment vid brunsviken på uni-sidan
    // 22001734 - Klappis, på platten
    // 19308129, 1411807 - Bra segment i Humlegården vid sidan mot Sverre = Kommer detta id med kan vi rekomdera Humlegården genrellet först sen ett segment
    // 11915525, 22001734 - Ett till platt segment vid klappis. bra för pass 1 = Kommer detta id med kan vi rekomdera Liljanskoge genrellet först sen ett segment

    // Mapping

    // Method for calculate distance between to loacations

    // Have a list in DB with verified segmentsFromStrava


    // Comments

    // To get Elevation from all segmentsFromStrava (if many and long segmentsFromStrava) will take time, maybe filter the segmentsFromStrava first or something

    // https://github.com/scoutant/polyline-decoder/blob/master/src/main/java/org/scoutant/polyline/Point.java

}