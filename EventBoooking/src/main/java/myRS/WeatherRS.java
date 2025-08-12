package myRS;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import org.json.JSONObject;

@Path("weather")
public class WeatherRS {

    private static final String API_KEY = "1c5db69cfaa1daaf23c3d60bf79b8dae";

    @GET
    @Path("{city}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getWeather(@PathParam("city") String city) {
        if (city == null || city.trim().isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"status\":\"fail\",\"message\":\"City name is required.\"}")
                    .build();
        }

        try {
            String encodedCity = java.net.URLEncoder.encode(city, "UTF-8");
            String urlStr = "https://api.openweathermap.org/data/2.5/weather?q=" + encodedCity + "&appid=" + API_KEY + "&units=metric";
            URL url = new URL(urlStr);

            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");

            BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder jsonText = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                jsonText.append(line);
            }
            reader.close();

            JSONObject responseJson = new JSONObject(jsonText.toString());

            // Extract weather data
            JSONObject main = responseJson.getJSONObject("main");
            String condition = responseJson.getJSONArray("weather").getJSONObject(0).getString("description");
            double temp = main.getDouble("temp");

            JSONObject result = new JSONObject();
            result.put("status", "success");
            result.put("condition", condition);
            result.put("temp", temp);

            return Response.ok(result.toString(), MediaType.APPLICATION_JSON).build();

        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"status\":\"fail\",\"message\":\"Failed to retrieve weather data.\"}")
                    .build();
        }
    }
}
