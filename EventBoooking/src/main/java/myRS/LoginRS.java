package myRS;

import javax.ws.rs.*;
import javax.ws.rs.core.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import org.json.*;

@Path("login")
public class LoginRS {

    private static final String FILE_PATH = "C:/EventBoooking/data/users.json";

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response loginUser(String body) {
        try {
            JSONObject req = new JSONObject(body);
            String username = req.optString("username").trim();
            String password = req.optString("password").trim();

            if (username.isEmpty() || password.isEmpty()) {
                return Response.status(400)
                        .entity("{\"status\":\"fail\", \"message\":\"Missing username or password.\"}")
                        .build();
            }

            File file = new File(FILE_PATH);
            if (!file.exists()) {
                return Response.status(500)
                        .entity("{\"status\":\"error\", \"message\":\"users.json not found at " + FILE_PATH + "\"}")
                        .build();
            }

            StringBuilder jsonText = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new FileReader(file, StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    jsonText.append(line);
                }
            }

            JSONArray users = new JSONArray(jsonText.toString());
            for (int i = 0; i < users.length(); i++) {
                JSONObject user = users.getJSONObject(i);
                if (user.getString("username").equals(username) &&
                    user.getString("password").equals(password)) {
                    return Response.ok("{\"status\":\"success\", \"message\":\"Login successful.\"}").build();
                }
            }

            return Response.status(401)
                    .entity("{\"status\":\"fail\", \"message\":\"Invalid username or password.\"}")
                    .build();

        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(500)
                    .entity("{\"status\":\"error\", \"message\":\"Server error: " + e.getMessage() + "\"}")
                    .build();
        }
    }
}
