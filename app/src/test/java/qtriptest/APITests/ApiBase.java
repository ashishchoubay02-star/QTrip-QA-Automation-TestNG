package qtriptest.APITests;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Common helpers: base URL, register, login - charo API tests isko use karte hain. */
public class ApiBase {
    public static final String BASE_URI = "https://qtrip-backend.labs.crio.do";
    public static final String BASE_PATH = "/api/v1";

    static {
        RestAssured.baseURI = BASE_URI;
        RestAssured.basePath = BASE_PATH;
    }

    /** Har run me unique email, taaki "Email already exists" na aaye. */
    public static String uniqueEmail() {
        return "qa_api_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12) + "@gmail.com";
    }

    public static Response register(String email, String password) {
        Map<String, String> body = new HashMap<>();
        body.put("email", email);
        body.put("password", password);
        body.put("confirmpassword", password);
        return RestAssured.given().contentType(ContentType.JSON).body(body)
                .when().post("/register");
    }

    public static Response login(String email, String password) {
        Map<String, String> body = new HashMap<>();
        body.put("email", email);
        body.put("password", password);
        return RestAssured.given().contentType(ContentType.JSON).body(body)
                .when().post("/login");
    }
}
