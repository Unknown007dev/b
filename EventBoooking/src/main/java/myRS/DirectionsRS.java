package myRS;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import org.json.JSONArray;
import org.json.JSONObject;

@Path("directions")
public class DirectionsRS {

    private static final String API_KEY = "6bLo2YTQe6EaZyF0TfhprrZjfIUkSXWR";

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getDirections(@QueryParam("from") String from, @QueryParam("to") String to) {
        if (from == null || to == null || from.isEmpty() || to.isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"status\":\"fail\", \"message\":\"Missing 'from' or 'to' parameter.\"}")
                    .build();
        }

        try {
            String urlStr = String.format(
                "https://www.mapquestapi.com/directions/v2/route?key=%s&from=%s&to=%s",
                API_KEY,
                java.net.URLEncoder.encode(from, "UTF-8"),
                java.net.URLEncoder.encode(to, "UTF-8")
            );

            URL url = new URL(urlStr);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");

            BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder responseText = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                responseText.append(line);
            }
            reader.close();

            JSONObject json = new JSONObject(responseText.toString());

            if (!json.has("route")) {
                return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                        .entity("{\"status\":\"fail\", \"message\":\"Invalid API response.\"}")
                        .build();
            }

            JSONObject route = json.getJSONObject("route");

            double distance = route.getDouble("distance");
            String formattedTime = route.getString("formattedTime");

            JSONArray maneuvers = route
                    .getJSONArray("legs")
                    .getJSONObject(0)
                    .getJSONArray("maneuvers");

            JSONArray steps = new JSONArray();
            for (int i = 0; i < maneuvers.length(); i++) {
                steps.put(maneuvers.getJSONObject(i).getString("narrative"));
            }

            JSONObject result = new JSONObject();
            result.put("status", "success");
            result.put("distance", distance + " miles");
            result.put("duration", formattedTime);
            result.put("directions", steps);

            return Response.ok(result.toString(), MediaType.APPLICATION_JSON).build();

        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"status\":\"fail\", \"message\":\"Failed to fetch directions.\"}")
                    .build();
        }
    }
}
