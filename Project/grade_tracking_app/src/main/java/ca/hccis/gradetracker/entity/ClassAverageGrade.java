package ca.hccis.gradetracker.entity;

/**
 * Entity class to hold the weighted average grade (0-100) calculated for a
 * single class, based on its marked gradable items.
 *
 * @author TrenholmeC
 * @since 20261129
 */
public class ClassAverageGrade {

    private String className;
    private Double averageGrade;

    public ClassAverageGrade() {
    }

    public ClassAverageGrade(String className, Double averageGrade) {
        this.className = className;
        this.averageGrade = averageGrade;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public Double getAverageGrade() {
        return averageGrade;
    }

    public void setAverageGrade(Double averageGrade) {
        this.averageGrade = averageGrade;
    }

    @Override
    public String toString() {
        return "ClassAverageGrade\n" +
                "    className    = '" + className + "',\n" +
                "    averageGrade = " + averageGrade + "\n";
    }
}
