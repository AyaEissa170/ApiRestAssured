import Uitils.Constants;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import java.util.HashMap;
import java.util.Map;

import static Uitils.Constants.baseURL;
import static Uitils.Constants.listUsersEndPoint;

public class ApiRest {
    // String baseURL="https://reqres.in/api/";
    //  String listUsersEndPoint="users";
    String headerKey="x-api-key";
    String headerValue="reqres-free-v1";
    String loginEndPoint="login";
    String token;


    /*

    given()...request specification(body,header,query,auth)
    when()...methods(post,get,delete,put,batch)
    then()...validation
     */


    Map<String,String> headres=new HashMap<>();
    Map<String,String> queryParameter=new HashMap<>();

    @Test
    public void getUsersLIst()
    {
        RestAssured.
                given().headers("x-api-key","reqres-free-v1").
                when().get("https://reqres.in/api/users?page=2").
              then().statusCode(200).extract().response().prettyPrint();
    }

    @Test
    public void getUsersLIst_01()
    {
        RestAssured.
                given().headers("x-api-key","reqres-free-v1").
                when().get("?page=2").
                then().statusCode(200).extract().response().prettyPrint();
    }

    @Test
    public void getSingleUser()
    {
       Response response= RestAssured
                .given().headers("x-api-key","reqres-free-v1")
                .when().get(baseURL+listUsersEndPoint+"/2")
                .then().extract().response();

       response.prettyPrint();
        Assert.assertEquals(response.getStatusCode(),200);

    }

    @Test
    public void getSingleUser_02()
    {

        headres.put(headerKey,headerValue);

        Response response= RestAssured
                .given().headers(headres)
                .when().get(baseURL+listUsersEndPoint+"/2")
                .then().extract().response();

        response.prettyPrint();
        Assert.assertEquals(response.getStatusCode(),200);

    }

    @Test
    public void getUsersLIst_queryParameter()
    {
        queryParameter.put("page","2");

        RestAssured.
                given().headers(headres).queryParams(queryParameter).
                when().get(baseURL+listUsersEndPoint).
                then().statusCode(200).extract().response().prettyPrint();
    }

    @Test
    public void  successfulLogin()
    {

        headres.put(headerKey,headerValue);
        SoftAssert softAssert =new SoftAssert();
       Response response= RestAssured
                .given().headers(headres).contentType(ContentType.JSON).
                body("{\n" +
                        "    \"email\": \"eve.holt@reqres.in\",\n" +
                        "    \"password\": \"cityslicka\"\n" +
                        "}")
                .when().post(baseURL+loginEndPoint)
                .then().statusCode(200).extract().response();

        JsonPath jsonPath=response.jsonPath();
        jsonPath.prettyPrint();

        softAssert.assertEquals(jsonPath.get("token"),"QpwL5tke4Pnpja7X5");
        softAssert.assertEquals(response.getStatusCode(),201,"hello hello");
        token=jsonPath.get("token");
        System.out.println("token is"+token);

        softAssert.assertAll();
        System.out.println(response);
    }

    @Test
    public void deleteUser()
    {
        headres.put(headerKey,headerValue);
        RestAssured
                .given().headers(headres)
                .when().delete(baseURL+listUsersEndPoint+"/2")
                .then().statusCode(204);
    }
}
