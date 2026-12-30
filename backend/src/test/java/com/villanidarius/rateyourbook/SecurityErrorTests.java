package com.villanidarius.rateyourbook;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;

//uses a real server because MockMvc doesn't forward errors to /error
@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "app.seed-books=false"
)
class SecurityErrorTests {

    @Value("${local.server.port}")
    private int port;

    private int status(String path, String authorization) throws Exception {
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path));
        if (authorization != null) {
            request.header("Authorization", authorization);
        }
        return HttpClient.newHttpClient()
                .send(request.build(), HttpResponse.BodyHandlers.discarding())
                .statusCode();
    }

    @Test
    void missingTokenReturns401() throws Exception {
        assertEquals(401, status("/api/v1/users/someone", null));
    }

    @Test
    void invalidTokenReturns401() throws Exception {
        assertEquals(401, status("/api/v1/users/someone", "Bearer a.b.c"));
        assertEquals(401, status("/api/v1/users/someone", "Bearer"));
    }

    @Test
    void invalidTokenDoesNotBlockPublicRoutes() throws Exception {
        assertEquals(200, status("/api/v1/books", "Bearer a.b.c"));
    }

    @Test
    void unknownPublicPathReturns404() throws Exception {
        assertEquals(404, status("/api/v1/auth/nope", null));
    }
}
