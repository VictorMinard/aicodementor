package fr.uge.aicodementor.entity;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import jakarta.persistence.*;

/**
 * Entity representing a submission made by a student for an exercise.
 * Contains information about whether the submission is finished, the solution submitted,
 * and references to the associated exercise and student.
 */
@Entity
public class SubmissionEntity {

    /** Unique identifier of the submission. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Indicates whether the submission is finished. */
    @Column(name = "is_finished")
    private boolean finished;

    /** Solution code submitted by the student. */
    @Column(length = 8192)
    private String solutionSend;

    /** Exercise associated with this submission. Cannot be null. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "exercise_id", nullable = false)
    private ExerciseEntity exercise;

    /** Student who made the submission. Cannot be null. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private StudentEntity student;

    /** Default constructor required by JPA. */
    public SubmissionEntity() {}

    // Getters & Setters

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    @SuppressFBWarnings(value = "EI_EXPOSE_REP")
    public ExerciseEntity getExercise() { return exercise; }
    @SuppressFBWarnings(value = "EI_EXPOSE_REP")
    public void setExercise(ExerciseEntity exercise) { this.exercise = exercise; }

    @SuppressFBWarnings(value = "EI_EXPOSE_REP")
    public StudentEntity getStudent() { return student; }
    @SuppressFBWarnings(value = "EI_EXPOSE_REP")
    public void setStudent(StudentEntity student) { this.student = student; }

    public boolean isFinished() { return finished; }
    public void setFinished(boolean finished) { this.finished = finished; }

    public String getSolutionSend() { return solutionSend; }
    public void setSolutionSend(String solutionSend) { this.solutionSend = solutionSend; }
}
