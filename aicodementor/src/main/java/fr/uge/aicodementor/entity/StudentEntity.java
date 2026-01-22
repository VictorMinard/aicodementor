package fr.uge.aicodementor.entity;

import jakarta.persistence.*;

/**
 * Entity representing a student in the system.
 * Contains basic information such as first name, last name, and address.
 */
@Entity
public class StudentEntity {

    /** Unique identifier of the student. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** First name of the student. Cannot be null. */
    @Column(nullable = false)
    private String firstName;

    /** Last name of the student. Cannot be null. */
    @Column(nullable = false)
    private String lastName;

    /** Address of the student. Can be null. */
    @Column(nullable = true)
    private String address;

    /** Default constructor required by JPA. */
    public StudentEntity() {}

    // Getters & Setters

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
}
