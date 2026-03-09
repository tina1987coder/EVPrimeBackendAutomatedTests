import client.EVPrimeClient;
import data.PostEventDataFactory;
import data.SignUpLoginDataFactory;
import database.DBClient;
import io.restassured.response.Response;
import models.request.PostUpdateEventRequest;
import models.request.SignUpLoginRequest;
import models.response.LoginResponse;
import models.response.PostUpdateDeleteEventResponse;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import util.Configuration;

import java.sql.SQLException;

import static objectBuilder.PostUpdateEventObjectBuilder.createBodyForPostEvent;
import static objectBuilder.SignUpLoginObjectBuilder.createBodyForSignUpLogin;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class PostEventsTests {

    private LoginResponse loginResponseBody;
    private SignUpLoginRequest signUpRequest;
    private PostUpdateEventRequest postEventRequest;
    private String id;
    private DBClient dbClient = new DBClient();

    @Before
    public void setUp(){
        signUpRequest = new SignUpLoginDataFactory(createBodyForSignUpLogin())
                .setEmail(Configuration.USER_MAIL)
                .setPassword(Configuration.USER_PASSWORD)
                .createRequest();

        new EVPrimeClient().signUp(signUpRequest);
        try {
            new EVPrimeClient().signUp(signUpRequest);
        } catch (Exception e) {
        }

        Response loginResponse = new EVPrimeClient()
                .login(signUpRequest);

        loginResponseBody = loginResponse.body().as(LoginResponse.class);
    }

    @Test
    public void successfulPostEventTest() throws Exception {
        postEventRequest = new PostEventDataFactory(createBodyForPostEvent())
                .setTitle("Arsenal vs Chelsea")
                .setImage("http://images.com/arsenal-vs-chelsea.jpg")
                .setDate("2026-03-15")
                .setLocation("Emirates Stadium, London")
                .setDescription("Premier League football match between Arsenal and Chelsea")
                .createRequest();

        Response response = new EVPrimeClient()
                .postEvent(postEventRequest, loginResponseBody.getToken());

        PostUpdateDeleteEventResponse postResponse = response.body().as(PostUpdateDeleteEventResponse.class);

        String message = postResponse.getMessage();

        id = message.substring(message.lastIndexOf(":") + 1).trim();
        Thread.sleep(1000);

        System.out.println("EVENT ID = " + id);

        assertEquals(201, response.statusCode());
        assertTrue(postResponse.getMessage().contains("Successfully created an event with id:"));
        assertEquals(postEventRequest.getTitle(), dbClient.getEventFromDB(id).getTitle());
        assertEquals(postEventRequest.getImage(), dbClient.getEventFromDB(id).getImage());
        assertEquals(postEventRequest.getDate(), dbClient.getEventFromDB(id).getDate());
        assertEquals(postEventRequest.getLocation(), dbClient.getEventFromDB(id).getLocation());
        assertEquals(postEventRequest.getDescription(), dbClient.getEventFromDB(id).getDescription());
    }

    @Test
    public void postEventWithEmptyTitleTest() {
        postEventRequest = new PostEventDataFactory(createBodyForPostEvent())
                .setTitle("")
                .setImage("http://images.com/arsenal-vs-chelsea.jpg")
                .setDate("2026-03-15")
                .setLocation("Emirates Stadium, London")
                .setDescription("Premier League football match between Arsenal and Chelsea")
                .createRequest();

        Response response = new EVPrimeClient()
                .postEvent(postEventRequest, loginResponseBody.getToken());

        assertEquals(422, response.statusCode());
    }

    @Test
    public void postEventWithInvalidImageUrlTest() {
        postEventRequest = new PostEventDataFactory(createBodyForPostEvent())
                .setTitle("Arsenal vs Chelsea")
                .setImage("images.com/arsenal-vs-chelsea.jpg")
                .setDate("2026-03-15")
                .setLocation("Emirates Stadium, London")
                .setDescription("Premier League football match between Arsenal and Chelsea")
                .createRequest();

        Response response = new EVPrimeClient()
                .postEvent(postEventRequest, loginResponseBody.getToken());

        assertEquals(422, response.statusCode());
    }

    @Test
    public void postEventWithEmptyDateTest() {
        postEventRequest = new PostEventDataFactory(createBodyForPostEvent())
                .setTitle("Arsenal vs Chelsea")
                .setImage("http://images.com/arsenal-vs-chelsea.jpg")
                .setDate("")
                .setLocation("Emirates Stadium, London")
                .setDescription("Premier League football match between Arsenal and Chelsea")
                .createRequest();

        Response response = new EVPrimeClient()
                .postEvent(postEventRequest, loginResponseBody.getToken());

        assertEquals(422, response.statusCode());
    }

    @Test
    public void postEventWithEmptyLocationTest() {
        postEventRequest = new PostEventDataFactory(createBodyForPostEvent())
                .setTitle("Arsenal vs Chelsea")
                .setImage("http://images.com/arsenal-vs-chelsea.jpg")
                .setDate("2026-03-15")
                .setLocation("")
                .setDescription("Premier League football match between Arsenal and Chelsea")
                .createRequest();

        Response response = new EVPrimeClient()
                .postEvent(postEventRequest, loginResponseBody.getToken());

        assertEquals(422, response.statusCode());
    }

    @Test
    public void postEventWithEmptyDescriptionTest() {
        postEventRequest = new PostEventDataFactory(createBodyForPostEvent())
                .setTitle("Arsenal vs Chelsea")
                .setImage("http://images.com/arsenal-vs-chelsea.jpg")
                .setDate("2026-03-15")
                .setLocation("Emirates Stadium, London")
                .setDescription("")
                .createRequest();

        Response response = new EVPrimeClient()
                .postEvent(postEventRequest, loginResponseBody.getToken());

        assertEquals(422, response.statusCode());
    }

    @Test
    public void postEventWithoutTokenTest() {
        postEventRequest = new PostEventDataFactory(createBodyForPostEvent())
                .setTitle("Arsenal vs Chelsea")
                .setImage("http://images.com/arsenal-vs-chelsea.jpg")
                .setDate("2026-03-15")
                .setLocation("Emirates Stadium, London")
                .setDescription("Premier League football match between Arsenal and Chelsea")
                .createRequest();

        Response response = new EVPrimeClient()
                .postEvent(postEventRequest, "");

        assertTrue(response.statusCode() == 401);
    }

    @After
    public void deleteEvent() throws SQLException {
        if (id != null) {
            assertTrue(dbClient.isEventDeleted(id));
        }
    }
}
