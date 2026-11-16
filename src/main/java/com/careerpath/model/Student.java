package com.careerpath.model;

public class Student extends User {

    private Integer semester;


    public Student() {
        super();
    }


    public Integer getSemester() {
        return semester;
    }

    public void setSemester(Integer semester) {
        this.semester = semester;
    }
}