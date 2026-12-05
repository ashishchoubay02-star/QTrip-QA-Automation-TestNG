package qtriptest.APITests;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.testng.Assert;
import org.testng.annotations.Test;

public class testCase_API_03 {
    // Bengaluru ka "Niaboytown" adventure
    private static final String ADVENTURE_ID = "2447910730";

    @Test(description = "Verify that a reservation can be made using the QTrip API",
            groups = {"API Tests"}, priority = 3)
    public void TestCase_API_03() {
        // 1. Naya user + login
        String email = ApiBase.uniqueEmail();
        String password = "Test@1234";
        Assert.assertEquals(ApiBase.register(email, password).getStatusCode(), 201, "Register failed");
        JsonPath login = ApiBase.login(email, password).jsonPath();
        String token = login.getString("data.token");
        String userId = login.getString("data.id");

        // 2. Booking (future date, warna API past date reject karta hai)
        String guestName = "API Guest " + System.currentTimeMillis();
        Map<String, String> booking = new HashMap<>();
        booking.put("userId", userId);
        booking.put("name", guestName);
        booking.put("date", LocalDate.now().plusDays(30).toString());
        booking.put("person", "2");
        booking.put("adventure", ADVENTURE_ID);

        Response book = RestAssured.given().baseUri(ApiBase.BASE_URI).basePath(ApiBase.BASE_PATH)
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + token)
                .body(booking)
                .when().post("/reservations/new");

        // 3. Successful booking -> 200
        Assert.assertEquals(book.getStatusCode(), 200, "Booking failed: " + book.getBody().asString());

        // 4. GET reservations me ye booking dikhni chahiye (backend naam ko Title Case me save karta hai)
        Response reservations = RestAssured.given().baseUri(ApiBase.BASE_URI).basePath(ApiBase.BASE_PATH)
                .header("Authorization", "Bearer " + token)
                .queryParam("id", userId)
                .when().get("/reservations");
        Assert.assertEquals(reservations.getStatusCode(), 200);

        List<Map<String, Object>> list = reservations.jsonPath().getList("$");
        boolean found = list.stream().anyMatch(r -> guestName.equalsIgnoreCase(String.valueOf(r.get("name")))
                && ADVENTURE_ID.equals(String.valueOf(r.get("adventure"))));
        Assert.assertTrue(found, "Reservation not found in /reservations: " + reservations.getBody().asString());
    }
}
