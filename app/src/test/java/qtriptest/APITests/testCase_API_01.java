package qtriptest.APITests;

import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

public class testCase_API_01 {

    @Test(description = "Verify that a new user can be registered and login using APIs of QTrip",
            groups = {"API Tests"}, priority = 1)
    public void TestCase_API_01() {
        String email = ApiBase.uniqueEmail();
        String password = "Test@1234";

        // 1. Register -> 201
        Response register = ApiBase.register(email, password);
        Assert.assertEquals(register.getStatusCode(), 201,
                "Register failed: " + register.getBody().asString());

        // 2. Login -> 201
        Response login = ApiBase.login(email, password);
        Assert.assertEquals(login.getStatusCode(), 201, "Login failed: " + login.getBody().asString());

        // 3. success = true, 4. token aur user id aana chahiye
        JsonPath json = login.jsonPath();
        Assert.assertTrue(json.getBoolean("success"), "success flag is not true");
        Assert.assertNotNull(json.getString("data.token"), "token missing in login response");
        Assert.assertFalse(json.getString("data.token").isEmpty(), "token is empty");
        Assert.assertNotNull(json.getString("data.id"), "user id missing in login response");
        Assert.assertFalse(json.getString("data.id").isEmpty(), "user id is empty");
    }
}
