
package com.careerpath.model;

public class AssessmentQuestion {

    private int questionId;
    private String questionText;
    private int questionOrder;
    private String skillCategory;
    private boolean active;

    public AssessmentQuestion() {
        this.active = true;
    }

    public AssessmentQuestion(
            int questionId,
            String questionText,
            int questionOrder,
            String skillCategory) {

        this.questionId = questionId;
        this.questionText = questionText;
        this.questionOrder = questionOrder;
        this.skillCategory = skillCategory;
        this.active = true;
    }

    public AssessmentQuestion(
            int questionId,
            String questionText,
            int questionOrder,
            String skillCategory,
            boolean active) {

        this.questionId = questionId;
        this.questionText = questionText;
        this.questionOrder = questionOrder;
        this.skillCategory = skillCategory;
        this.active = active;
    }

    public int getQuestionId() {
        return questionId;
    }

    public void setQuestionId(int questionId) {
        this.questionId = questionId;
    }

    public String getQuestionText() {
        return questionText;
    }

    public void setQuestionText(String questionText) {
        this.questionText = questionText;
    }

    public int getQuestionOrder() {
        return questionOrder;
    }

    public void setQuestionOrder(int questionOrder) {
        this.questionOrder = questionOrder;
    }

    public String getSkillCategory() {
        return skillCategory;
    }

    public void setSkillCategory(String skillCategory) {
        this.skillCategory = skillCategory;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
