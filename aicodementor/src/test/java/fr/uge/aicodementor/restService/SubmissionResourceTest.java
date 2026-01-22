package fr.uge.aicodementor.restService;

import fr.uge.aicodementor.entity.Difficulty;
import fr.uge.aicodementor.entity.ExerciseEntity;
import fr.uge.aicodementor.entity.StudentEntity;
import fr.uge.aicodementor.entity.TeacherEntity;
import fr.uge.aicodementor.DTO.ExerciseCreateDTO;
import fr.uge.aicodementor.DTO.SubmissionDTO;
import fr.uge.aicodementor.DTO.SubmissionCreateDTO;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.RestAssured;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.*;

@QuarkusTest
@Transactional
class SubmissionResourceTest {

    @Inject
    ExerciseService exerciseService;

    @Inject
    TeacherService teacherService;

    @Inject
    StudentService studentService;

    TeacherEntity teacher;
    ExerciseEntity exercise;
    StudentEntity student;

    @BeforeEach
    @Transactional
    void setupEntities() {
        teacher = new TeacherEntity();
        teacher.setFirstName("Prof");
        teacher.setLastName("X");
        teacher = teacherService.createTeacher(teacher);

        exercise = exerciseService.createExercise(new ExerciseCreateDTO(
                "Ex1",
                "Desc",
                "assert true",
                Difficulty.L1,
                true,
                "template",
                "solution",
                "concept",
                teacher.getId()));

        student = new StudentEntity();
        student.setFirstName("Victor");
        student.setLastName("Minard");
        student.setAddress("Paris");
        student = studentService.createStudent(student);
    }

    @Test
    void testCreateSubmission() {
        var submission = new SubmissionCreateDTO(
                exercise.getId(),
                student.getId(),
                false,
                "Solution"
        );

        RestAssured.given()
                .contentType("application/json")
                .body(submission)
                .when()
                .post("api/submissions")
                .then()
                .statusCode(201)
                .body("exerciseID", is(exercise.getId().intValue()))
                .body("studentID", is(student.getId().intValue()))
                .body("finished", is(false))
                .body("solutionSend", is("Solution"))
                .body("id", notNullValue());
    }

    @Test
    void testGetSubmissionNotFound() {
        RestAssured.get("api/submissions/99999")
                .then()
                .statusCode(404);
    }

    @Test
    void testUpdateSubmission() {
        var created = RestAssured.given()
                .contentType("application/json")
                .body(new SubmissionCreateDTO(exercise.getId(), student.getId(), false, "Old solution"))
                .post("api/submissions")
                .then()
                .statusCode(201)
                .extract()
                .as(SubmissionDTO.class);

        var updatedSubmission = new SubmissionDTO(
                created.id(),
                exercise.getId(),
                student.getId(),
                true,
                "Updated solution"
        );

        RestAssured.given()
                .contentType("application/json")
                .body(updatedSubmission)
                .when()
                .put("api/submissions/" + created.id())
                .then()
                .statusCode(200)
                .body("finished", is(true))
                .body("solutionSend", is("Updated solution"));
    }

    @Test
    void testDeleteSubmission() {
        var created = RestAssured.given()
                .contentType("application/json")
                .body(new SubmissionCreateDTO(exercise.getId(), student.getId(), false, "Solution"))
                .post("api/submissions")
                .then()
                .statusCode(201)
                .extract()
                .as(SubmissionDTO.class);

        RestAssured.delete("api/submissions/" + created.id())
                .then()
                .statusCode(204);

        RestAssured.get("api/submissions/" + created.id())
                .then()
                .statusCode(404);
    }

    @Test
    void testListAllSubmissions() {
        RestAssured.given()
                .contentType("application/json")
                .body(new SubmissionCreateDTO(exercise.getId(), student.getId(), false, "Solution"))
                .post("api/submissions")
                .then()
                .statusCode(201);

        RestAssured.get("api/submissions")
                .then()
                .statusCode(200)
                .body("size()", greaterThanOrEqualTo(1));
    }
}

