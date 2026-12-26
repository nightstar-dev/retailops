package com.retailops.backend;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import java.net.URI;
import java.net.http.*;
import java.util.UUID;
import java.util.regex.Pattern;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.RANDOM_PORT)
class BackendApplicationTests {
    @LocalServerPort int port;
    private static final String TOKEN = "retailops-ci-test-token-000000000000";
    private final HttpClient client=HttpClient.newHttpClient();
    HttpResponse<String> send(String method,String path,String body,boolean auth) throws Exception {
        var request=HttpRequest.newBuilder(URI.create("http://127.0.0.1:"+port+path));
        if(auth)request.header("X-Nightstar-Token",TOKEN);
        if(body!=null)request.header("Content-Type","application/json");
        return client.send(request.method(method,body==null?HttpRequest.BodyPublishers.noBody():HttpRequest.BodyPublishers.ofString(body)).build(),HttpResponse.BodyHandlers.ofString());
    }
    @Test void catalogLifecycle() throws Exception {
        assertEquals(200,send("GET","/api/health",null,false).statusCode());
        assertEquals(401,send("GET","/api/products",null,false).statusCode());
        String barcode=UUID.randomUUID().toString();
        String data="{\"barcode\":\""+barcode+"\",\"name\":\"Tea\",\"category\":\"Demo\",\"price\":2.50,\"stockQuantity\":8}";
        assertEquals(400,send("POST","/api/products",data.replace("2.50","-1"),true).statusCode());
        var created=send("POST","/api/products",data,true);
        assertEquals(201,created.statusCode(),created.body());
        var id=Pattern.compile("\"id\"\\s*:\\s*(\\d+)").matcher(created.body());
        assertTrue(id.find());String path="/api/products/"+id.group(1);
        try {
            assertEquals(200,send("GET",path,null,true).statusCode());
            assertEquals(409,send("POST","/api/products",data,true).statusCode());
            var updated=send("PUT",path,data.replace("Tea","Coffee"),true);
            assertEquals(200,updated.statusCode());assertTrue(updated.body().contains("Coffee"));
        } finally { assertEquals(204,send("DELETE",path,null,true).statusCode()); }
        assertEquals(404,send("GET",path,null,true).statusCode());
    }
}
