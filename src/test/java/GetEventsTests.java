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

public class GetEventsTests {

    private LoginResponse loginResponseBody;
    private SignUpLoginRequest signUpRequest;
    private PostUpdateEventRequest postEventRequest;

    private static String id;
    private DBClient dbClient = new DBClient();

    @Before
    public void setUp() {

        signUpRequest = new SignUpLoginDataFactory(SignUpLoginObjectBuilder.createBodyForSignUpLogin())
                .setEmail(Configuration.USER_MAIL)
                .setPassword(Configuration.USER_PASSWORD)
                .createRequest();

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

        String msg = postResponseBody.getMessage();
        id = msg.substring(msg.lastIndexOf(":") + 1).trim();
    }

    @Test
    public void successfulGetSingleEventTest() {

        Response response = new EVPrimeClient().getSingleEvent(id);

        assertEquals(200, response.statusCode());
        assertTrue(response.asString().contains(id));
        assertTrue(response.asString().contains("Arsenal vs Chelsea"));
    }

    @Test
    public void successfulGetAllEventsTest() {

        Response response = new EVPrimeClient().getEvents();

        assertEquals(200, response.statusCode());
        assertTrue(response.asString().contains(id));
    }

    @Test
    public void getSingleEventWithNonExistingIdTest() {
        Response response = new EVPrimeClient().getSingleEvent("000000000000000000000000");
        assertEquals(200, response.statusCode());
    }


    @After
    public void deleteEvent() throws SQLException {
        assertTrue(dbClient.isEventDeleted(id));
    }
}



