package ca.hccis.gradetracker.jpa.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Objects;

/**
 * JPA entity for a gradable item (assignment, quiz, exam, etc.) that belongs
 * to a class and contributes to a student's overall grade.
 *
 * @author TrenholmeC
 * @since 20261119
 */
@Entity
@Table(name = "item")
public class Item {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @NotNull
    @Size(min = 10, max = 10)
    @Column(name = "dueDate", nullable = false, length = 10)
    private String dueDate;

    @NotNull
    @DecimalMin("0.0")
    @Column(name = "maxScore", nullable = false)
    private Float maxScore;

    //actScore of -1 is used as a sentinel value to represent an item that has not been marked yet.
    @NotNull
    @DecimalMin("-1.0")
    @Column(name = "actScore", nullable = false)
    private Float actScore;

    @NotNull
    @DecimalMin("0.0")
    @DecimalMax("1.0")
    @Column(name = "weight", nullable = false)
    private Float weight;

    @NotNull
    @Size(min = 1, max = 100)
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @NotNull
    @Size(min = 1, max = 100)
    @Column(name = "className", nullable = false, length = 100)
    private String className;

    @NotNull
    @Size(min = 1, max = 100)
    @Column(name = "priority", nullable = false, length = 100)
    private String priority;

    @NotNull
    @Size(min = 1, max = 100)
    @Column(name = "type", nullable = false, length = 100)
    private String type;

    //percent of -1 is used as a sentinel value to represent an item that has not been marked yet.
    @NotNull
    @DecimalMin("-1.0")
    @DecimalMax("1.0")
    @Column(name = "percent", nullable = false)
    private Float percent;

    public Item() {
        this.maxScore = 0f;
        this.actScore = -1f;
        this.weight = 0f;
        this.percent = -1f;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getDueDate() {
        return dueDate;
    }

    public void setDueDate(String dueDate) {
        this.dueDate = dueDate;
    }

    public Float getMaxScore() {
        return maxScore;
    }

    public void setMaxScore(Float maxScore) {
        this.maxScore = maxScore;
    }

    public Float getActScore() {
        return actScore;
    }

    public void setActScore(Float actScore) {
        this.actScore = actScore;
    }

    public Float getWeight() {
        return weight;
    }

    public void setWeight(Float weight) {
        this.weight = weight;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Float getPercent() {
        return percent;
    }

    public void setPercent(Float percent) {
        this.percent = percent;
    }

    @Override
    public String toString() {
        return "Item\n" +
                "    dueDate   = '" + dueDate + "',\n" +
                "    maxScore  = " + maxScore + ",\n" +
                "    actScore  = " + actScore + ",\n" +
                "    weight    = " + weight + ",\n" +
                "    name      = '" + name + "',\n" +
                "    className = '" + className + "',\n" +
                "    priority  = '" + priority + "',\n" +
                "    type      = '" + type + "',\n" +
                "    percent   = " + percent + "\n";
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Item)) return false;
        Item that = (Item) o;
        return Objects.equals(getId(), that.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(getId());
    }
}
