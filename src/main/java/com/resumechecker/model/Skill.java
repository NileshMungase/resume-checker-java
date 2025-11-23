package com.resumechecker.model;

/**
 * Skill model representing a skill in the database
 */
public class Skill {
    private int skillId;
    private String skillName;
    private String category;
    private int importanceLevel;

    // Constructors
    public Skill() {
    }

    public Skill(String skillName, String category, int importanceLevel) {
        this.skillName = skillName;
        this.category = category;
        this.importanceLevel = importanceLevel;
    }

    // Getters and Setters
    public int getSkillId() {
        return skillId;
    }

    public void setSkillId(int skillId) {
        this.skillId = skillId;
    }

    public String getSkillName() {
        return skillName;
    }

    public void setSkillName(String skillName) {
        this.skillName = skillName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public int getImportanceLevel() {
        return importanceLevel;
    }

    public void setImportanceLevel(int importanceLevel) {
        this.importanceLevel = importanceLevel;
    }

    @Override
    public String toString() {
        return "Skill{" +
                "skillId=" + skillId +
                ", skillName='" + skillName + '\'' +
                ", category='" + category + '\'' +
                ", importanceLevel=" + importanceLevel +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        Skill skill = (Skill) o;
        return skillName != null && skillName.equalsIgnoreCase(skill.skillName);
    }

    @Override
    public int hashCode() {
        return skillName != null ? skillName.toLowerCase().hashCode() : 0;
    }
}
