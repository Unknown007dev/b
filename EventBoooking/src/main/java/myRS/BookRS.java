package myRS;

import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.core.Response;
import javax.ws.rs.Consumes;
import javax.ws.rs.core.MediaType;

import java.io.*;
import org.json.JSONArray;
import org.json.JSONObject;

@Path("book")
public class BookRS {

    private final String FILE_PATH = "bookings.json"; 

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response bookEvent(String data) {
        try {
            JSONObject request = new JSONObject(data);

            // ✅ Validate required fields
            if (!request.has("eventId") || !request.has("email")) {
                return Response.status(Response.Status.BAD_REQUEST)
                               .entity("Missing 'eventId' or 'email'").build();
            }

            String eventId = request.getString("eventId");
            String email = request.getString("email");

            JSONObject newBooking = new JSONObject();
            newBooking.put("eventId", eventId);
            newBooking.put("email", email);

            JSONArray bookingsArray = new JSONArray();

            File file = new File(FILE_PATH);
            if (file.exists()) {
                BufferedReader reader = new BufferedReader(new FileReader(file));
                StringBuilder content = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    content.append(line);
                }
                reader.close();

                if (!content.toString().isEmpty()) {
                    bookingsArray = new JSONArray(content.toString());
                }
            }

            bookingsArray.put(newBooking);

            BufferedWriter writer = new BufferedWriter(new FileWriter(file));
            writer.write(bookingsArray.toString(2)); // Pretty print
            writer.close();

            return Response.ok("Event booked successfully").build();

        } catch (IOException e) {
            e.printStackTrace(); // 🔍 Debug print
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                           .entity("Failed to book event (IO error)").build();
        } catch (Exception e) {
            e.printStackTrace(); // 🔍 Debug print
            return Response.status(Response.Status.BAD_REQUEST)
                           .entity("Invalid request format").build();
        }
    }
}
