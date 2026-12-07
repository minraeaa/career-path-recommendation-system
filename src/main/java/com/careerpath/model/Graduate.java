package com.careerpath.model;

public class Graduate extends Student {

    private Integer graduateYear;


    public Graduate() {
        super();
    }


    public Integer getGraduateYear() {
        return graduateYear;
    }

    public void setGraduateYear(Integer graduateYear) {
        this.graduateYear = graduateYear;
    }
}