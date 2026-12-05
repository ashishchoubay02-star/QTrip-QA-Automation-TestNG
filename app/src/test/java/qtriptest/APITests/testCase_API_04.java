package qtriptest.APITests;

import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

public class testCase_API_04 {

    @Test(description = "Verify that a duplicate user account cannot be created on QTrip",
            groups = {"API Tests"}, priority = 4)
    public void TestCase_API_04() {
        String email = ApiBase.uniqueEmail();
        String password = "Test@1234";

        // 1. Pehli registration -> 201
        Response first = ApiBase.register(email, password);
        Assert.assertEquals(first.getStatusCode(), 201, "First registration failed");

        // 2. Same email se dobara -> 400 + "Email already exists"
        Response duplicate = ApiBase.register(email, password);
        Assert.assertEquals(duplicate.getStatusCode(), 400,
                "Duplicate registration should fail: " + duplicate.getBody().asString());
        Assert.assertEquals(duplicate.jsonPath().getString("message"), "Email already exists");
    }
}
