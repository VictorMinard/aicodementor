package fr.uge.aicodementor.restService;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.is;

@QuarkusTest
public class StudentResourceTest {

    @Test
    void testCreateStudent() {
        given().contentType("application/json").body("""
                {
                  "lastName": "Minard",
                  "firstName": "Victor",
                  "address": "Paris"
                }
            """)
        .when().post("api/students").then().statusCode(201)
            .body("firstName", is("Victor"))
            .body("lastName", is("Minard"))
            .body("address", is("Paris"))
            .body("id", notNullValue());
    }

    @Test
    void testGetStudentById() {
        //Post
        var id = given().contentType("application/json").body("""
                {
                  "lastName": "Minard",
                  "firstName": "Victor",
                  "address": "Paris"
                }
            """)
        .when().post("api/students").then().extract().path("id");

        // Get
        given().when().get("api/students/{id}", id).then().statusCode(200)
            .body("firstName", is("Victor"))
            .body("lastName", is("Minard"))
            .body("address", is("Paris"));
    }

    @Test
    void testUpdateStudent() {
        // Post
        var id = given().contentType("application/json").body("""
                {
                  "lastName": "Minard",
                  "firstName": "Victor",
                  "address": "Paris"
                }
            """)
        .when().post("api/students").then().extract().path("id");

        // Put
        given().contentType("application/json").body("""
                {
                  "lastName": "Potter",
                  "firstName": "Harry",
                  "address": "Hogwarts"
                }
            """)
        .when().put("api/students/{id}", id).then().statusCode(200)
            .body("firstName", is("Harry"))
            .body("address", is("Hogwarts"));
    }

    @Test
    void testDeleteStudent() {
        // Post
        var id = given().contentType("application/json").body("""
                {
                  "lastName": "Minard",
                  "firstName": "Victor",
                  "address": "Paris"
                }
            """)
        .when().post("api/students").then().extract().path("id");

        // Delete
        given().when().delete("api/students/{id}", id).then().statusCode(204);
        given().when().get("api/students/{id}", id).then().statusCode(404);
    }

    @Test
    void testListAllStudents() {
        // Post
        given().contentType("application/json").body("""
                {
                  "lastName": "Potter",
                  "firstName": "Harry",
                  "address": "Hogwarts"
                }
        """).post("api/students");

        given().contentType("application/json").body("""
                {
                  "lastName": "Minard",
                  "firstName": "Victor",
                  "address": "Paris"
                }
        """).post("api/students");

        // Get
        given().when().get("api/students").then().statusCode(200).body("size()", greaterThanOrEqualTo(2));
    }
}
