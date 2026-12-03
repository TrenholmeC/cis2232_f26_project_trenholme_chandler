package ca.hccis.gradetracker.graphql;

import ca.hccis.gradetracker.jpa.entity.Item;

/**
 * GraphQL mutation input mapped onto the {@link Item} entity.
 *
 * @author TrenholmeC
 * @since 20261203
 */
public class ItemInput {

    private String dueDate;
    private Float maxScore;
    private Float actScore;
    private Float weight;
    private String name;
    private String className;
    private String priority;
    private String type;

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

    public Item toEntity() {
        Item item = new Item();
        item.setDueDate(dueDate);
        item.setMaxScore(maxScore != null ? maxScore : 0f);
        item.setActScore(actScore != null ? actScore : -1f);
        item.setWeight(weight != null ? weight : 0f);
        item.setName(name);
        item.setClassName(className);
        item.setPriority(priority);
        item.setType(type);

        if (item.getActScore() >= 0 && item.getMaxScore() > 0) {
            item.setPercent(item.getActScore() / item.getMaxScore());
        } else {
            item.setPercent(-1f);
        }

        return item;
    }
}
