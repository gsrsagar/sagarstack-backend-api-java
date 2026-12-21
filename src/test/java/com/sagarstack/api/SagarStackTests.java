package com.sagarstack.api;

import com.sagarstack.api.infrastructure.LocalLoadBalancer;
import com.sagarstack.api.model.Models.UserEntity;
import com.sagarstack.api.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect"
})
class SagarStackTests {

    @Autowired
    private LocalLoadBalancer loadBalancer;

    @Autowired
    private JwtService jwtService;

    @Test
    void loadBalancer_selectsLeastConnectedNode() {
        var first = loadBalancer.selectNode("courses");
        first.activeConnections.incrementAndGet();
        var second = loadBalancer.selectNode("courses");
        assertNotEquals(first.nodeId, second.nodeId);
        first.activeConnections.decrementAndGet();
    }

    @Test
    void jwtService_generatesAndParsesToken() {
        var user = new UserEntity();
        user.id = UUID.randomUUID();
        user.email = "java@sagarstack.local";
        user.role = "STUDENT";

        String token = jwtService.generateAccessToken(user);
        assertNotNull(token);
        var claims = jwtService.parseToken(token);
        assertEquals(user.id.toString(), claims.getSubject());
        assertEquals("STUDENT", claims.get("role", String.class));
    }
}
