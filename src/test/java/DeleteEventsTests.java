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
import org.junit.Before;
import org.junit.Test;
import util.Configuration;


import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class DeleteEventsTests {

    private LoginResponse loginResponseBody;
    private SignUpLoginRequest signUpRequest;
    private PostUpdateEventRequest postEventRequest;

    private static String id;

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
    public void successfulDeleteEventTest() {

        Response deleteResponse = new EVPrimeClient()
                .deleteEvent(id, loginResponseBody.getToken());

        assertEquals(200, deleteResponse.statusCode());

        Response getResponse = new EVPrimeClient()
                .getSingleEvent(id);

        assertTrue(!getResponse.asString().contains(id));
    }

    @Test
    public void deleteEventWithoutTokenTest() {
        Response deleteResponse = new EVPrimeClient()
                .deleteEvent(id, "");

        assertTrue(deleteResponse.statusCode() == 401);
    }


}
