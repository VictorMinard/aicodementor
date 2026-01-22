package fr.uge.aicodementor.restService;

import fr.uge.aicodementor.entity.TeacherEntity;
import fr.uge.aicodementor.DTO.ExerciseDTO;
import fr.uge.aicodementor.entity.Difficulty;
import fr.uge.aicodementor.DTO.ExerciseCreateDTO;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.RestAssured;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.is;
@QuarkusTest
@Transactional
class ExerciseResourceTest {

    @Inject
    TeacherService teacherService;
    TeacherEntity teacher;

    @BeforeEach
    void create_teacher() {
        teacher = new TeacherEntity();
        teacher.setFirstName("Victor");
        teacher.setLastName("Minard");
        teacher = teacherService.createTeacher(teacher);
    }

    @Test
    void testCreateExercise() {
        var exercise = new ExerciseCreateDTO(
                "Ex1",
                "Desc",
                "assert true",
                Difficulty.L1,
                true,
                "template",
                "solution",
                "concept",
                teacher.getId()
        );

        RestAssured.given()
                .contentType("application/json")
                .body(exercise)
                .when()
                .post("api/exercises")
                .then()
                .statusCode(201)
                .body("title", is("Ex1"))
                .body("teacherID", is(teacher.getId().intValue()))
                .body("difficulty", is(Difficulty.L1.name()));
    }

    @Test
    void testGetExerciseNotFound() {
        RestAssured.get("api/exercises/99999")
                .then()
                .statusCode(404);
    }

    @Test
    void testUpdateExercise() {
        var exercise = new ExerciseCreateDTO(
                "Ex1",
                "Desc",
                "assert true",
                Difficulty.L1,
                true,
                "template",
                "solution",
                "concept",
                teacher.getId()
        );

        var created = RestAssured.given()
                .contentType("application/json")
                .body(exercise)
                .post("api/exercises")
                .then()
                .statusCode(201)
                .extract()
                .as(ExerciseDTO.class);

        var newExercise = new ExerciseDTO(
                created.id(),
                "NewEx1",
                "Desc",
                "assert true",
                Difficulty.L3,
                false,
                "template",
                "solution",
                "concept",
                teacher.getId()
        );

        RestAssured.given()
                .contentType("application/json")
                .body(newExercise)
                .when()
                .put("api/exercises/" + created.id())
                .then()
                .statusCode(200)
                .body("title", is("NewEx1"))
                .body("difficulty", is(Difficulty.L3.name()))
                .body("state", is(false));
    }

    @Test
    void testDeleteExercise() {
        var exercise = new ExerciseCreateDTO(
                "Ex1",
                "Desc",
                "assert true",
                Difficulty.L1,
                true,
                "template",
                "solution",
                "concept",
                teacher.getId()
        );

        var created = RestAssured.given()
                .contentType("application/json")
                .body(exercise)
                .post("api/exercises")
                .then()
                .statusCode(201)
                .extract()
                .as(ExerciseDTO.class);

        RestAssured.delete("api/exercises/" + created.id())
                .then()
                .statusCode(204);

        RestAssured.get("api/exercises/" + created.id())
                .then()
                .statusCode(404);
    }
}
