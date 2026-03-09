import client.EVPrimeClient;
import data.PostEventDataFactory;
import data.SignUpLoginDataFactory;
import database.DBClient;
import io.restassured.response.Response;
import models.request.PostUpdateEventRequest;
import models.request.SignUpLoginRequest;
import models.response.LoginResponse;
import models.response.PostUpdateDeleteEventResponse;
import objectBuilder.PostUpdateEventObjectBuilder;
import objectBuilder.SignUpLoginObjectBuilder;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import util.Configuration;

import java.sql.SQLException;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class PutEventsTests {

    private LoginResponse loginResponseBody;
    private SignUpLoginRequest signUpRequest;
    private PostUpdateEventRequest postEventRequest;
    private PostUpdateEventRequest updateEventRequest;

    private static String id;
    private DBClient dbClient = new DBClient();

    @Before
    public void setUp() {

        signUpRequest = new SignUpLoginDataFactory(SignUpLoginObjectBuilder.createBodyForSignUpLogin())
                .setEmail(Configuration.USER_MAIL)
                .setPassword(Configuration.USER_PASSWORD)
                .createRequest();

        new EVPrimeClient().signUp(signUpRequest);
        try {
            new EVPrimeClient().signUp(signUpRequest);
        } catch (Exception e) {
        }

        Response loginResponse = new EVPrimeClient().login(signUpRequest);
        loginResponseBody = loginResponse.body().as(LoginResponse.class);

        postEventRequest = new PostEventDataFactory(PostUpdateEventObjectBuilder.createBodyForPostEvent())
                .setTitle("Arsenal vs Chelsea")
                .setImage("http://images.com/arsenal-vs-chelsea.jpg")
                .setDate("2026-03-15")
                .setLocation("Emirates Stadium, London")
                .setDescription("Premier League football match between Arsenal and Chelsea")
                .createRequest();

        Response postResponse = new EVPrimeClient()
                .postEvent(postEventRequest, loginResponseBody.getToken());

        PostUpdateDeleteEventResponse postResponseBody =
                postResponse.body().as(PostUpdateDeleteEventResponse.class);

        id = postResponseBody.getMessage().substring(39);
    }

    @Test
    public void successfulUpdateEventTest() throws SQLException {
        updateEventRequest = new PostEventDataFactory(PostUpdateEventObjectBuilder.createBodyForPostEvent())
                .setTitle("Arsenal vs Chelsea - Premier League")
                .setImage("http://images.com/arsenal-chelsea-updated.jpg")
                .setDate("2026-03-16")
                .setLocation("Emirates Stadium, London")
                .setDescription("Updated match details for Arsenal vs Chelsea")
                .createRequest();

        Response response = new EVPrimeClient()
                .putEvent(updateEventRequest, loginResponseBody.getToken(), id);

        PostUpdateDeleteEventResponse putResponse = response.body().as(PostUpdateDeleteEventResponse.class);

        assertEquals(201, response.statusCode());
        assertTrue(putResponse.getMessage().contains("Successfully updated the event with id: " + id));

        assertEquals(updateEventRequest.getTitle(), dbClient.getEventFromDB(id).getTitle());
        assertEquals(updateEventRequest.getImage(), dbClient.getEventFromDB(id).getImage());
        assertEquals(updateEventRequest.getDate(), dbClient.getEventFromDB(id).getDate());
        assertEquals(updateEventRequest.getLocation(), dbClient.getEventFromDB(id).getLocation());
        assertEquals(updateEventRequest.getDescription(), dbClient.getEventFromDB(id).getDescription());
    }

    @Test
    public void updateEventWithoutTokenTest() {
        updateEventRequest = new PostEventDataFactory(PostUpdateEventObjectBuilder.createBodyForPostEvent())
                .setTitle("Arsenal vs Chelsea - Premier League")
                .setImage("http://images.com/arsenal-chelsea-updated.jpg")
                .setDate("2026-03-16")
                .setLocation("Emirates Stadium, London")
                .setDescription("Updated match details for Arsenal vs Chelsea")
                .createRequest();

        Response response = new EVPrimeClient()
                .putEvent(updateEventRequest, "", id);

        assertTrue(response.statusCode() == 401 || response.statusCode() == 403);
    }

    @Test
    public void updateNonExistingEventTest() {
        updateEventRequest = new PostEventDataFactory(PostUpdateEventObjectBuilder.createBodyForPostEvent())
                .setTitle("Arsenal vs Chelsea - Premier League")
                .setImage("http://images.com/arsenal-chelsea-updated.jpg")
                .setDate("2026-03-16")
                .setLocation("Emirates Stadium, London")
                .setDescription("Updated match details for Arsenal vs Chelsea")
                .createRequest();

        Response response = new EVPrimeClient()
                .putEvent(updateEventRequest, loginResponseBody.getToken(), "11111111-1111-1111-1111-111111111111");

        assertTrue(response.statusCode() < 500);
    }

    @After
    public void deleteEvent() throws SQLException {

        assertTrue(dbClient.isEventDeleted(id));
    }
}

