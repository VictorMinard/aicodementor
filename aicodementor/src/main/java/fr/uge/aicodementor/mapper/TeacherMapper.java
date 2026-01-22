package fr.uge.aicodementor.mapper;

import fr.uge.aicodementor.entity.TeacherEntity;
import fr.uge.aicodementor.DTO.TeacherDTO;
import fr.uge.aicodementor.DTO.TeacherCreateDTO;

import java.util.Objects;

/**
 * Utility class for mapping between TeacherEntity and its DTOs.
 * Provides methods to convert from entity to DTO and from TeacherCreateDTO to entity.
 */
public class TeacherMapper {

    /**
     * Converts a TeacherCreateDTO to a TeacherEntity.
     *
     * @param teacherCreateDTO the DTO containing teacher data; must not be null
     * @return a new TeacherEntity populated with data from the DTO
     * @throws NullPointerException if {@code teacherCreateDTO} is null
     */
    public static TeacherEntity teacherCreateDTOToEntity(TeacherCreateDTO teacherCreateDTO) {
        Objects.requireNonNull(teacherCreateDTO);
        var teacherEntity = new TeacherEntity();
        teacherEntity.setLastName(teacherCreateDTO.lastName());
        teacherEntity.setFirstName(teacherCreateDTO.firstName());
        return teacherEntity;
    }

    /**
     * Converts a TeacherEntity to a TeacherDTO.
     *
     * @param teacherEntity the TeacherEntity to convert; must not be null
     * @return the corresponding TeacherDTO
     * @throws NullPointerException if {@code teacherEntity} is null
     */
    public static TeacherDTO entityToTeacher(TeacherEntity teacherEntity) {
        Objects.requireNonNull(teacherEntity);
        return new TeacherDTO(
                teacherEntity.getId(),
                teacherEntity.getLastName(),
                teacherEntity.getFirstName()
        );
    }
}
