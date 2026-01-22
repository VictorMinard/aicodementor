package fr.uge.aicodementor.restService;

import fr.uge.aicodementor.DTO.ExerciseDTO;
import fr.uge.aicodementor.DTO.TeacherDTO;
import fr.uge.aicodementor.DTO.TeacherCreateDTO;
import fr.uge.aicodementor.mapper.ExerciseMapper;
import fr.uge.aicodementor.mapper.TeacherMapper;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.net.URI;
import java.util.List;

/**
 * REST resource for managing teachers.
 * Provides endpoints to create, read, update, delete teachers,
 * and to retrieve exercises associated with a teacher.
 */
@Path("/teachers")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class TeacherResource {

    @Inject
    TeacherService teacherService;

    @Inject
    ExerciseService exerciseService;

    /**
     * Retrieves all teachers.
     *
     * @return a list of TeacherDTO objects representing all teachers
     */
    @GET
    public List<TeacherDTO> listAll() {
        return teacherService.listAllTeacher().stream()
                .map(TeacherMapper::entityToTeacher)
                .toList();
    }

    /**
     * Creates a new teacher.
     * <p>
     * If a teacher with the same first and last name exists, returns the existing teacher.
     * </p>
     *
     * @param teacher the TeacherCreateDTO containing teacher data
     * @return a Response with status 201 Created and the created TeacherDTO,
     *         or 200 OK if the teacher already exists
     */
    @POST
    @Transactional
    public Response create(TeacherCreateDTO teacher) {
        var existing = teacherService.findByInfo(teacher.firstName(), teacher.lastName());
        if (existing.isPresent()) {
            return Response.ok(TeacherMapper.entityToTeacher(existing.get())).build();
        }
        var entity = TeacherMapper.teacherCreateDTOToEntity(teacher);
        var createdEntity = teacherService.createTeacher(entity);
        var createdTeacher = TeacherMapper.entityToTeacher(createdEntity);
        return Response
                .created(URI.create("/teachers/" + createdTeacher.id()))
                .entity(createdTeacher)
                .build();
    }

    /**
     * Retrieves a teacher by ID.
     *
     * @param id the ID of the teacher
     * @return a Response containing the TeacherDTO if found, or 404 Not Found if not
     */
    @GET
    @Path("/{id}")
    public Response getById(@PathParam("id") Long id) {
        return teacherService.findTeacherById(id)
                .map(TeacherMapper::entityToTeacher)
                .map(Response::ok)
                .orElse(Response.status(Response.Status.NOT_FOUND))
                .build();
    }

    /**
     * Retrieves all exercises created by a specific teacher.
     *
     * @param id the ID of the teacher
     * @return a list of ExerciseDTO objects for the teacher
     */
    @GET
    @Path("/{id}/exercises")
    public List<ExerciseDTO> getExercisesByTeacher(@PathParam("id") Long id) {
        return exerciseService.findByTeacherId(id).stream()
                .map(ExerciseMapper::entityToExercise)
                .toList();
    }

    /**
     * Updates an existing teacher.
     *
     * @param id      the ID of the teacher to update
     * @param teacher the TeacherDTO containing updated data
     * @return a Response with the updated TeacherDTO, or 404 Not Found if the teacher does not exist
     */
    @PUT
    @Path("/{id}")
    @Transactional
    public Response update(@PathParam("id") Long id, TeacherDTO teacher) {
        var updatedEntity = teacherService.updateTeacher(id, teacher);
        if (updatedEntity == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.ok(TeacherMapper.entityToTeacher(updatedEntity)).build();
    }

    /**
     * Deletes a teacher by ID.
     *
     * @param id the ID of the teacher to delete
     * @return a Response with status 204 No Content if deleted, or 404 Not Found if not found
     */
    @DELETE
    @Path("/{id}")
    @Transactional
    public Response delete(@PathParam("id") Long id) {
        boolean deleted = teacherService.deleteTeacher(id);
        if (!deleted) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.noContent().build();
    }
}
