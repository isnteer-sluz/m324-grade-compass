package ch.bbzw.m324.grade_compass.grade;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "grade")
public class Grade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(nullable = false)
    private Long subjectId;

    @Column(name = "grade_value", nullable = false)
    private Double value;

    private LocalDate date;
    
    private Double weight;
    
    private String comment;

    protected Grade(){}

    public Grade(Long subjectId, Double value){
        this.subjectId = subjectId;
        this.value = value;
    }

    public Long getId(){return id;}
    public Long getSubjectId(){return subjectId;}
    public Double getValue(){return value;}
    public void setValue(Double value){this.value = value;}
    public String getComment(){return comment;}
    public void setComment(String comment){this.comment = comment;}
    public LocalDate getDate(){return date;}
    public void setDate(LocalDate date){this.date = date;}
    public Double getWeight(){return weight;}
    public void setWeight(Double weight){this.weight = weight;}
}
