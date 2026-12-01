package tests;

import static io.restassured.RestAssured.given;

import java.util.List;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.Test;

import com.fasterxml.jackson.databind.ObjectMapper;

import base.SpecBuilder;
import payloads.Payloads;
import pojos.courses.Course;
import pojos.courses.GetCoursesResponse;
import pojos.oauth.OAuthCoursesResponse;
import utilities.TokenManager;

public class CourseValidationTest {

    // 1. Live OAuth 2.0 API Call + POJO Deserialization
	@Test(priority = 1)
    public void getLiveCoursesWithOAuthTest() {
        OAuthCoursesResponse coursesResponse = given()
                .spec(SpecBuilder.getOAuthCourseSpec())
        .when()
                .get("/oauthapi/getCourseDetails")
        .then()
                .log().ifValidationFails()
                .statusCode(401)
//                .statusCode(anyOf(is(200), is(401)))
                .extract().as(OAuthCoursesResponse.class);

        Assert.assertEquals(coursesResponse.getInstructor(), "RahulShetty");
        Assert.assertEquals(coursesResponse.getExpertise(), "Automation");
    }

    // 2. Local Mock JSON Deserialization & Revenue Calculation (uses pojos.courses.GetCoursesResponse)
    @Test(priority = 2)
    public void verifySumOfCoursesMatchesPurchaseAmount() throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        GetCoursesResponse coursesResponse = mapper.readValue(Payloads.courses(), GetCoursesResponse.class);

        int dashboardAmount = coursesResponse.getDashboard().getPurchaseAmount();
        List<Course> courses = coursesResponse.getCourses();

        int sumOfCopiesPrice = 0;
        for (Course course : courses) {
            sumOfCopiesPrice += (course.getPrice() * course.getCopies());
        }

        Assert.assertEquals(sumOfCopiesPrice, dashboardAmount);
    }

    @Test(priority = 3)
    public void verifyRpaCourseCopies() throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        GetCoursesResponse coursesResponse = mapper.readValue(Payloads.courses(), GetCoursesResponse.class);

        int rpaCopies = 0;
        for (Course course : coursesResponse.getCourses()) {
            if (course.getTitle().equalsIgnoreCase("RPA")) {
                rpaCopies = course.getCopies();
                break;
            }
        }

        Assert.assertEquals(rpaCopies, 10, "RPA course copies should be 10");
    }

    @AfterClass
    public void tearDown() {
        TokenManager.clearSession();
    }
}