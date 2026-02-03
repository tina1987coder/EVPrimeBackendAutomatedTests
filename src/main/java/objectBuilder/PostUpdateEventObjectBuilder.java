package objectBuilder;

import models.request.PostUpdateEventRequest;


public class PostUpdateEventObjectBuilder {

    public static PostUpdateEventRequest createBodyForPostEvent(){
        return PostUpdateEventRequest.builder()
                .title("default title")
                .image("default image")
                .date("2025-11-19")
                .location("default location")
                .description("default description")
                .build();
    }
}
