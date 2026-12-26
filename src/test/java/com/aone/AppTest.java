package com.aone;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AppTest {
    @Test
    void healthPayloadContainsServiceAndStatus() {
        String body = App.statusPayload("ok");
        assertTrue(body.contains("\"service\":\"aone-demo-java\""));
        assertTrue(body.contains("\"status\":\"ok\""));
    }
}
