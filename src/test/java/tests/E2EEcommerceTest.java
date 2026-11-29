package tests;

import static io.restassured.RestAssured.given;

import java.io.File;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.Test;

import base.SpecBuilder;
import payloads.TestDataBuilder;
import utilities.ReusableMethods;
import utilities.TokenManager;

public class E2EEcommerceTest {

    private String productId;
    private String orderId;

    @Test(priority = 1)
    public void createProductTest() {
        String response = given()
                .spec(SpecBuilder.getEcomMultipartSpec())
                .formParams(TestDataBuilder.buildCreateProductParams("Laptop Pro", "11500"))
                .multiPart("productImage", new File("src/test/resources/product_sample.png"))
        .when()
                .post("/api/ecom/product/add-product")
        .then()
                .spec(SpecBuilder.getSuccessResponseSpec(201))
                .extract().asString();

        productId = ReusableMethods.rawToJson(response).getString("productId");
        Assert.assertNotNull(productId, "Product ID should not be null");
    }

    @Test(priority = 2, dependsOnMethods = "createProductTest")
    public void createOrderTest() {
        String response = given()
                .spec(SpecBuilder.getEcomJsonSpec())
                .body(TestDataBuilder.buildOrderPayload("India", productId))
        .when()
                .post("/api/ecom/order/create-order")
        .then()
                .spec(SpecBuilder.getSuccessResponseSpec(201))
                .extract().asString();

        orderId = ReusableMethods.rawToJson(response).getString("orders[0]");
        Assert.assertNotNull(orderId, "Order ID should not be null");
    }

    @Test(priority = 3, dependsOnMethods = "createOrderTest")
    public void cleanupProductAndOrderTest() {
        given()
                .spec(SpecBuilder.getEcomMultipartSpec())
                .pathParam("productId", productId)
        .when()
                .delete("/api/ecom/product/delete-product/{productId}")
        .then()
                .spec(SpecBuilder.getSuccessResponseSpec(200));

        given()
                .spec(SpecBuilder.getEcomMultipartSpec())
                .pathParam("orderId", orderId)
        .when()
                .delete("/api/ecom/order/delete-order/{orderId}")
        .then()
                .spec(SpecBuilder.getSuccessResponseSpec(200));
    }

    @AfterClass
    public void tearDown() {
        TokenManager.clearSession();
    }
}