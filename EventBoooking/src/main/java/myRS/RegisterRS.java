package myRS;

import javax.ws.rs.*;
import javax.ws.rs.core.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;
import org.json.*;

@Path("register")
public class RegisterRS {

    // Writable path on disk — you can change this to another folder
    private static final String DISK_FILE_PATH = "C:/EventBoooking/data/users.json";

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response registerUser(String body) {
        try {
            JSONObject request = new JSONObject(body);
            String username = request.optString("username").trim();
            String password = request.optString("password").trim();

            if (username.isEmpty() || password.isEmpty()) {
                return Response.status(400)
                        .entity("{\"status\":\"fail\", \"message\":\"Missing username or password.\"}")
                        .build();
            }

            // Load existing users (if file exists)
            File file = new File(DISK_FILE_PATH);
            JSONArray users = new JSONArray();

            if (file.exists()) {
                StringBuilder content = new StringBuilder();
                try (BufferedReader reader = new BufferedReader(new FileReader(file, StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        content.append(line);
                    }
                }
                users = new JSONArray(content.toString());
            }

            // Check if user already exists
            for (int i = 0; i < users.length(); i++) {
                JSONObject u = users.getJSONObject(i);
                if (u.getString("username").equals(username)) {
                    return Response.status(409)
                            .entity("{\"status\":\"fail\", \"message\":\"Username already exists.\"}")
                            .build();
                }
            }

            // Add new user
            JSONObject newUser = new JSONObject();
            newUser.put("username", username);
            newUser.put("password", password);
            users.put(newUser);

            // Write updated users array to file
            try (FileWriter writer = new FileWriter(file, StandardCharsets.UTF_8)) {
                writer.write(users.toString(2)); // pretty print
            }

            return Response.ok("{\"status\":\"success\", \"message\":\"User registered successfully.\"}").build();

        } catch (IOException | JSONException e) {
            e.printStackTrace();
            return Response.status(500)
                    .entity("{\"status\":\"error\", \"message\":\"Server error: " + e.getMessage() + "\"}")
                    .build();
        }
    }
}
