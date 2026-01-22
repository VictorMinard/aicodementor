package fr.uge.aicodementor.entity;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import jakarta.persistence.*;

/**
 * Entity representing an exercise in the system.
 * Contains details such as title, description, unit tests, difficulty level,
 * state, template code, solution, concepts, and the associated teacher.
 */
@Entity
public class ExerciseEntity {

    /** Unique identifier of the exercise. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Title of the exercise. Cannot be null. */
    @Column(nullable = false, length = 2048)
    private String title;

    /** Description of the exercise. Cannot be null. */
    @Column(nullable = false)
    private String description;

    /** Unit tests associated with the exercise. */
    @Column(length = 8192)
    private String unitTests;

    /** Difficulty level of the exercise. */
    @Enumerated(EnumType.STRING)
    private Difficulty difficulty;

    /** State of the exercise (active or inactive). */
    private boolean state;

    /** Template code provided to students. */
    @Column
    private String template;

    /** Solution code for the exercise. */
    @Column(length = 4096)
    private String solution;

    /** Concepts covered by the exercise. */
    @Column(length = 2048)
    private String concepts;

    /** Teacher who created the exercise. Cannot be null. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "teacher_id", nullable = false)
    private TeacherEntity teacher;

    /** Default constructor required by JPA. */
    public ExerciseEntity() {}

    // --- Getters & Setters ---

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getConcepts() {
        return concepts;
    }

    public void setConcepts(String concepts) {
        this.concepts = concepts;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(Difficulty difficulty) {
        this.difficulty = difficulty;
    }

    public boolean isState() {
        return state;
    }

    public void setState(boolean state) {
        this.state = state;
    }

    public String getTemplate() {
        return template;
    }

    public void setTemplate(String template) {
        this.template = template;
    }

    public String getSolution() {
        return solution;
    }

    public void setSolution(String solution) {
        this.solution = solution;
    }

    @SuppressFBWarnings(value = "EI_EXPOSE_REP")
    public TeacherEntity getTeacher() {
        return teacher;
    }

    @SuppressFBWarnings(value = "EI_EXPOSE_REP")
    public void setTeacher(TeacherEntity teacher) {
        this.teacher = teacher;
    }

    public String getUnitTests() {
        return unitTests;
    }

    public void setUnitTests(String unitTests) {
        this.unitTests = unitTests;
    }
}
