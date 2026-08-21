package com.campusconnect;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

// Smoke test: the full Spring context (security, JPA, WebSocket config, all beans)
// wires up cleanly against the H2 test database.
@SpringBootTest
@ActiveProfiles("test")
class CampusConnectApplicationTests {

    @Test
    void contextLoads() {
    }
}
