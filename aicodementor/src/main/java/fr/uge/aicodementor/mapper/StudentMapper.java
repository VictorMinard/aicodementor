package fr.uge.aicodementor.mapper;

import fr.uge.aicodementor.entity.StudentEntity;
import fr.uge.aicodementor.DTO.StudentDTO;
import fr.uge.aicodementor.DTO.StudentCreateDTO;

/**
 * Utility class for mapping between StudentEntity and its DTOs.
 * Provides methods to convert from entity to DTO and from StudentCreateDTO to entity.
 */
public class StudentMapper {

  /**
   * Converts a StudentEntity to a StudentDTO.
   *
   * @param studentEntity the StudentEntity to convert; must not be null
   * @return the corresponding StudentDTO
   * @throws NullPointerException if {@code studentEntity} is null
   */
  public static StudentDTO entityToStudent(StudentEntity studentEntity) {
    return new StudentDTO(
            studentEntity.getId(),
            studentEntity.getLastName(),
            studentEntity.getFirstName(),
            studentEntity.getAddress()
    );
  }

  /**
   * Converts a StudentCreateDTO to a StudentEntity.
   *
   * @param studentCreateDTO the DTO containing the student data; must not be null
   * @return a new StudentEntity populated with data from the DTO
   * @throws NullPointerException if {@code studentCreateDTO} is null
   */
  public static StudentEntity studentCreateDTOToEntity(StudentCreateDTO studentCreateDTO) {
    var studentEntity = new StudentEntity();
    studentEntity.setLastName(studentCreateDTO.lastName());
    studentEntity.setFirstName(studentCreateDTO.firstName());
    studentEntity.setAddress(studentCreateDTO.address());
    return studentEntity;
  }
}
