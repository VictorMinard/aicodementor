package fr.uge.aicodementor.entity;

import jakarta.persistence.*;

/**
 * Entity representing a teacher in the system.
 * Contains basic information such as first name and last name.
 */
@Entity
public class TeacherEntity {

    /** Unique identifier of the teacher. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** First name of the teacher. Cannot be null. */
    @Column(nullable = false)
    private String firstName;

    /** Last name of the teacher. Cannot be null. */
    @Column(nullable = false)
    private String lastName;

    /** Default constructor required by JPA. */
    public TeacherEntity() {}

    // Getters & Setters

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
}
