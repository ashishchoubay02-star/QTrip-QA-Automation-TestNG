package qtriptest.APITests;

import io.restassured.RestAssured;
import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.response.Response;
import java.io.File;
import java.util.List;
import java.util.Map;
import org.testng.Assert;
import org.testng.annotations.Test;

public class testCase_API_02 {

    @Test(description = "Verify that the search City API returns the correct number of results",
            groups = {"API Tests"}, priority = 2)
    public void TestCase_API_02() {
        Response response = RestAssured.given().baseUri(ApiBase.BASE_URI).basePath(ApiBase.BASE_PATH)
                .queryParam("q", "beng")
                .when().get("/cities");

        // 1. Status 200
        Assert.assertEquals(response.getStatusCode(), 200);

        // 2. Result array length 1
        List<Map<String, Object>> cities = response.jsonPath().getList("$");
        Assert.assertEquals(cities.size(), 1, "Expected exactly 1 city for 'beng'");

        // 3. Description me "100+ Places"
        Assert.assertTrue(String.valueOf(cities.get(0).get("description")).contains("100+ Places"),
                "Description does not contain '100+ Places'");

        // 4. JSON schema validation
        File schema = new File(System.getProperty("user.dir")
                + "/src/test/resources/jsonSchemas/TestCase_02_Schema.json");
        response.then().assertThat().body(JsonSchemaValidator.matchesJsonSchema(schema));
    }
}
