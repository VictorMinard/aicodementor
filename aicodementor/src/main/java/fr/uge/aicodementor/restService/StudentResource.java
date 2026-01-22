package fr.uge.aicodementor.restService;

import fr.uge.aicodementor.DTO.StudentDTO;
import fr.uge.aicodementor.DTO.StudentCreateDTO;
import fr.uge.aicodementor.DTO.SubmissionDTO;
import fr.uge.aicodementor.mapper.StudentMapper;
import fr.uge.aicodementor.mapper.SubmissionMapper;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.net.URI;
import java.util.List;

/**
 * REST resource for managing students.
 * Provides endpoints to create, read, update, delete students,
 * and to retrieve submissions associated with a student.
 */
@Path("/students")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class StudentResource {

    @Inject
    StudentService studentService;

    @Inject
    SubmissionService submissionService;

    /**
     * Retrieves all students.
     *
     * @return a list of StudentDTO objects representing all students
     */
    @GET
    public List<StudentDTO> listAll() {
        return studentService.listAllStudents().stream()
                .map(StudentMapper::entityToStudent)
                .toList();
    }

    /**
     * Creates a new student.
     *
     * @param studentCreateDTO the DTO containing student data
     * @return a Response with status 201 Created and the created StudentDTO
     */
    @POST
    @Transactional
    public Response create(StudentCreateDTO studentCreateDTO) {
        var entity = StudentMapper.studentCreateDTOToEntity(studentCreateDTO);
        var retrievedOrCreatedEntity = studentService.createStudent(entity);
        var resultStudent = StudentMapper.entityToStudent(retrievedOrCreatedEntity);
        return Response
                .created(URI.create("/students/" + resultStudent.id()))
                .entity(resultStudent)
                .build();
    }

    /**
     * Retrieves a student by ID.
     *
     * @param id the ID of the student
     * @return a Response containing the StudentDTO if found, or 404 Not Found if not
     */
    @GET
    @Path("/{id}")
    public Response getById(@PathParam("id") Long id) {
        return studentService.findById(id)
                .map(StudentMapper::entityToStudent)
                .map(Response::ok)
                .orElse(Response.status(Response.Status.NOT_FOUND))
                .build();
    }

    /**
     * Updates an existing student.
     *
     * @param id      the ID of the student to update
     * @param student the StudentDTO containing updated data
     * @return a Response with the updated StudentDTO, or 404 Not Found if the student does not exist
     */
    @PUT
    @Path("/{id}")
    @Transactional
    public Response update(@PathParam("id") Long id, StudentDTO student) {
        var updated = studentService.updateStudent(id, student);
        if (updated == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.ok(StudentMapper.entityToStudent(updated)).build();
    }

    /**
     * Deletes a student by ID.
     *
     * @param id the ID of the student to delete
     * @return a Response with status 204 No Content if deleted, or 404 Not Found if not found
     */
    @DELETE
    @Path("/{id}")
    @Transactional
    public Response delete(@PathParam("id") Long id) {
        boolean deleted = studentService.deleteStudent(id);
        if (!deleted) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.noContent().build();
    }

    /**
     * Retrieves all submissions for a specific student.
     *
     * @param id the ID of the student
     * @return a list of SubmissionDTO objects for the student
     */
    @GET
    @Path("/{id}/submissions")
    public List<SubmissionDTO> getSubmissionsByStudentId(@PathParam("id") Long id) {
        return submissionService.findByStudentId(id)
                .stream()
                .map(SubmissionMapper::entityToSubmission)
                .toList();
    }
}
