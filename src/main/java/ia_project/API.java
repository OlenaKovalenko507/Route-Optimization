package ia_project;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Scanner;
//Connecting the GUI to the class

public class API {
//API key of the user

    static String api_key;

    public static int search(String src, String dst) {
        // distance between two destinations
        int distance_val;

        try {
            // Function to get distance to the desired place and time needed to get there
            String api1 = "https://maps.googleapis.com/maps/api/directions/json?origin=";
            String Location = src;
            String api2 = "&destination=";
            String Destination = dst;

            // The API key of the user is read from a separate text file
            api_key = ReadTextFile.getAPI();

            // String concatenation is used for putting together the API URL. 
            // It incorporates the location and destination with the API key and the rest of the link.
            URL url = new URL(api1 + Location + api2 + Destination + api_key);

            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            // optional default is GET
            conn.setRequestMethod("GET");
            conn.connect();

            // Get the corresponding response code.
            int responseCode = conn.getResponseCode();

            // Checking that the response code is not 200 and fetching the data from the API into the string format.
            // 200 OK
            if (responseCode != 200) {
                throw new RuntimeException("HttpResponseCode: " + responseCode);
            } else {
                StringBuilder informationString = new StringBuilder();
                Scanner scanner = new Scanner(url.openStream());

                while (scanner.hasNext()) {
                    informationString.append(scanner.nextLine());
                }
                // Close the scanner
                scanner.close();
                System.out.println(informationString);
                // JSON simple library Setup with Maven is used to convert strings to JSON
                JSONParser parser = new JSONParser();
                JSONObject obj = (JSONObject) parser.parse(String.valueOf(informationString));
                JSONArray dataObject = new JSONArray();
                dataObject.add(obj);
                JSONObject jsonObject = obj;
                JSONArray array = (JSONArray) jsonObject.get("routes");
                JSONObject routes = (JSONObject) array.get(0);
                // CHECK THE LENGTH OF THE JSON ARRAY; IF IT IS ZERO, STOP PARSING
                JSONArray legs = (JSONArray) routes.get("legs");
                JSONObject steps = (JSONObject) legs.get(0);
                JSONObject distance = (JSONObject) steps.get("distance");
                JSONObject duration = (JSONObject) steps.get("duration");
                Long parsedDistance = (Long) distance.get("value");
                Long parsedDuration = (Long) duration.get("value");
                // Check the output of the duration, it has to be in seconds
                int x = parsedDistance.intValue();
                distance_val = x;
                int y = parsedDuration.intValue();
                System.out.println("Distance" + parsedDistance);
                System.out.println("Duration" + parsedDuration);
                JSONObject countryData = (JSONObject) dataObject.get(0);

                return distance_val;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return -1;
    }

}
