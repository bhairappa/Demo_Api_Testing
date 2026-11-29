package utilities;

import static io.restassured.RestAssured.given;

import io.restassured.http.ContentType;
import pojos.ecommerce.LoginRequest;
import pojos.ecommerce.LoginResponse;

public class TokenManager {

    private static final ThreadLocal<String> ecomToken = new ThreadLocal<>();
    private static final ThreadLocal<String> ecomUserId = new ThreadLocal<>();
    private static final ThreadLocal<String> oauthAccessToken = new ThreadLocal<>();

    // 1. E-Commerce Login Session
    private static void initEcomSession() {
        LoginRequest loginPayload = new LoginRequest();
        loginPayload.setUserEmail(ConfigReader.getProperty("ecom.email"));
        loginPayload.setUserPassword(ConfigReader.getProperty("ecom.password"));

        LoginResponse response = given()
                .baseUri(ConfigReader.getProperty("ecom.baseUri"))
                .contentType(ContentType.JSON)
                .body(loginPayload)
        .when()
                .post("/api/ecom/auth/login")
        .then()
                .statusCode(200)
                .extract().as(LoginResponse.class);

        ecomToken.set(response.getToken());
        ecomUserId.set(response.getUserId());
    }

    public static String getToken() {
        if (ecomToken.get() == null) {
            initEcomSession();
        }
        return ecomToken.get();
    }

    public static String getUserId() {
        if (ecomUserId.get() == null) {
            initEcomSession();
        }
        return ecomUserId.get();
    }

    // 2. OAuth 2.0 Client Credentials Session
    public static String getOAuthAccessToken() {
        if (oauthAccessToken.get() == null) {
            String token = given()
                    .baseUri(ConfigReader.getProperty("oauth.baseUri").trim())
                    .formParam("client_id", ConfigReader.getProperty("oauth.clientId").trim())
                    .formParam("client_secret", ConfigReader.getProperty("oauth.clientSecret").trim())
                    .formParam("grant_type", ConfigReader.getProperty("oauth.grantType").trim())
                    .log().all()
            .when()
                    .post("/oauthapi/oauth2/resourceOwner/token")
            .then()
                    .log().all()
                    .statusCode(200)
                    .extract().jsonPath().getString("access_token");

            oauthAccessToken.set(token);
        }
        return oauthAccessToken.get();
    }

    public static void clearSession() {
        ecomToken.remove();
        ecomUserId.remove();
        oauthAccessToken.remove();
    }
}