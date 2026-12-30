
package com.example;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AppTest {

    @Test

    void healthEndpointReturnsUp() {

        App app = new App();

        assertEquals("UP", app.health().get("status"));

    }

}

