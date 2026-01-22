package fr.uge.aicodementor.restService;

import fr.uge.aicodementor.DTO.TeacherCreateDTO;
import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;

@QuarkusTest
public class TeacherResourceTest {

    @Test
    void testCreateTeacher() {
        var teacherCreateDTO = new TeacherCreateDTO("Minard", "Victor");

        given()
                .contentType("application/json")
                .body(teacherCreateDTO)
                .when()
                .post("api/teachers")
                .then()
                .statusCode(200)
                .body("firstName", is("Victor"))
                .body("lastName", is("Minard"))
                .body("id", notNullValue());
    }

    @Test
    void testGetTeacherById() {
        // Post
        var id = given().contentType("application/json").body("""
                {
                  "lastName": "Minard",
                  "firstName": "Victor"
                }
            """)
        .when().post("api/teachers").then().extract().path("id");

        //Get
        given().when().get("api/teachers/{id}", id).then().statusCode(200)
            .body("firstName", is("Victor"))
            .body("lastName", is("Minard"));
    }

    @Test
    void testUpdateTeacher() {
        //Post
        var id = given().contentType("application/json").body("""
                {
                  "lastName": "Minard",
                  "firstName": "Victor"
                }
            """)
        .when().post("api/teachers").then().extract().path("id");

        //Put
        given().contentType("application/json").body("""
                {
                  "lastName": "Potter",
                  "firstName": "Harry"
                }
            """)
        .when().put("api/teachers/{id}", id).then().statusCode(200)
            .body("firstName", is("Harry"))
            .body("lastName", is("Potter"));
    }

    @Test
    void testDeleteTeacher() {
        //Post
        var id = given().contentType("application/json").body("""
                {
                  "lastName": "Potter",
                  "firstName": "Harry"
                }
            """)
        .when().post("api/teachers").then().extract().path("id");

        //Delete
        given().when().delete("api/teachers/{id}", id).then().statusCode(204);

        //Get
        given().when().get("api/teachers/{id}", id).then().statusCode(404);
    }

    @Test
    void testListAllTeachers() {
        //Post
        given().contentType("application/json").body("""
                {
                  "lastName": "Minard",
                  "firstName": "Victor"
                }
        """).post("api/teachers");

        given().contentType("application/json").body("""
                {
                  "lastName": "Potter",
                  "firstName": "Harry"
                }
        """).post("api/teachers");

        //Get
        given().when().get("api/teachers").then().statusCode(200).body("size()", greaterThanOrEqualTo(2));
    }
}
