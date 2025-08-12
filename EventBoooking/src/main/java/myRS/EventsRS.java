package myRS;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.io.*;
import java.util.stream.Collectors;
import org.json.JSONArray;
import org.json.JSONObject;

@Path("events")
public class EventsRS {

    private String getEventFilePath() {
        return "C:\\\\EventBoooking\\\\data\\\\event.json";
    }

    private JSONArray readEventsFromFile() throws Exception {
        BufferedReader reader = new BufferedReader(new FileReader(getEventFilePath()));
        String jsonText = reader.lines().collect(Collectors.joining("\n"));
        return new JSONArray(jsonText);
    }

    private void writeEventsToFile(JSONArray updatedEvents) throws Exception {
        try (FileWriter file = new FileWriter(getEventFilePath())) {
            file.write(updatedEvents.toString(2)); // pretty print
            file.flush();
        }
    }

    // === GET: List all events ===
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getEvents() {
        try {
            JSONArray events = readEventsFromFile();
            return Response.ok(events.toString(), MediaType.APPLICATION_JSON).build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\":\"Unable to read event.json\"}")
                    .build();
        }
    }

    // === POST: Add new event ===
    @POST
    @Path("/add")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response addEvent(String jsonString) {
        try {
            JSONObject newEvent = new JSONObject(jsonString);

            if (!newEvent.has("id") || !newEvent.has("name") ||
                !newEvent.has("location") || !newEvent.has("price") || !newEvent.has("availableTickets")) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("{\"status\":\"fail\",\"message\":\"Missing required fields.\"}")
                        .build();
            }

            JSONArray events = readEventsFromFile();
            events.put(newEvent);
            writeEventsToFile(events);

            return Response.ok("{\"status\":\"success\",\"message\":\"Event added.\"}", MediaType.APPLICATION_JSON).build();

        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"status\":\"error\",\"message\":\"" + e.getMessage() + "\"}")
                    .build();
        }
    }

    // === POST: Book tickets ===
    @POST
    @Path("/book")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response bookEvent(String jsonString) {
        try {
            JSONObject bookingRequest = new JSONObject(jsonString);
            int eventId = bookingRequest.getInt("id");
            int ticketsToBook = bookingRequest.getInt("ticketsToBook");

            JSONArray events = readEventsFromFile();
            boolean updated = false;

            for (int i = 0; i < events.length(); i++) {
                JSONObject event = events.getJSONObject(i);
                if (event.getInt("id") == eventId) {
                    int available = event.getInt("availableTickets");
                    if (available < ticketsToBook) {
                        return Response.status(Response.Status.BAD_REQUEST)
                                .entity("{\"status\":\"fail\",\"message\":\"Not enough tickets.\"}")
                                .build();
                    }

                    event.put("availableTickets", available - ticketsToBook);
                    updated = true;
                    break;
                }
            }

            if (!updated) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity("{\"status\":\"fail\",\"message\":\"Event not found.\"}")
                        .build();
            }

            writeEventsToFile(events);
            return Response.ok("{\"status\":\"success\",\"message\":\"Booking complete.\"}", MediaType.APPLICATION_JSON).build();

        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"status\":\"error\",\"message\":\"" + e.getMessage() + "\"}")
                    .build();
        }
    }

    // === GET: Search Events ===
    @GET
    @Path("/search")
    @Produces(MediaType.APPLICATION_JSON)
    public Response searchEvents(@QueryParam("name") String name,
                                 @QueryParam("location") String location) {
        try {
            JSONArray events = readEventsFromFile();
            JSONArray filtered = new JSONArray();

            for (int i = 0; i < events.length(); i++) {
                JSONObject event = events.getJSONObject(i);
                boolean matches = true;

                if (name != null && !event.getString("name").toLowerCase().contains(name.toLowerCase())) {
                    matches = false;
                }

                if (location != null && !event.getString("location").toLowerCase().contains(location.toLowerCase())) {
                    matches = false;
                }

                if (matches) {
                    filtered.put(event);
                }
            }

            return Response.ok(filtered.toString(), MediaType.APPLICATION_JSON).build();

        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\":\"Unable to process search.\"}")
                    .build();
        }
    }

    // === DELETE: Remove event by ID (only if username = admin) ===
    @DELETE
    @Path("/delete/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response deleteEvent(@PathParam("id") int id, @HeaderParam("username") String username) {
        try {
            if (username == null || !username.equals("admin")) {
                return Response.status(Response.Status.UNAUTHORIZED)
                        .entity("{\"status\":\"fail\",\"message\":\"Only admin can delete events.\"}")
                        .build();
            }

            JSONArray events = readEventsFromFile();
            boolean removed = false;
            JSONArray updatedEvents = new JSONArray();

            for (int i = 0; i < events.length(); i++) {
                JSONObject event = events.getJSONObject(i);
                if (event.getInt("id") == id) {
                    removed = true;
                } else {
                    updatedEvents.put(event);
                }
            }

            if (!removed) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity("{\"status\":\"fail\",\"message\":\"Event not found.\"}")
                        .build();
            }

            writeEventsToFile(updatedEvents);
            return Response.ok("{\"status\":\"success\",\"message\":\"Event deleted successfully.\"}", MediaType.APPLICATION_JSON).build();

        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"status\":\"error\",\"message\":\"" + e.getMessage() + "\"}")
                    .build();
        }
    }
}
